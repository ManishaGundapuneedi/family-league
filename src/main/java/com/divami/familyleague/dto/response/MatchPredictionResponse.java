package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MatchPredictionResponse {
    private Long id;
    private Long matchId;
    private Long userId;
    private String username;
    // null when match is not yet locked (hidden from other users)
    private Long predictedWinnerTeamId;
    private String predictedWinnerTeamName;
    private Long predictedTossWinnerTeamId;
    private String predictedTossWinnerTeamName;
    private Long predictedPlayerOfMatchId;
    private String predictedPlayerOfMatchName;
    private boolean locked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
