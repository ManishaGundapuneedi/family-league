package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeaguePredictionItem {

    @NotNull(message = "Team ID is required")
    private Long teamId;

    @NotNull(message = "Predicted position is required")
    @Min(value = 1, message = "Position must be 1 or greater")
    private Integer predictedPosition;
}
