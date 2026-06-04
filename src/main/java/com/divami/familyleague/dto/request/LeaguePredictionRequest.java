package com.divami.familyleague.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class LeaguePredictionRequest {

    @NotEmpty(message = "At least one prediction is required")
    @Valid
    private List<LeaguePredictionItem> predictions;
}
