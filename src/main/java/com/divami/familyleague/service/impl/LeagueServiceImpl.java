package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.common.exception.ResourceNotFoundException;
import com.divami.familyleague.dto.request.LeagueRequest;
import com.divami.familyleague.dto.response.LeagueResponse;
import com.divami.familyleague.dto.response.SportResponse;
import com.divami.familyleague.entity.League;
import com.divami.familyleague.entity.Sport;
import com.divami.familyleague.repository.LeagueRepository;
import com.divami.familyleague.repository.SportRepository;
import com.divami.familyleague.service.interfaces.LeagueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeagueServiceImpl implements LeagueService {

    private final LeagueRepository leagueRepository;
    private final SportRepository sportRepository;

    @Override
    @Transactional
    public LeagueResponse create(LeagueRequest request) {
        Sport sport = sportRepository.findById(request.getSportId())
                .orElseThrow(() -> new ResourceNotFoundException("Sport", request.getSportId()));

        if (leagueRepository.existsByNameIgnoreCaseAndSportIdAndIsDeletedFalse(request.getName(), sport.getId())) {
            throw new BusinessException("A league named '" + request.getName() + "' already exists for this sport");
        }

        League league = new League();
        league.setName(request.getName());
        league.setSport(sport);
        league.setDescription(request.getDescription());

        League saved = leagueRepository.save(league);
        log.info("League created: id={}, name={}", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LeagueResponse getById(Long id) {
        return leagueRepository.findByIdAndIsDeletedFalse(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("League", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LeagueResponse> getAll(String name, Pageable pageable) {
        if (name != null && !name.isBlank()) {
            return leagueRepository.findByNameContainingIgnoreCaseAndIsDeletedFalse(name, pageable)
                    .map(this::toResponse);
        }
        return leagueRepository.findAllByIsDeletedFalse(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public LeagueResponse update(Long id, LeagueRequest request) {
        League league = leagueRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("League", id));

        Sport sport = sportRepository.findById(request.getSportId())
                .orElseThrow(() -> new ResourceNotFoundException("Sport", request.getSportId()));

        league.setName(request.getName());
        league.setSport(sport);
        league.setDescription(request.getDescription());

        log.info("League updated: id={}", id);
        return toResponse(leagueRepository.save(league));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        League league = leagueRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("League", id));
        league.setIsDeleted(true);
        leagueRepository.save(league);
        log.info("League soft-deleted: id={}", id);
    }

    private LeagueResponse toResponse(League league) {
        return LeagueResponse.builder()
                .id(league.getId())
                .name(league.getName())
                .sport(new SportResponse(league.getSport().getId(), league.getSport().getName(), league.getSport().getDescription()))
                .description(league.getDescription())
                .createdAt(league.getCreatedAt())
                .build();
    }
}
