package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.common.exception.ResourceNotFoundException;
import com.divami.familyleague.dto.request.MatchRequest;
import com.divami.familyleague.dto.response.MatchResponse;
import com.divami.familyleague.dto.response.MatchTeamInfo;
import com.divami.familyleague.dto.response.MatchVenueInfo;
import com.divami.familyleague.entity.Match;
import com.divami.familyleague.entity.Season;
import com.divami.familyleague.entity.SeasonTeam;
import com.divami.familyleague.entity.SeasonVenue;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.interfaces.MatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private static final String CLOSED = "CLOSED";
    private static final String SCHEDULED = "SCHEDULED";

    private final MatchRepository matchRepository;
    private final SeasonRepository seasonRepository;
    private final SeasonTeamRepository seasonTeamRepository;
    private final SeasonVenueRepository seasonVenueRepository;

    @Override
    @Transactional
    public MatchResponse create(Long seasonId, MatchRequest request) {
        Season season = seasonRepository.findByIdAndIsDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season", seasonId));

        if (CLOSED.equals(season.getStatus().getCode())) {
            throw new BusinessException("Cannot create matches in a closed season");
        }
        if (request.getHomeTeamId().equals(request.getAwayTeamId())) {
            throw new BusinessException("Home team and away team must be different");
        }

        SeasonTeam homeSeasonTeam = seasonTeamRepository
                .findBySeasonIdAndTeamIdAndIsDeletedFalse(seasonId, request.getHomeTeamId())
                .orElseThrow(() -> new BusinessException(
                        "Home team (id=" + request.getHomeTeamId() + ") is not enrolled in this season"));

        SeasonTeam awaySeasonTeam = seasonTeamRepository
                .findBySeasonIdAndTeamIdAndIsDeletedFalse(seasonId, request.getAwayTeamId())
                .orElseThrow(() -> new BusinessException(
                        "Away team (id=" + request.getAwayTeamId() + ") is not enrolled in this season"));

        SeasonVenue seasonVenue = seasonVenueRepository
                .findBySeasonIdAndVenueIdAndIsDeletedFalse(seasonId, request.getVenueId())
                .orElseThrow(() -> new BusinessException(
                        "Venue (id=" + request.getVenueId() + ") is not enrolled in this season"));

        // lock_time = scheduled_time − match_lock_offset_minutes from season config
        LocalDateTime lockTime = request.getScheduledTime()
                .minusMinutes(season.getMatchLockOffsetMinutes());

        Match match = new Match();
        match.setSeason(season);
        match.setHomeTeam(homeSeasonTeam);
        match.setAwayTeam(awaySeasonTeam);
        match.setVenue(seasonVenue);
        match.setScheduledTime(request.getScheduledTime());
        match.setLockTime(lockTime);
        match.setStatus(SCHEDULED);

        Match saved = matchRepository.save(match);
        log.info("Match created: id={}, {} vs {} on {}, lockTime={}",
                saved.getId(),
                homeSeasonTeam.getTeam().getName(),
                awaySeasonTeam.getTeam().getName(),
                saved.getScheduledTime(),
                saved.getLockTime());

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResponse getById(Long id) {
        return matchRepository.findByIdAndIsDeletedFalse(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Match", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MatchResponse> getBySeasonId(Long seasonId, Pageable pageable) {
        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season", seasonId);
        }
        return matchRepository.findBySeasonIdAndIsDeletedFalse(seasonId, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional
    public MatchResponse update(Long id, MatchRequest request) {
        Match match = matchRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match", id));

        if (!SCHEDULED.equals(match.getStatus())) {
            throw new BusinessException("Only SCHEDULED matches can be updated. Current status: " + match.getStatus());
        }
        if (request.getHomeTeamId().equals(request.getAwayTeamId())) {
            throw new BusinessException("Home team and away team must be different");
        }

        Long seasonId = match.getSeason().getId();

        SeasonTeam homeSeasonTeam = seasonTeamRepository
                .findBySeasonIdAndTeamIdAndIsDeletedFalse(seasonId, request.getHomeTeamId())
                .orElseThrow(() -> new BusinessException("Home team is not enrolled in this season"));

        SeasonTeam awaySeasonTeam = seasonTeamRepository
                .findBySeasonIdAndTeamIdAndIsDeletedFalse(seasonId, request.getAwayTeamId())
                .orElseThrow(() -> new BusinessException("Away team is not enrolled in this season"));

        SeasonVenue seasonVenue = seasonVenueRepository
                .findBySeasonIdAndVenueIdAndIsDeletedFalse(seasonId, request.getVenueId())
                .orElseThrow(() -> new BusinessException("Venue is not enrolled in this season"));

        LocalDateTime lockTime = request.getScheduledTime()
                .minusMinutes(match.getSeason().getMatchLockOffsetMinutes());

        match.setHomeTeam(homeSeasonTeam);
        match.setAwayTeam(awaySeasonTeam);
        match.setVenue(seasonVenue);
        match.setScheduledTime(request.getScheduledTime());
        match.setLockTime(lockTime);

        log.info("Match updated: id={}", id);
        return toResponse(matchRepository.save(match));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Match match = matchRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match", id));

        if (!SCHEDULED.equals(match.getStatus())) {
            throw new BusinessException("Only SCHEDULED matches can be deleted. Current status: " + match.getStatus());
        }
        match.setIsDeleted(true);
        matchRepository.save(match);
        log.info("Match soft-deleted: id={}", id);
    }

    public MatchResponse toResponse(Match match) {
        SeasonTeam home = match.getHomeTeam();
        SeasonTeam away = match.getAwayTeam();
        SeasonVenue sv = match.getVenue();

        return MatchResponse.builder()
                .id(match.getId())
                .seasonId(match.getSeason().getId())
                .seasonName(match.getSeason().getName())
                .homeTeam(new MatchTeamInfo(
                        home.getTeam().getId(),
                        home.getTeam().getName(),
                        home.getTeam().getShortCode()))
                .awayTeam(new MatchTeamInfo(
                        away.getTeam().getId(),
                        away.getTeam().getName(),
                        away.getTeam().getShortCode()))
                .venue(new MatchVenueInfo(
                        sv.getVenue().getId(),
                        sv.getVenue().getName(),
                        sv.getVenue().getCity()))
                .scheduledTime(match.getScheduledTime())
                .lockTime(match.getLockTime())
                .status(match.getStatus())
                .createdAt(match.getCreatedAt())
                .build();
    }
}
