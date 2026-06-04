package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.VenueRequest;
import com.divami.familyleague.dto.response.VenueResponse;
import com.divami.familyleague.service.interfaces.VenueService;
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
@Tag(name = "Venues", description = "Venue management")
public class VenueController {

    private final VenueService venueService;

    @GetMapping("/api/venues")
    @Operation(summary = "List all venues (paginated, searchable by name)")
    public Page<VenueResponse> getAll(@RequestParam(required = false) String name,
                                      @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return venueService.getAll(name, pageable);
    }

    @GetMapping("/api/venues/{id}")
    @Operation(summary = "Get venue by ID")
    public VenueResponse getById(@PathVariable Long id) {
        return venueService.getById(id);
    }

    @PostMapping("/api/admin/venues")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new venue (Admin only)")
    public ResponseEntity<VenueResponse> create(@Valid @RequestBody VenueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(venueService.create(request));
    }

    @PutMapping("/api/admin/venues/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a venue (Admin only)")
    public VenueResponse update(@PathVariable Long id, @Valid @RequestBody VenueRequest request) {
        return venueService.update(id, request);
    }

    @DeleteMapping("/api/admin/venues/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a venue (Admin only)")
    public void delete(@PathVariable Long id) {
        venueService.delete(id);
    }
}
