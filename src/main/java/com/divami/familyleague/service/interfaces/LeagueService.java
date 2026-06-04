package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.LeagueRequest;
import com.divami.familyleague.dto.response.LeagueResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LeagueService {
    LeagueResponse create(LeagueRequest request);
    LeagueResponse getById(Long id);
    Page<LeagueResponse> getAll(String name, Pageable pageable);
    LeagueResponse update(Long id, LeagueRequest request);
    void delete(Long id);
}
