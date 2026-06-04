package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class SeasonResponse {
    private Long id;
    private Long leagueId;
    private String leagueName;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Integer leagueLockOffsetMinutes;
    private Integer matchLockOffsetMinutes;
    private LocalDateTime createdAt;
}
