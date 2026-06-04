package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MatchPredictionRequest {

    private Long predictedWinnerTeamId;
    private Long predictedTossWinnerTeamId;
    private Long predictedPlayerOfMatchId;

    @AssertTrue(message = "At least one prediction field must be provided")
    public boolean isAtLeastOnePredictionProvided() {
        return predictedWinnerTeamId != null
                || predictedTossWinnerTeamId != null
                || predictedPlayerOfMatchId != null;
    }
}
