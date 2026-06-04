package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.ResourceNotFoundException;
import com.divami.familyleague.dto.response.LeaderboardEntry;
import com.divami.familyleague.dto.response.UserMatchPredictionSummary;
import com.divami.familyleague.entity.*;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.interfaces.LeaderboardService;
import com.divami.familyleague.service.interfaces.ScoreCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final UserSeasonScoreRepository scoreRepository;
    private final SeasonRepository seasonRepository;
    private final MatchRepository matchRepository;
    private final MatchPredictionRepository matchPredictionRepository;
    private final MatchResultRepository matchResultRepository;
    private final UserRepository userRepository;
    private final ScoreCalculationService scoreCalculationService;

    @Override
    @Transactional(readOnly = true)
    public Page<LeaderboardEntry> getLeaderboard(Long seasonId, Pageable pageable) {
        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season", seasonId);
        }
        return scoreRepository
                .findBySeasonIdAndIsDeletedFalseOrderByRankAsc(seasonId, pageable)
                .map(s -> LeaderboardEntry.builder()
                        .rank(s.getRank())
                        .userId(s.getUser().getId())
                        .username(s.getUser().getUsername())
                        .avatarName(s.getUser().getAvatarName())
                        .totalPoints(s.getTotalPoints())
                        .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserMatchPredictionSummary> getUserPredictionHistory(Long seasonId, Long userId) {
        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season", seasonId);
        }
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }

        List<Match> matches = matchRepository
                .findBySeasonIdAndIsDeletedFalse(seasonId,
                        org.springframework.data.domain.Pageable.unpaged())
                .getContent();

        List<UserMatchPredictionSummary> history = new ArrayList<>();

        for (Match match : matches) {
            MatchPrediction prediction = matchPredictionRepository
                    .findByUserIdAndMatchId(userId, match.getId())
                    .filter(p -> !p.getIsDeleted())
                    .orElse(null);

            MatchResult result = matchResultRepository
                    .findByMatchIdAndIsDeletedFalse(match.getId())
                    .orElse(null);

            // Delegate to ScoreCalculationService — single source of truth for scoring rules
            int points = 0;
            if (prediction != null && result != null) {
                points = scoreCalculationService.calculateMatchPoints(prediction, result);
            }

            history.add(UserMatchPredictionSummary.builder()
                    .matchId(match.getId())
                    .homeTeam(match.getHomeTeam().getTeam().getName())
                    .awayTeam(match.getAwayTeam().getTeam().getName())
                    .scheduledTime(match.getScheduledTime())
                    .predictedWinner(prediction != null && prediction.getPredictedWinnerTeam() != null
                            ? prediction.getPredictedWinnerTeam().getName() : null)
                    .predictedTossWinner(prediction != null && prediction.getPredictedTossWinnerTeam() != null
                            ? prediction.getPredictedTossWinnerTeam().getName() : null)
                    .predictedPlayerOfMatch(prediction != null && prediction.getPredictedPlayerOfMatch() != null
                            ? prediction.getPredictedPlayerOfMatch().getName() : null)
                    .actualWinner(result != null ? (result.getIsTie() ? "TIE"
                            : (result.getWinnerTeam() != null ? result.getWinnerTeam().getName() : null)) : null)
                    .actualTossWinner(result != null && result.getTossWinnerTeam() != null
                            ? result.getTossWinnerTeam().getName() : null)
                    .actualPlayerOfMatch(result != null && result.getPlayerOfMatch() != null
                            ? result.getPlayerOfMatch().getName() : null)
                    .resultPublished(result != null)
                    .pointsEarned(points)
                    .build());
        }

        return history;
    }
}
