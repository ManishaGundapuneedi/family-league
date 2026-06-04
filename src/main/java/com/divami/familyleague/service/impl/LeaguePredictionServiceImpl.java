package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.common.exception.ResourceNotFoundException;
import com.divami.familyleague.common.util.SecurityUtils;
import com.divami.familyleague.dto.request.LeaguePredictionItem;
import com.divami.familyleague.dto.request.LeaguePredictionRequest;
import com.divami.familyleague.dto.response.LeaguePredictionResponse;
import com.divami.familyleague.entity.*;
import com.divami.familyleague.repository.*;
import com.divami.familyleague.service.interfaces.LeaguePredictionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaguePredictionServiceImpl implements LeaguePredictionService {

    private final LeaguePredictionRepository predictionRepository;
    private final SeasonRepository seasonRepository;
    private final SeasonTeamRepository seasonTeamRepository;
    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public List<LeaguePredictionResponse> createOrUpdate(Long seasonId, LeaguePredictionRequest request) {
        Season season = seasonRepository.findByIdAndIsDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season", seasonId));

        if (isLeagueLocked(season)) {
            throw new BusinessException(
                    "League prediction window is closed (locked 4 hours before the first match)",
                    HttpStatus.LOCKED);
        }

        User currentUser = securityUtils.currentUser();
        validatePredictions(seasonId, request.getPredictions());

        // Soft-delete all existing predictions for this user+season, then recreate
        List<LeaguePrediction> existing =
                predictionRepository.findByUserIdAndSeasonIdAndIsDeletedFalse(currentUser.getId(), seasonId);
        existing.forEach(p -> p.setIsDeleted(true));
        predictionRepository.saveAll(existing);

        List<LeaguePrediction> created = request.getPredictions().stream().map(item -> {
            Team team = teamRepository.findByIdAndIsDeletedFalse(item.getTeamId()).orElseThrow(
                    () -> new ResourceNotFoundException("Team", item.getTeamId()));

            LeaguePrediction p = new LeaguePrediction();
            p.setUser(currentUser);
            p.setSeason(season);
            p.setTeam(team);
            p.setPredictedPosition(item.getPredictedPosition());
            return p;
        }).toList();

        List<LeaguePrediction> saved = predictionRepository.saveAll(created);
        log.info("League predictions saved: userId={}, seasonId={}, count={}",
                currentUser.getId(), seasonId, saved.size());
        return saved.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaguePredictionResponse> getMyPredictions(Long seasonId) {
        if (!seasonRepository.existsById(seasonId)) {
            throw new ResourceNotFoundException("Season", seasonId);
        }
        Long userId = securityUtils.currentUserId();
        return predictionRepository.findByUserIdAndSeasonIdAndIsDeletedFalse(userId, seasonId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaguePredictionResponse> getAllForSeason(Long seasonId) {
        Season season = seasonRepository.findByIdAndIsDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season", seasonId));

        if (!isLeagueLocked(season)) {
            throw new BusinessException(
                    "League predictions are not yet visible — window is still open",
                    HttpStatus.LOCKED);
        }

        return predictionRepository.findBySeasonIdAndIsDeletedFalse(seasonId)
                .stream().map(this::toResponse).toList();
    }

    // League predictions lock 4 hours before the first match of the season
    private boolean isLeagueLocked(Season season) {
        return matchRepository
                .findFirstBySeasonIdAndIsDeletedFalseOrderByScheduledTimeAsc(season.getId())
                .map(firstMatch -> {
                    LocalDateTime leagueLockTime = firstMatch.getScheduledTime()
                            .minusMinutes(season.getLeagueLockOffsetMinutes());
                    return !LocalDateTime.now().isBefore(leagueLockTime);
                })
                .orElse(false); // no matches yet → window still open
    }

    private void validatePredictions(Long seasonId, List<LeaguePredictionItem> items) {
        // All predicted teams must be enrolled in the season
        Set<Long> enrolledTeamIds = seasonTeamRepository.findBySeasonIdAndIsDeletedFalse(seasonId)
                .stream().map(st -> st.getTeam().getId()).collect(Collectors.toSet());

        Set<Long> predictedTeamIds = items.stream()
                .map(LeaguePredictionItem::getTeamId).collect(Collectors.toSet());

        Set<Long> notEnrolled = predictedTeamIds.stream()
                .filter(id -> !enrolledTeamIds.contains(id)).collect(Collectors.toSet());
        if (!notEnrolled.isEmpty()) {
            throw new BusinessException("Teams not enrolled in this season: " + notEnrolled);
        }

        // No duplicate positions
        Set<Integer> positions = items.stream()
                .map(LeaguePredictionItem::getPredictedPosition).collect(Collectors.toSet());
        if (positions.size() != items.size()) {
            throw new BusinessException("Duplicate positions in prediction — each position must be unique");
        }

        // No duplicate teams
        if (predictedTeamIds.size() != items.size()) {
            throw new BusinessException("Duplicate teams in prediction — each team can only appear once");
        }
    }

    private LeaguePredictionResponse toResponse(LeaguePrediction p) {
        return LeaguePredictionResponse.builder()
                .id(p.getId())
                .seasonId(p.getSeason().getId())
                .userId(p.getUser().getId())
                .username(p.getUser().getUsername())
                .teamId(p.getTeam().getId())
                .teamName(p.getTeam().getName())
                .predictedPosition(p.getPredictedPosition())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
