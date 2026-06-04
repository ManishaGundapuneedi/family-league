package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class VenueResponse {
    private Long id;
    private String name;
    private String city;
    private String country;
    private Integer capacity;
    private LocalDateTime createdAt;
}
