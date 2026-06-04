package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.MatchRequest;
import com.divami.familyleague.dto.response.MatchResponse;
import com.divami.familyleague.service.interfaces.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Matches", description = "Match scheduling within a season")
public class MatchController {

    private final MatchService matchService;

    @GetMapping("/api/seasons/{seasonId}/matches")
    @Operation(summary = "List matches for a season (paginated, sorted by scheduled time)")
    public Page<MatchResponse> getBySeasonId(
            @PathVariable Long seasonId,
            @PageableDefault(size = 20, sort = "scheduledTime", direction = Sort.Direction.ASC) Pageable pageable) {
        return matchService.getBySeasonId(seasonId, pageable);
    }

    @GetMapping("/api/matches/{id}")
    @Operation(summary = "Get a match by ID")
    public MatchResponse getById(@PathVariable Long id) {
        return matchService.getById(id);
    }

    @PostMapping("/api/admin/seasons/{seasonId}/matches")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a match in a season (Admin only)",
               description = "homeTeamId and awayTeamId must be Team IDs already enrolled in the season. " +
                             "venueId must be a Venue enrolled in the season. " +
                             "lockTime is auto-calculated as scheduledTime − season's matchLockOffsetMinutes.")
    public ResponseEntity<MatchResponse> create(
            @PathVariable Long seasonId,
            @Valid @RequestBody MatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matchService.create(seasonId, request));
    }

    @PutMapping("/api/admin/matches/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a match (Admin only) — only SCHEDULED matches can be updated")
    public MatchResponse update(@PathVariable Long id, @Valid @RequestBody MatchRequest request) {
        return matchService.update(id, request);
    }

    @DeleteMapping("/api/admin/matches/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a match (Admin only) — only SCHEDULED matches can be deleted")
    public void delete(@PathVariable Long id) {
        matchService.delete(id);
    }
}
