package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.MatchResultRequest;
import com.divami.familyleague.dto.response.MatchResultResponse;

public interface MatchResultService {
    MatchResultResponse publish(Long matchId, MatchResultRequest request);
    MatchResultResponse getByMatchId(Long matchId);
}
