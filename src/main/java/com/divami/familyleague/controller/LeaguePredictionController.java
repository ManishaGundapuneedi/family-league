package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.LeaguePredictionRequest;
import com.divami.familyleague.dto.response.LeaguePredictionResponse;
import com.divami.familyleague.service.interfaces.LeaguePredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/predictions/seasons")
@RequiredArgsConstructor
@Tag(name = "League Predictions", description = "Submit and view full-season standing predictions")
public class LeaguePredictionController {

    private final LeaguePredictionService predictionService;

    @PostMapping("/{seasonId}")
    @Operation(summary = "Submit or replace my league predictions for a season",
               description = "Submit the full predicted standings (all teams, all positions). " +
                             "Replaces any existing predictions. Fails with 423 after the league lock time.")
    public List<LeaguePredictionResponse> createOrUpdate(@PathVariable Long seasonId,
                                                          @Valid @RequestBody LeaguePredictionRequest request) {
        return predictionService.createOrUpdate(seasonId, request);
    }

    @GetMapping("/{seasonId}/mine")
    @Operation(summary = "Get my league predictions for a season")
    public List<LeaguePredictionResponse> getMyPredictions(@PathVariable Long seasonId) {
        return predictionService.getMyPredictions(seasonId);
    }

    @GetMapping("/{seasonId}/all")
    @Operation(summary = "Get all league predictions for a season",
               description = "Only available after the league prediction window closes (4 hrs before first match).")
    public List<LeaguePredictionResponse> getAllForSeason(@PathVariable Long seasonId) {
        return predictionService.getAllForSeason(seasonId);
    }
}
