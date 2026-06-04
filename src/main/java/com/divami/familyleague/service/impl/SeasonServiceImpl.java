package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.common.exception.ResourceNotFoundException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.divami.familyleague.dto.request.SeasonRequest;
import com.divami.familyleague.dto.response.SeasonResponse;
import com.divami.familyleague.dto.response.SeasonTeamResponse;
import com.divami.familyleague.dto.response.VenueResponse;
import com.divami.familyleague.entity.*;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.interfaces.ScoreCalculationService;
import com.divami.familyleague.service.interfaces.SeasonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeasonServiceImpl implements SeasonService {

    private static final Map<String, String> VALID_TRANSITIONS = Map.of(
            "DRAFT",       "ACTIVE",
            "ACTIVE",      "IN_PROGRESS",
            "IN_PROGRESS", "COMPLETED",
            "COMPLETED",   "CLOSED"
    );

    private final SeasonRepository seasonRepository;
    private final LeagueRepository leagueRepository;
    private final SeasonStatusRepository seasonStatusRepository;
    private final TeamRepository teamRepository;
    private final SeasonTeamRepository seasonTeamRepository;
    private final VenueRepository venueRepository;
    private final SeasonVenueRepository seasonVenueRepository;
    private final TeamServiceImpl teamService;
    private final VenueServiceImpl venueService;
    private final ScoreCalculationService scoreCalculationService;

    @Override
    @Transactional
    public SeasonResponse create(SeasonRequest request) {
        League league = leagueRepository.findByIdAndIsDeletedFalse(request.getLeagueId())
                .orElseThrow(() -> new ResourceNotFoundException("League", request.getLeagueId()));

        SeasonStatus draftStatus = seasonStatusRepository.findByCode("DRAFT")
                .orElseThrow(() -> new BusinessException("DRAFT status not found. Seed data missing."));

        Season season = new Season();
        season.setLeague(league);
        season.setName(request.getName());
        season.setStartDate(request.getStartDate());
        season.setEndDate(request.getEndDate());
        season.setStatus(draftStatus);
        season.setLeagueLockOffsetMinutes(request.getLeagueLockOffsetMinutes());
        season.setMatchLockOffsetMinutes(request.getMatchLockOffsetMinutes());

        Season saved = seasonRepository.save(season);
        log.info("Season created: id={}, name={}, league={}", saved.getId(), saved.getName(), league.getName());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SeasonResponse getById(Long id) {
        return seasonRepository.findByIdAndIsDeletedFalse(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Season", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SeasonResponse> getByLeague(Long leagueId, Pageable pageable) {
        if (!leagueRepository.existsById(leagueId)) {
            throw new ResourceNotFoundException("League", leagueId);
        }
        return seasonRepository.findByLeagueIdAndIsDeletedFalse(leagueId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public SeasonResponse update(Long id, SeasonRequest request) {
        Season season = seasonRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Season", id));

        if ("CLOSED".equals(season.getStatus().getCode())) {
            throw new BusinessException("Closed seasons cannot be modified");
        }

        League league = leagueRepository.findByIdAndIsDeletedFalse(request.getLeagueId())
                .orElseThrow(() -> new ResourceNotFoundException("League", request.getLeagueId()));

        season.setLeague(league);
        season.setName(request.getName());
        season.setStartDate(request.getStartDate());
        season.setEndDate(request.getEndDate());
        season.setLeagueLockOffsetMinutes(request.getLeagueLockOffsetMinutes());
        season.setMatchLockOffsetMinutes(request.getMatchLockOffsetMinutes());

        log.info("Season updated: id={}", id);
        return toResponse(seasonRepository.save(season));
    }

    @Override
    @Transactional
    public SeasonResponse updateStatus(Long id, String targetCode) {
        Season season = seasonRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Season", id));

        String currentCode = season.getStatus().getCode();
        String allowedNext = VALID_TRANSITIONS.get(currentCode);

        if (!targetCode.equals(allowedNext)) {
            throw new BusinessException(
                    "Invalid status transition: " + currentCode + " → " + targetCode
                    + ". Expected next status: " + allowedNext
            );
        }

        SeasonStatus newStatus = seasonStatusRepository.findByCode(targetCode)
                .orElseThrow(() -> new BusinessException("Status not found: " + targetCode));

        season.setStatus(newStatus);
        log.info("Season status updated: id={}, {} → {}", id, currentCode, targetCode);
        Season saved = seasonRepository.save(season);

        // Trigger async league score calculation AFTER this transaction commits
        if ("CLOSED".equals(targetCode)) {
            final Long seasonId = id;
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    scoreCalculationService.calculateLeagueScores(seasonId);
                }
            });
        }

        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Season season = seasonRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Season", id));
        if ("CLOSED".equals(season.getStatus().getCode())) {
            throw new BusinessException("Closed seasons cannot be deleted");
        }
        season.setIsDeleted(true);
        seasonRepository.save(season);
        log.info("Season soft-deleted: id={}", id);
    }

    @Override
    @Transactional
    public SeasonTeamResponse enrollTeam(Long seasonId, Long teamId) {
        Season season = seasonRepository.findByIdAndIsDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season", seasonId));

        if ("CLOSED".equals(season.getStatus().getCode())) {
            throw new BusinessException("Cannot enroll teams in a closed season");
        }
        if (seasonTeamRepository.existsBySeasonIdAndTeamIdAndIsDeletedFalse(seasonId, teamId)) {
            throw new BusinessException("Team is already enrolled in this season");
        }

        Team team = teamRepository.findByIdAndIsDeletedFalse(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team", teamId));

        SeasonTeam seasonTeam = new SeasonTeam();
        seasonTeam.setSeason(season);
        seasonTeam.setTeam(team);

        SeasonTeam saved = seasonTeamRepository.save(seasonTeam);
        log.info("Team {} enrolled in season {}", teamId, seasonId);
        return toSeasonTeamResponse(saved);
    }

    @Override
    @Transactional
    public void removeTeam(Long seasonId, Long teamId) {
        SeasonTeam seasonTeam = seasonTeamRepository.findBySeasonIdAndTeamIdAndIsDeletedFalse(seasonId, teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not enrolled in this season"));
        seasonTeam.setIsDeleted(true);
        seasonTeamRepository.save(seasonTeam);
        log.info("Team {} removed from season {}", teamId, seasonId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeasonTeamResponse> getTeams(Long seasonId) {
        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season", seasonId);
        }
        return seasonTeamRepository.findBySeasonIdAndIsDeletedFalse(seasonId)
                .stream().map(this::toSeasonTeamResponse).toList();
    }

    @Override
    @Transactional
    public VenueResponse enrollVenue(Long seasonId, Long venueId) {
        Season season = seasonRepository.findByIdAndIsDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season", seasonId));

        if ("CLOSED".equals(season.getStatus().getCode())) {
            throw new BusinessException("Cannot enroll venues in a closed season");
        }
        if (seasonVenueRepository.existsBySeasonIdAndVenueIdAndIsDeletedFalse(seasonId, venueId)) {
            throw new BusinessException("Venue is already enrolled in this season");
        }

        Venue venue = venueRepository.findByIdAndIsDeletedFalse(venueId)
                .orElseThrow(() -> new ResourceNotFoundException("Venue", venueId));

        SeasonVenue seasonVenue = new SeasonVenue();
        seasonVenue.setSeason(season);
        seasonVenue.setVenue(venue);
        seasonVenueRepository.save(seasonVenue);

        log.info("Venue {} enrolled in season {}", venueId, seasonId);
        return venueService.toResponse(venue);
    }

    @Override
    @Transactional
    public SeasonTeamResponse setFinalPosition(Long seasonId, Long teamId, Integer position) {
        SeasonTeam seasonTeam = seasonTeamRepository
                .findBySeasonIdAndTeamIdAndIsDeletedFalse(seasonId, teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not enrolled in this season"));
        seasonTeam.setFinalPosition(position);
        log.info("Final position set: seasonId={}, teamId={}, position={}", seasonId, teamId, position);
        return toSeasonTeamResponse(seasonTeamRepository.save(seasonTeam));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VenueResponse> getVenues(Long seasonId) {
        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season", seasonId);
        }
        return seasonVenueRepository.findBySeasonIdAndIsDeletedFalse(seasonId)
                .stream()
                .map(sv -> venueService.toResponse(sv.getVenue()))
                .toList();
    }

    private SeasonResponse toResponse(Season season) {
        return SeasonResponse.builder()
                .id(season.getId())
                .leagueId(season.getLeague().getId())
                .leagueName(season.getLeague().getName())
                .name(season.getName())
                .startDate(season.getStartDate())
                .endDate(season.getEndDate())
                .status(season.getStatus().getCode())
                .leagueLockOffsetMinutes(season.getLeagueLockOffsetMinutes())
                .matchLockOffsetMinutes(season.getMatchLockOffsetMinutes())
                .createdAt(season.getCreatedAt())
                .build();
    }

    private SeasonTeamResponse toSeasonTeamResponse(SeasonTeam st) {
        return SeasonTeamResponse.builder()
                .id(st.getId())
                .team(teamService.toResponse(st.getTeam()))
                .finalPosition(st.getFinalPosition())
                .build();
    }
}
