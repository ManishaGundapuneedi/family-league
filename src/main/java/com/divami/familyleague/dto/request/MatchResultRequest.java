package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MatchResultRequest {

    // Null when isTie = true
    private Long winnerTeamId;

    @NotNull(message = "Toss winner team ID is required")
    private Long tossWinnerTeamId;

    @NotNull(message = "Player of match ID is required")
    private Long playerOfMatchId;

    private boolean tie = false;
}
