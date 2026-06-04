package com.divami.familyleague.controller;

import com.divami.familyleague.dto.response.SportResponse;
import com.divami.familyleague.entity.Sport;
import com.divami.familyleague.repository.SportRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sports")
@RequiredArgsConstructor
@Tag(name = "Sports", description = "Lookup — read-only list of supported sports")
public class SportController {

    private final SportRepository sportRepository;

    @GetMapping
    @Operation(summary = "List all sports")
    public List<SportResponse> getAll() {
        return sportRepository.findAll().stream()
                .map(s -> new SportResponse(s.getId(), s.getName(), s.getDescription()))
                .toList();
    }
}
