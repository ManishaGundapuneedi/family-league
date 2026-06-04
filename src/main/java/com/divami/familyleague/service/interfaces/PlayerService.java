package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.PlayerRequest;
import com.divami.familyleague.dto.response.PlayerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PlayerService {
    PlayerResponse create(PlayerRequest request);
    PlayerResponse getById(Long id);
    Page<PlayerResponse> getAll(String name, Pageable pageable);
    PlayerResponse update(Long id, PlayerRequest request);
    void delete(Long id);
    PlayerResponse assignToSeasonTeam(Long seasonId, Long teamId, Long playerId);
    void removeFromSeasonTeam(Long seasonId, Long teamId, Long playerId);
}
