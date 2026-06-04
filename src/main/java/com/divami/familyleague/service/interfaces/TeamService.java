package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.TeamRequest;
import com.divami.familyleague.dto.response.TeamResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TeamService {
    TeamResponse create(TeamRequest request);
    TeamResponse getById(Long id);
    Page<TeamResponse> getAll(String name, Pageable pageable);
    TeamResponse update(Long id, TeamRequest request);
    void delete(Long id);
}
