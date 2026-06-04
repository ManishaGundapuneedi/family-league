package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MatchVenueInfo {
    private Long venueId;
    private String name;
    private String city;
}
