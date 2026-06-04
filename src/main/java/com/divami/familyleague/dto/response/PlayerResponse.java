package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class PlayerResponse {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
}
