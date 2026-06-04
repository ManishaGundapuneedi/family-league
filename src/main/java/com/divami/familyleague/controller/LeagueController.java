package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.LeagueRequest;
import com.divami.familyleague.dto.response.LeagueResponse;
import com.divami.familyleague.service.interfaces.LeagueService;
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
@Tag(name = "Leagues", description = "League management")
public class LeagueController {

    private final LeagueService leagueService;

    @GetMapping("/api/leagues")
    @Operation(summary = "List all leagues (paginated, searchable by name)")
    public Page<LeagueResponse> getAll(@RequestParam(required = false) String name,
                                       @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return leagueService.getAll(name, pageable);
    }

    @GetMapping("/api/leagues/{id}")
    @Operation(summary = "Get league by ID")
    public LeagueResponse getById(@PathVariable Long id) {
        return leagueService.getById(id);
    }

    @PostMapping("/api/admin/leagues")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new league (Admin only)")
    public ResponseEntity<LeagueResponse> create(@Valid @RequestBody LeagueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(leagueService.create(request));
    }

    @PutMapping("/api/admin/leagues/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a league (Admin only)")
    public LeagueResponse update(@PathVariable Long id, @Valid @RequestBody LeagueRequest request) {
        return leagueService.update(id, request);
    }

    @DeleteMapping("/api/admin/leagues/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a league (Admin only)")
    public void delete(@PathVariable Long id) {
        leagueService.delete(id);
    }
}
