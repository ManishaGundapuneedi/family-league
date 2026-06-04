package com.divami.familyleague.service.impl;

import com.divami.familyleague.entity.*;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.interfaces.EmailService;
import com.divami.familyleague.service.interfaces.ScoreCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreCalculationServiceImpl implements ScoreCalculationService {

    private final MatchResultRepository matchResultRepository;
    private final MatchPredictionRepository matchPredictionRepository;
    private final LeaguePredictionRepository leaguePredictionRepository;
    private final UserSeasonScoreRepository userSeasonScoreRepository;
    private final SeasonTeamRepository seasonTeamRepository;
    private final UserRepository userRepository;
    private final SeasonRepository seasonRepository;
    private final EmailService emailService;

    @Override
    @Async("taskExecutor")
    @Transactional
    public void calculateMatchScores(Long matchResultId) {
        MatchResult result = matchResultRepository.findById(matchResultId).orElse(null);
        if (result == null) {
            log.error("MatchResult not found for id={}", matchResultId);
            return;
        }

        Long matchId = result.getMatch().getId();
        Long seasonId = result.getMatch().getSeason().getId();
        List<MatchPrediction> predictions =
                matchPredictionRepository.findByMatchIdAndIsDeletedFalse(matchId);

        for (MatchPrediction prediction : predictions) {
            int points = calculateMatchPoints(prediction, result);
            if (points > 0) {
                upsertScore(prediction.getUser().getId(), seasonId, points);
            }
        }

        recalculateRanks(seasonId);
        log.info("Match scores calculated: matchId={}, seasonId={}, predictions={}",
                matchId, seasonId, predictions.size());

        emailService.sendToAdmins(
                "Leaderboard Updated — Match " + matchId,
                "Score calculation complete for match " + matchId + ". Leaderboard updated.",
                "LEADERBOARD_UPDATE");
    }

    @Override
    @Async("taskExecutor")
    @Transactional
    public void calculateLeagueScores(Long seasonId) {
        List<SeasonTeam> seasonTeams = seasonTeamRepository.findBySeasonIdAndIsDeletedFalse(seasonId);
        List<LeaguePrediction> predictions =
                leaguePredictionRepository.findBySeasonIdAndIsDeletedFalse(seasonId);

        for (LeaguePrediction prediction : predictions) {
            boolean correct = seasonTeams.stream().anyMatch(st ->
                    st.getTeam().getId().equals(prediction.getTeam().getId())
                    && st.getFinalPosition() != null
                    && st.getFinalPosition().equals(prediction.getPredictedPosition()));

            if (correct) {
                upsertScore(prediction.getUser().getId(), seasonId, 1);
            }
        }

        recalculateRanks(seasonId);
        log.info("League scores calculated for seasonId={}", seasonId);
    }

    @Override
    @Transactional
    public void recalculateRanks(Long seasonId) {
        List<UserSeasonScore> scores =
                userSeasonScoreRepository.findBySeasonIdAndIsDeletedFalse(seasonId);
        scores.sort(Comparator.comparingInt(UserSeasonScore::getTotalPoints).reversed());

        int rank = 1;
        int prevPoints = Integer.MIN_VALUE;
        int prevRank = 1;

        for (int i = 0; i < scores.size(); i++) {
            UserSeasonScore score = scores.get(i);
            if (score.getTotalPoints().equals(prevPoints)) {
                score.setRank(prevRank);
            } else {
                prevRank = rank;
                score.setRank(rank);
            }
            prevPoints = score.getTotalPoints();
            score.setLastCalculatedAt(LocalDateTime.now());
            rank++;
        }

        userSeasonScoreRepository.saveAll(scores);
    }

    private void upsertScore(Long userId, Long seasonId, int points) {
        UserSeasonScore score = userSeasonScoreRepository
                .findByUserIdAndSeasonIdAndIsDeletedFalse(userId, seasonId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new IllegalStateException("User not found: " + userId));
                    Season season = seasonRepository.findById(seasonId)
                            .orElseThrow(() -> new IllegalStateException("Season not found: " + seasonId));
                    UserSeasonScore s = new UserSeasonScore();
                    s.setUser(user);
                    s.setSeason(season);
                    s.setTotalPoints(0);
                    return s;
                });

        score.setTotalPoints(score.getTotalPoints() + points);
        userSeasonScoreRepository.save(score);
    }

    @Override
    public int calculateMatchPoints(MatchPrediction prediction, MatchResult result) {
        int points = 0;

        if (prediction.getPredictedWinnerTeam() != null) {
            if (result.getIsTie()) {
                Long homeId = result.getMatch().getHomeTeam().getTeam().getId();
                Long awayId = result.getMatch().getAwayTeam().getTeam().getId();
                Long predicted = prediction.getPredictedWinnerTeam().getId();
                if (predicted.equals(homeId) || predicted.equals(awayId)) points++;
            } else if (result.getWinnerTeam() != null
                    && result.getWinnerTeam().getId()
                             .equals(prediction.getPredictedWinnerTeam().getId())) {
                points++;
            }
        }
        if (prediction.getPredictedTossWinnerTeam() != null
                && result.getTossWinnerTeam() != null
                && result.getTossWinnerTeam().getId()
                         .equals(prediction.getPredictedTossWinnerTeam().getId())) {
            points++;
        }
        if (prediction.getPredictedPlayerOfMatch() != null
                && result.getPlayerOfMatch() != null
                && result.getPlayerOfMatch().getId()
                         .equals(prediction.getPredictedPlayerOfMatch().getId())) {
            points++;
        }
        return points;
    }
}
