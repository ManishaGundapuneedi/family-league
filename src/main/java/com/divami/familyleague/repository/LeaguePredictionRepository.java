package com.divami.familyleague.repository;

import com.divami.familyleague.entity.LeaguePrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaguePredictionRepository extends JpaRepository<LeaguePrediction, Long> {
    List<LeaguePrediction> findByUserIdAndSeasonIdAndIsDeletedFalse(Long userId, Long seasonId);
    List<LeaguePrediction> findBySeasonIdAndIsDeletedFalse(Long seasonId);
    Optional<LeaguePrediction> findByUserIdAndSeasonIdAndTeamIdAndIsDeletedFalse(Long userId, Long seasonId, Long teamId);
}
