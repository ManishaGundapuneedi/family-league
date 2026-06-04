package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class LeaguePredictionResponse {
    private Long id;
    private Long seasonId;
    private Long userId;
    private String username;
    private Long teamId;
    private String teamName;
    private Integer predictedPosition;
    private LocalDateTime createdAt;
}
