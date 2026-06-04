package com.divami.familyleague.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MatchTeamInfo {
    private Long teamId;
    private String name;
    private String shortCode;
}
