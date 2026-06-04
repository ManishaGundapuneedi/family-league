package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class LeagueResponse {
    private Long id;
    private String name;
    private SportResponse sport;
    private String description;
    private LocalDateTime createdAt;
}
