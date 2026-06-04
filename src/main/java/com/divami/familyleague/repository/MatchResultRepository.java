package com.divami.familyleague.repository;

import com.divami.familyleague.entity.MatchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {
    Optional<MatchResult> findByMatchIdAndIsDeletedFalse(Long matchId);
    boolean existsByMatchIdAndIsDeletedFalse(Long matchId);
}
