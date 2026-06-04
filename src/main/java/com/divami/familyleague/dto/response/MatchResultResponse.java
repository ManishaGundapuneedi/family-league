package com.divami.familyleague.dto.response;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class MatchResultResponse {
    private Long id;
    private Long matchId;
    private Long winnerTeamId;
    private String winnerTeamName;
    private Long tossWinnerTeamId;
    private String tossWinnerTeamName;
    private Long playerOfMatchId;
    private String playerOfMatchName;
    private boolean tie;
    private LocalDateTime publishedAt;
    private String publishedByUsername;
}
