package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.common.exception.ResourceNotFoundException;
import com.divami.familyleague.common.util.SecurityUtils;
import com.divami.familyleague.dto.request.MatchPredictionRequest;
import com.divami.familyleague.dto.response.MatchPredictionResponse;
import com.divami.familyleague.entity.Match;
import com.divami.familyleague.entity.MatchPrediction;
import com.divami.familyleague.entity.Player;
import com.divami.familyleague.entity.Team;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.interfaces.MatchPredictionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchPredictionServiceImpl implements MatchPredictionService {

    private final MatchPredictionRepository predictionRepository;
    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public MatchPredictionResponse createOrUpdate(Long matchId, MatchPredictionRequest request) {
        Match match = matchRepository.findByIdAndIsDeletedFalse(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match", matchId));

        if (!isBeforeLock(match)) {
            throw new BusinessException(
                    "Prediction window is closed. Lock time was: " + match.getLockTime(),
                    HttpStatus.LOCKED);
        }

        User currentUser = securityUtils.currentUser();

        // Validate IDs belong to teams/players in this match's season
        Team winnerTeam = resolveTeam(request.getPredictedWinnerTeamId(), match);
        Team tossWinnerTeam = resolveTeam(request.getPredictedTossWinnerTeamId(), match);
        Player playerOfMatch = resolvePlayer(request.getPredictedPlayerOfMatchId());

        MatchPrediction prediction = predictionRepository
                .findByUserIdAndMatchId(currentUser.getId(), matchId)
                .orElseGet(() -> {
                    MatchPrediction p = new MatchPrediction();
                    p.setUser(currentUser);
                    p.setMatch(match);
                    return p;
                });

        prediction.setPredictedWinnerTeam(winnerTeam);
        prediction.setPredictedTossWinnerTeam(tossWinnerTeam);
        prediction.setPredictedPlayerOfMatch(playerOfMatch);

        MatchPrediction saved = predictionRepository.save(prediction);
        log.info("Match prediction saved: userId={}, matchId={}", currentUser.getId(), matchId);
        return toResponse(saved, true);
    }

    @Override
    @Transactional(readOnly = true)
    public MatchPredictionResponse getMyPrediction(Long matchId) {
        Match match = matchRepository.findByIdAndIsDeletedFalse(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match", matchId));

        Long userId = securityUtils.currentUserId();

        return predictionRepository.findByUserIdAndMatchId(userId, matchId)
                .filter(p -> !p.getIsDeleted())
                .map(p -> toResponse(p, true))
                .orElseThrow(() -> new ResourceNotFoundException("No prediction found for this match"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MatchPredictionResponse> getAllForMatch(Long matchId) {
        Match match = matchRepository.findByIdAndIsDeletedFalse(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match", matchId));

        boolean isLocked = !isBeforeLock(match);

        // Before lock: return only whether each user predicted (details hidden)
        return predictionRepository.findByMatchIdAndIsDeletedFalse(matchId)
                .stream()
                .map(p -> toResponse(p, isLocked))
                .toList();
    }

    private boolean isBeforeLock(Match match) {
        return LocalDateTime.now().isBefore(match.getLockTime());
    }

    private Team resolveTeam(Long teamId, Match match) {
        if (teamId == null) return null;
        Team team = teamRepository.findByIdAndIsDeletedFalse(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team", teamId));
        Long seasonId = match.getSeason().getId();
        Long homeTeamId = match.getHomeTeam().getTeam().getId();
        Long awayTeamId = match.getAwayTeam().getTeam().getId();
        if (!teamId.equals(homeTeamId) && !teamId.equals(awayTeamId)) {
            throw new BusinessException("Team (id=" + teamId + ") is not playing in this match");
        }
        return team;
    }

    private Player resolvePlayer(Long playerId) {
        if (playerId == null) return null;
        return playerRepository.findByIdAndIsDeletedFalse(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));
    }

    private MatchPredictionResponse toResponse(MatchPrediction p, boolean revealDetails) {
        MatchPredictionResponse.MatchPredictionResponseBuilder b = MatchPredictionResponse.builder()
                .id(p.getId())
                .matchId(p.getMatch().getId())
                .userId(p.getUser().getId())
                .username(p.getUser().getUsername())
                .locked(!isBeforeLock(p.getMatch()))
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt());

        if (revealDetails) {
            if (p.getPredictedWinnerTeam() != null) {
                b.predictedWinnerTeamId(p.getPredictedWinnerTeam().getId())
                 .predictedWinnerTeamName(p.getPredictedWinnerTeam().getName());
            }
            if (p.getPredictedTossWinnerTeam() != null) {
                b.predictedTossWinnerTeamId(p.getPredictedTossWinnerTeam().getId())
                 .predictedTossWinnerTeamName(p.getPredictedTossWinnerTeam().getName());
            }
            if (p.getPredictedPlayerOfMatch() != null) {
                b.predictedPlayerOfMatchId(p.getPredictedPlayerOfMatch().getId())
                 .predictedPlayerOfMatchName(p.getPredictedPlayerOfMatch().getName());
            }
        }
        return b.build();
    }
}
