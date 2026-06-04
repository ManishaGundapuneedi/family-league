package com.divami.familyleague.repository;

import com.divami.familyleague.entity.SeasonTeam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeasonTeamRepository extends JpaRepository<SeasonTeam, Long> {
    List<SeasonTeam> findBySeasonIdAndIsDeletedFalse(Long seasonId);
    Optional<SeasonTeam> findBySeasonIdAndTeamIdAndIsDeletedFalse(Long seasonId, Long teamId);
    Optional<SeasonTeam> findByIdAndIsDeletedFalse(Long id);
    boolean existsBySeasonIdAndTeamIdAndIsDeletedFalse(Long seasonId, Long teamId);
}
