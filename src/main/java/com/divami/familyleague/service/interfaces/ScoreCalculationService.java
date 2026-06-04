package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.entity.MatchPrediction;
import com.divami.familyleague.entity.MatchResult;

public interface ScoreCalculationService {
    void calculateMatchScores(Long matchResultId);
    void calculateLeagueScores(Long seasonId);
    void recalculateRanks(Long seasonId);

    /**
     * Single source of truth for per-prediction point calculation.
     * Used by both score calculation (after result published) and
     * leaderboard drill-down (display points per match per user).
     */
    int calculateMatchPoints(MatchPrediction prediction, MatchResult result);
}
