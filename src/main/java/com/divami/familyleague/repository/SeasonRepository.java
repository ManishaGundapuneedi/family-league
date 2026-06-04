package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Season;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeasonRepository extends JpaRepository<Season, Long> {
    Page<Season> findByLeagueIdAndIsDeletedFalse(Long leagueId, Pageable pageable);
    Optional<Season> findByIdAndIsDeletedFalse(Long id);
    List<Season> findByIsDeletedFalse();
}
