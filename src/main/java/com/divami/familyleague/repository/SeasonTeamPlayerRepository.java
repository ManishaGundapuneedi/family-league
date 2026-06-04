package com.divami.familyleague.repository;

import com.divami.familyleague.entity.SeasonTeamPlayer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeasonTeamPlayerRepository extends JpaRepository<SeasonTeamPlayer, Long> {
    List<SeasonTeamPlayer> findBySeasonTeamIdAndIsDeletedFalse(Long seasonTeamId);
    Optional<SeasonTeamPlayer> findBySeasonTeamIdAndPlayerIdAndIsDeletedFalse(Long seasonTeamId, Long playerId);
}
