package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.common.exception.ResourceNotFoundException;
import com.divami.familyleague.dto.request.TeamRequest;
import com.divami.familyleague.dto.response.TeamResponse;
import com.divami.familyleague.entity.Team;
import com.divami.familyleague.repository.TeamRepository;
import com.divami.familyleague.service.interfaces.TeamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;

    @Override
    @Transactional
    public TeamResponse create(TeamRequest request) {
        if (teamRepository.existsByNameIgnoreCaseAndIsDeletedFalse(request.getName())) {
            throw new BusinessException("Team '" + request.getName() + "' already exists");
        }
        Team team = new Team();
        team.setName(request.getName());
        team.setShortCode(request.getShortCode());
        team.setLogoUrl(request.getLogoUrl());

        Team saved = teamRepository.save(team);
        log.info("Team created: id={}, name={}", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponse getById(Long id) {
        return teamRepository.findByIdAndIsDeletedFalse(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Team", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TeamResponse> getAll(String name, Pageable pageable) {
        if (name != null && !name.isBlank()) {
            return teamRepository.findByNameContainingIgnoreCaseAndIsDeletedFalse(name, pageable).map(this::toResponse);
        }
        return teamRepository.findAllByIsDeletedFalse(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public TeamResponse update(Long id, TeamRequest request) {
        Team team = teamRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", id));
        team.setName(request.getName());
        team.setShortCode(request.getShortCode());
        team.setLogoUrl(request.getLogoUrl());
        log.info("Team updated: id={}", id);
        return toResponse(teamRepository.save(team));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Team team = teamRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", id));
        team.setIsDeleted(true);
        teamRepository.save(team);
        log.info("Team soft-deleted: id={}", id);
    }

    public TeamResponse toResponse(Team team) {
        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .shortCode(team.getShortCode())
                .logoUrl(team.getLogoUrl())
                .createdAt(team.getCreatedAt())
                .build();
    }
}
