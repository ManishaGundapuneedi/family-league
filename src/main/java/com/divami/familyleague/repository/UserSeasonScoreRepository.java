package com.divami.familyleague.repository;

import com.divami.familyleague.entity.UserSeasonScore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSeasonScoreRepository extends JpaRepository<UserSeasonScore, Long> {
    Optional<UserSeasonScore> findByUserIdAndSeasonIdAndIsDeletedFalse(Long userId, Long seasonId);
    Page<UserSeasonScore> findBySeasonIdAndIsDeletedFalseOrderByRankAsc(Long seasonId, Pageable pageable);
    List<UserSeasonScore> findBySeasonIdAndIsDeletedFalse(Long seasonId);
}
