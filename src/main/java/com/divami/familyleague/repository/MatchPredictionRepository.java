package com.divami.familyleague.repository;

import com.divami.familyleague.entity.MatchPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchPredictionRepository extends JpaRepository<MatchPrediction, Long> {
    Optional<MatchPrediction> findByUserIdAndMatchId(Long userId, Long matchId);
    List<MatchPrediction> findByMatchIdAndIsDeletedFalse(Long matchId);
    List<MatchPrediction> findByUserIdAndIsDeletedFalse(Long userId);
}
