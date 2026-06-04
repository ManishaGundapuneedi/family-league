package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.MatchPredictionRequest;
import com.divami.familyleague.dto.response.MatchPredictionResponse;

import java.util.List;

public interface MatchPredictionService {
    MatchPredictionResponse createOrUpdate(Long matchId, MatchPredictionRequest request);
    MatchPredictionResponse getMyPrediction(Long matchId);
    List<MatchPredictionResponse> getAllForMatch(Long matchId);
}
