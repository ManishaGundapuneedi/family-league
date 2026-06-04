package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.LeaguePredictionRequest;
import com.divami.familyleague.dto.response.LeaguePredictionResponse;

import java.util.List;

public interface LeaguePredictionService {
    List<LeaguePredictionResponse> createOrUpdate(Long seasonId, LeaguePredictionRequest request);
    List<LeaguePredictionResponse> getMyPredictions(Long seasonId);
    List<LeaguePredictionResponse> getAllForSeason(Long seasonId);
}
