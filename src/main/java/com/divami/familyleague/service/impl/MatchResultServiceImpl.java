package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.common.exception.ResourceNotFoundException;
import com.divami.familyleague.common.util.SecurityUtils;
import com.divami.familyleague.dto.request.MatchResultRequest;
import com.divami.familyleague.dto.response.MatchResultResponse;
import com.divami.familyleague.entity.*;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.interfaces.AuditService;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.divami.familyleague.service.interfaces.MatchResultService;
import com.divami.familyleague.service.interfaces.ScoreCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchResultServiceImpl implements MatchResultService {

    private final MatchRepository matchRepository;
    private final MatchResultRepository matchResultRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final ScoreCalculationService scoreCalculationService;
    private final AuditService auditService;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public MatchResultResponse publish(Long matchId, MatchResultRequest request) {
        Match match = matchRepository.findByIdAndIsDeletedFalse(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match", matchId));

        if ("COMPLETED".equals(match.getStatus())) {
            throw new BusinessException("Result already published for this match");
        }
        if ("SCHEDULED".equals(match.getStatus())) {
            throw new BusinessException(
                    "Match predictions are not yet locked. Lock the match first or wait for the scheduler.");
        }

        if (!request.isTie() && request.getWinnerTeamId() == null) {
            throw new BusinessException("Winner team ID is required when the match is not a tie");
        }

        Long homeTeamId = match.getHomeTeam().getTeam().getId();
        Long awayTeamId = match.getAwayTeam().getTeam().getId();

        Team winnerTeam = null;
        if (!request.isTie()) {
            winnerTeam = teamRepository.findByIdAndIsDeletedFalse(request.getWinnerTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Team", request.getWinnerTeamId()));
            Long wId = winnerTeam.getId();
            if (!wId.equals(homeTeamId) && !wId.equals(awayTeamId)) {
                throw new BusinessException("Winner team is not playing in this match");
            }
        }

        Team tossWinner = teamRepository.findByIdAndIsDeletedFalse(request.getTossWinnerTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team", request.getTossWinnerTeamId()));
        Long twId = tossWinner.getId();
        if (!twId.equals(homeTeamId) && !twId.equals(awayTeamId)) {
            throw new BusinessException("Toss winner team is not playing in this match");
        }

        Player playerOfMatch = playerRepository.findByIdAndIsDeletedFalse(request.getPlayerOfMatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Player", request.getPlayerOfMatchId()));

        User publisher = securityUtils.currentUser();

        MatchResult result = new MatchResult();
        result.setMatch(match);
        result.setWinnerTeam(winnerTeam);
        result.setTossWinnerTeam(tossWinner);
        result.setPlayerOfMatch(playerOfMatch);
        result.setIsTie(request.isTie());
        result.setPublishedAt(LocalDateTime.now());
        result.setPublishedBy(publisher);

        MatchResult saved = matchResultRepository.save(result);

        // Mark match as COMPLETED
        match.setStatus("COMPLETED");
        matchRepository.save(match);

        log.info("Match result published: matchId={}, publishedBy={}", matchId, publisher.getEmail());

        auditService.log("MatchResult", saved.getId(), "CREATE", null,
                Map.of("matchId", matchId, "isTie", request.isTie(),
                        "winnerTeamId", request.getWinnerTeamId() != null ? request.getWinnerTeamId() : "TIE"));

        // Trigger async score calculation AFTER this transaction commits —
        // the @Async thread must see the committed MatchResult in DB, not just in memory.
        final Long savedId = saved.getId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                scoreCalculationService.calculateMatchScores(savedId);
            }
        });

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResultResponse getByMatchId(Long matchId) {
        return matchResultRepository.findByMatchIdAndIsDeletedFalse(matchId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No result found for match id: " + matchId));
    }

    private MatchResultResponse toResponse(MatchResult r) {
        return MatchResultResponse.builder()
                .id(r.getId())
                .matchId(r.getMatch().getId())
                .winnerTeamId(r.getWinnerTeam() != null ? r.getWinnerTeam().getId() : null)
                .winnerTeamName(r.getWinnerTeam() != null ? r.getWinnerTeam().getName() : "TIE")
                .tossWinnerTeamId(r.getTossWinnerTeam().getId())
                .tossWinnerTeamName(r.getTossWinnerTeam().getName())
                .playerOfMatchId(r.getPlayerOfMatch().getId())
                .playerOfMatchName(r.getPlayerOfMatch().getName())
                .tie(r.getIsTie())
                .publishedAt(r.getPublishedAt())
                .publishedByUsername(r.getPublishedBy() != null ? r.getPublishedBy().getUsername() : null)
                .build();
    }
}
