package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.SeasonRequest;
import com.divami.familyleague.dto.response.SeasonResponse;
import com.divami.familyleague.dto.response.SeasonTeamResponse;
import com.divami.familyleague.dto.response.VenueResponse;
import com.divami.familyleague.service.interfaces.SeasonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Seasons", description = "Season management — lifecycle, team and venue enrollment")
public class SeasonController {

    private final SeasonService seasonService;

    @GetMapping("/api/leagues/{leagueId}/seasons")
    @Operation(summary = "List seasons for a league (paginated)")
    public Page<SeasonResponse> getByLeague(@PathVariable Long leagueId,
                                            @PageableDefault(size = 20, sort = "startDate") Pageable pageable) {
        return seasonService.getByLeague(leagueId, pageable);
    }

    @GetMapping("/api/seasons/{id}")
    @Operation(summary = "Get season by ID")
    public SeasonResponse getById(@PathVariable Long id) {
        return seasonService.getById(id);
    }

    @PostMapping("/api/admin/seasons")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new season (Admin only)")
    public ResponseEntity<SeasonResponse> create(@Valid @RequestBody SeasonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(seasonService.create(request));
    }

    @PutMapping("/api/admin/seasons/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update season details (Admin only)")
    public SeasonResponse update(@PathVariable Long id, @Valid @RequestBody SeasonRequest request) {
        return seasonService.update(id, request);
    }

    @PatchMapping("/api/admin/seasons/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Advance season status (Admin only) — DRAFT→ACTIVE→IN_PROGRESS→COMPLETED→CLOSED")
    public SeasonResponse updateStatus(@PathVariable Long id, @RequestParam String status) {
        return seasonService.updateStatus(id, status.toUpperCase());
    }

    @DeleteMapping("/api/admin/seasons/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a season (Admin only)")
    public void delete(@PathVariable Long id) {
        seasonService.delete(id);
    }

    // ── Team enrollment ────────────────────────────────────────────────────────

    @PostMapping("/api/admin/seasons/{seasonId}/teams/{teamId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enroll a team in a season (Admin only)")
    public ResponseEntity<SeasonTeamResponse> enrollTeam(@PathVariable Long seasonId,
                                                          @PathVariable Long teamId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(seasonService.enrollTeam(seasonId, teamId));
    }

    @DeleteMapping("/api/admin/seasons/{seasonId}/teams/{teamId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove a team from a season (Admin only)")
    public void removeTeam(@PathVariable Long seasonId, @PathVariable Long teamId) {
        seasonService.removeTeam(seasonId, teamId);
    }

    @GetMapping("/api/seasons/{seasonId}/teams")
    @Operation(summary = "List teams enrolled in a season")
    public List<SeasonTeamResponse> getTeams(@PathVariable Long seasonId) {
        return seasonService.getTeams(seasonId);
    }

    @PatchMapping("/api/admin/seasons/{seasonId}/teams/{teamId}/final-position")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Set a team's final position in the season (Admin only)",
               description = "Set before closing the season. Used for league score calculation.")
    public SeasonTeamResponse setFinalPosition(@PathVariable Long seasonId,
                                               @PathVariable Long teamId,
                                               @RequestParam Integer position) {
        return seasonService.setFinalPosition(seasonId, teamId, position);
    }

    // ── Venue enrollment ───────────────────────────────────────────────────────

    @PostMapping("/api/admin/seasons/{seasonId}/venues/{venueId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enroll a venue in a season (Admin only)")
    public ResponseEntity<VenueResponse> enrollVenue(@PathVariable Long seasonId,
                                                      @PathVariable Long venueId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(seasonService.enrollVenue(seasonId, venueId));
    }

    @GetMapping("/api/seasons/{seasonId}/venues")
    @Operation(summary = "List venues for a season")
    public List<VenueResponse> getVenues(@PathVariable Long seasonId) {
        return seasonService.getVenues(seasonId);
    }
}
