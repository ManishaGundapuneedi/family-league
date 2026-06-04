package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.MatchResultRequest;
import com.divami.familyleague.dto.response.MatchResultResponse;
import com.divami.familyleague.service.interfaces.MatchResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Match Results", description = "Admin enters actual match results after the game ends")
public class MatchResultController {

    private final MatchResultService matchResultService;

    @PostMapping("/api/admin/matches/{matchId}/result")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Publish match result (Admin only)",
               description = "Match must be in LOCKED status. Triggers async score calculation.")
    public ResponseEntity<MatchResultResponse> publish(@PathVariable Long matchId,
                                                       @Valid @RequestBody MatchResultRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matchResultService.publish(matchId, request));
    }

    @GetMapping("/api/matches/{matchId}/result")
    @Operation(summary = "Get published result for a match")
    public MatchResultResponse getByMatchId(@PathVariable Long matchId) {
        return matchResultService.getByMatchId(matchId);
    }
}
