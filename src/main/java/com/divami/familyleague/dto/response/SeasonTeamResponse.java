package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SeasonTeamResponse {
    private Long id;
    private TeamResponse team;
    private Integer finalPosition;
}
