package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.response.LeaderboardEntry;
import com.divami.familyleague.dto.response.UserMatchPredictionSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LeaderboardService {
    Page<LeaderboardEntry> getLeaderboard(Long seasonId, Pageable pageable);
    List<UserMatchPredictionSummary> getUserPredictionHistory(Long seasonId, Long userId);
}
