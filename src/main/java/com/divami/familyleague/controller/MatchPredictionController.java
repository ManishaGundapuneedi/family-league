package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.MatchPredictionRequest;
import com.divami.familyleague.dto.response.MatchPredictionResponse;
import com.divami.familyleague.service.interfaces.MatchPredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/predictions/matches")
@RequiredArgsConstructor
@Tag(name = "Match Predictions", description = "Submit and view match-level predictions")
public class MatchPredictionController {

    private final MatchPredictionService predictionService;

    @PostMapping("/{matchId}")
    @Operation(summary = "Submit or update my prediction for a match",
               description = "Requires authentication. Fails with 423 if the match prediction window is closed.")
    public MatchPredictionResponse createOrUpdate(@PathVariable Long matchId,
                                                  @Valid @RequestBody MatchPredictionRequest request) {
        return predictionService.createOrUpdate(matchId, request);
    }

    @GetMapping("/{matchId}/mine")
    @Operation(summary = "Get my prediction for a match (always visible to me)")
    public MatchPredictionResponse getMyPrediction(@PathVariable Long matchId) {
        return predictionService.getMyPrediction(matchId);
    }

    @GetMapping("/{matchId}/all")
    @Operation(summary = "Get all predictions for a match",
               description = "Returns full prediction details after lock time. " +
                             "Before lock, prediction fields are hidden (null) to preserve fairness.")
    public List<MatchPredictionResponse> getAllForMatch(@PathVariable Long matchId) {
        return predictionService.getAllForMatch(matchId);
    }
}
