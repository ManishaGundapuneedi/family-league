package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.TeamRequest;
import com.divami.familyleague.dto.response.TeamResponse;
import com.divami.familyleague.service.interfaces.TeamService;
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
@Tag(name = "Teams", description = "Team management")
public class TeamController {

    private final TeamService teamService;

    @GetMapping("/api/teams")
    @Operation(summary = "List all teams (paginated, searchable by name)")
    public Page<TeamResponse> getAll(@RequestParam(required = false) String name,
                                     @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return teamService.getAll(name, pageable);
    }

    @GetMapping("/api/teams/{id}")
    @Operation(summary = "Get team by ID")
    public TeamResponse getById(@PathVariable Long id) {
        return teamService.getById(id);
    }

    @PostMapping("/api/admin/teams")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new team (Admin only)")
    public ResponseEntity<TeamResponse> create(@Valid @RequestBody TeamRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teamService.create(request));
    }

    @PutMapping("/api/admin/teams/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a team (Admin only)")
    public TeamResponse update(@PathVariable Long id, @Valid @RequestBody TeamRequest request) {
        return teamService.update(id, request);
    }

    @DeleteMapping("/api/admin/teams/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a team (Admin only)")
    public void delete(@PathVariable Long id) {
        teamService.delete(id);
    }
}
