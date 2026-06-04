package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class TeamResponse {
    private Long id;
    private String name;
    private String shortCode;
    private String logoUrl;
    private LocalDateTime createdAt;
}
