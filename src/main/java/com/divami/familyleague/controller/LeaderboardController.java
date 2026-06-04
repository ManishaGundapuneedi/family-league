package com.divami.familyleague.controller;

import com.divami.familyleague.dto.response.LeaderboardEntry;
import com.divami.familyleague.dto.response.UserMatchPredictionSummary;
import com.divami.familyleague.service.interfaces.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seasons/{seasonId}/leaderboard")
@RequiredArgsConstructor
@Tag(name = "Leaderboard", description = "Season standings and per-user prediction history")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping
    @Operation(summary = "Get leaderboard for a season (paginated, ranked by total points)")
    public Page<LeaderboardEntry> getLeaderboard(
            @PathVariable Long seasonId,
            @PageableDefault(size = 20) Pageable pageable) {
        return leaderboardService.getLeaderboard(seasonId, pageable);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get a user's full prediction history for a season",
               description = "Shows each match, prediction made, actual result, and points earned.")
    public List<UserMatchPredictionSummary> getUserHistory(
            @PathVariable Long seasonId,
            @PathVariable Long userId) {
        return leaderboardService.getUserPredictionHistory(seasonId, userId);
    }
}
