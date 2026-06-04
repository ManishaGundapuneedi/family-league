package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.SeasonRequest;
import com.divami.familyleague.dto.response.SeasonResponse;
import com.divami.familyleague.dto.response.SeasonTeamResponse;
import com.divami.familyleague.dto.response.VenueResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SeasonService {
    SeasonResponse create(SeasonRequest request);
    SeasonResponse getById(Long id);
    Page<SeasonResponse> getByLeague(Long leagueId, Pageable pageable);
    SeasonResponse update(Long id, SeasonRequest request);
    SeasonResponse updateStatus(Long id, String statusCode);
    void delete(Long id);
    SeasonTeamResponse enrollTeam(Long seasonId, Long teamId);
    void removeTeam(Long seasonId, Long teamId);
    List<SeasonTeamResponse> getTeams(Long seasonId);
    SeasonTeamResponse setFinalPosition(Long seasonId, Long teamId, Integer position);
    VenueResponse enrollVenue(Long seasonId, Long venueId);
    List<VenueResponse> getVenues(Long seasonId);
}
