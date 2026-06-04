package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MatchResponse {
    private Long id;
    private Long seasonId;
    private String seasonName;
    private MatchTeamInfo homeTeam;
    private MatchTeamInfo awayTeam;
    private MatchVenueInfo venue;
    private LocalDateTime scheduledTime;
    private LocalDateTime lockTime;
    private String status;
    private LocalDateTime createdAt;
}
