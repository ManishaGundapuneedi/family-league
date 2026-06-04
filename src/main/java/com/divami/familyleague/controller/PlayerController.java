package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.PlayerRequest;
import com.divami.familyleague.dto.response.PlayerResponse;
import com.divami.familyleague.service.interfaces.PlayerService;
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

@RestController
@RequiredArgsConstructor
@Tag(name = "Players", description = "Player management and season team roster")
public class PlayerController {

    private final PlayerService playerService;

    @GetMapping("/api/players")
    @Operation(summary = "List all players (paginated)")
    public Page<PlayerResponse> getAll(@RequestParam(required = false) String name,
                                       @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return playerService.getAll(name, pageable);
    }

    @GetMapping("/api/players/{id}")
    @Operation(summary = "Get player by ID")
    public PlayerResponse getById(@PathVariable Long id) {
        return playerService.getById(id);
    }

    @PostMapping("/api/admin/players")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a player (Admin only)")
    public ResponseEntity<PlayerResponse> create(@Valid @RequestBody PlayerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(playerService.create(request));
    }

    @PutMapping("/api/admin/players/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a player (Admin only)")
    public PlayerResponse update(@PathVariable Long id, @Valid @RequestBody PlayerRequest request) {
        return playerService.update(id, request);
    }

    @DeleteMapping("/api/admin/players/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a player (Admin only)")
    public void delete(@PathVariable Long id) {
        playerService.delete(id);
    }

    @PostMapping("/api/admin/seasons/{seasonId}/teams/{teamId}/players/{playerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a player to a season team roster (Admin only)")
    public ResponseEntity<PlayerResponse> assignToRoster(@PathVariable Long seasonId,
                                                         @PathVariable Long teamId,
                                                         @PathVariable Long playerId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(playerService.assignToSeasonTeam(seasonId, teamId, playerId));
    }

    @DeleteMapping("/api/admin/seasons/{seasonId}/teams/{teamId}/players/{playerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove a player from a season team roster (Admin only)")
    public void removeFromRoster(@PathVariable Long seasonId,
                                 @PathVariable Long teamId,
                                 @PathVariable Long playerId) {
        playerService.removeFromSeasonTeam(seasonId, teamId, playerId);
    }
}
