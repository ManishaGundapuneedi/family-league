package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LeaderboardEntry {
    private Integer rank;
    private Long userId;
    private String username;
    private String avatarName;
    private Integer totalPoints;
}
