package com.divami.familyleague.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class SeasonRequest {

    @NotNull(message = "League ID is required")
    private Long leagueId;

    @NotBlank(message = "Season name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    private LocalDate endDate;

    @Min(value = 1, message = "League lock offset must be at least 1 minute")
    private Integer leagueLockOffsetMinutes = 240;

    @Min(value = 1, message = "Match lock offset must be at least 1 minute")
    private Integer matchLockOffsetMinutes = 60;
}
