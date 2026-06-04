package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class UserMatchPredictionSummary {
    private Long matchId;
    private String homeTeam;
    private String awayTeam;
    private LocalDateTime scheduledTime;
    // Prediction
    private String predictedWinner;
    private String predictedTossWinner;
    private String predictedPlayerOfMatch;
    // Actual result
    private String actualWinner;
    private String actualTossWinner;
    private String actualPlayerOfMatch;
    private boolean resultPublished;
    private int pointsEarned;
}
