package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.BusinessException;
import com.divami.familyleague.common.exception.ResourceNotFoundException;
import com.divami.familyleague.dto.request.PlayerRequest;
import com.divami.familyleague.dto.response.PlayerResponse;
import com.divami.familyleague.entity.Player;
import com.divami.familyleague.entity.SeasonTeam;
import com.divami.familyleague.entity.SeasonTeamPlayer;
import com.divami.familyleague.repository.PlayerRepository;
import com.divami.familyleague.repository.SeasonTeamPlayerRepository;
import com.divami.familyleague.repository.SeasonTeamRepository;
import com.divami.familyleague.service.interfaces.PlayerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final SeasonTeamRepository seasonTeamRepository;
    private final SeasonTeamPlayerRepository seasonTeamPlayerRepository;

    @Override
    @Transactional
    public PlayerResponse create(PlayerRequest request) {
        Player player = new Player();
        player.setName(request.getName());
        Player saved = playerRepository.save(player);
        log.info("Player created: id={}, name={}", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PlayerResponse getById(Long id) {
        return playerRepository.findByIdAndIsDeletedFalse(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Player", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PlayerResponse> getAll(String name, Pageable pageable) {
        if (name != null && !name.isBlank()) {
            return playerRepository.findByNameContainingIgnoreCaseAndIsDeletedFalse(name, pageable)
                    .map(this::toResponse);
        }
        return playerRepository.findAllByIsDeletedFalse(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public PlayerResponse update(Long id, PlayerRequest request) {
        Player player = playerRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player", id));
        player.setName(request.getName());
        log.info("Player updated: id={}", id);
        return toResponse(playerRepository.save(player));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Player player = playerRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player", id));
        player.setIsDeleted(true);
        playerRepository.save(player);
        log.info("Player soft-deleted: id={}", id);
    }

    @Override
    @Transactional
    public PlayerResponse assignToSeasonTeam(Long seasonId, Long teamId, Long playerId) {
        SeasonTeam seasonTeam = seasonTeamRepository
                .findBySeasonIdAndTeamIdAndIsDeletedFalse(seasonId, teamId)
                .orElseThrow(() -> new BusinessException("Team is not enrolled in this season"));

        Player player = playerRepository.findByIdAndIsDeletedFalse(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));

        boolean alreadyAssigned = seasonTeamPlayerRepository
                .findBySeasonTeamIdAndPlayerIdAndIsDeletedFalse(seasonTeam.getId(), playerId)
                .isPresent();

        if (alreadyAssigned) {
            throw new BusinessException("Player is already assigned to this team in this season");
        }

        SeasonTeamPlayer stp = new SeasonTeamPlayer();
        stp.setSeasonTeam(seasonTeam);
        stp.setPlayer(player);
        seasonTeamPlayerRepository.save(stp);

        log.info("Player {} assigned to seasonTeam {}", playerId, seasonTeam.getId());
        return toResponse(player);
    }

    @Override
    @Transactional
    public void removeFromSeasonTeam(Long seasonId, Long teamId, Long playerId) {
        SeasonTeam seasonTeam = seasonTeamRepository
                .findBySeasonIdAndTeamIdAndIsDeletedFalse(seasonId, teamId)
                .orElseThrow(() -> new BusinessException("Team is not enrolled in this season"));

        SeasonTeamPlayer stp = seasonTeamPlayerRepository
                .findBySeasonTeamIdAndPlayerIdAndIsDeletedFalse(seasonTeam.getId(), playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player is not in this team's roster"));

        stp.setIsDeleted(true);
        seasonTeamPlayerRepository.save(stp);
        log.info("Player {} removed from seasonTeam {}", playerId, seasonTeam.getId());
    }

    public PlayerResponse toResponse(Player player) {
        return PlayerResponse.builder()
                .id(player.getId())
                .name(player.getName())
                .createdAt(player.getCreatedAt())
                .build();
    }
}
