package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Match;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    Page<Match> findBySeasonIdAndIsDeletedFalse(Long seasonId, Pageable pageable);
    Optional<Match> findByIdAndIsDeletedFalse(Long id);

    // Used by scheduler to lock predictions
    @Query("SELECT m FROM Match m WHERE m.status = 'SCHEDULED' AND m.lockTime <= :now AND m.isDeleted = false")
    List<Match> findMatchesDueForLocking(LocalDateTime now);

    // Used by scheduler to remind users before lock
    List<Match> findByStatusAndLockTimeBetweenAndIsDeletedFalse(
            String status, LocalDateTime from, LocalDateTime to);

    // For league prediction lock: find the first scheduled match in a season
    Optional<Match> findFirstBySeasonIdAndIsDeletedFalseOrderByScheduledTimeAsc(Long seasonId);
}
