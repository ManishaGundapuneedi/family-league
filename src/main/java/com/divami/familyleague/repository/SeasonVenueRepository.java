package com.divami.familyleague.repository;

import com.divami.familyleague.entity.SeasonVenue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeasonVenueRepository extends JpaRepository<SeasonVenue, Long> {
    List<SeasonVenue> findBySeasonIdAndIsDeletedFalse(Long seasonId);
    boolean existsBySeasonIdAndVenueIdAndIsDeletedFalse(Long seasonId, Long venueId);
    Optional<SeasonVenue> findBySeasonIdAndVenueIdAndIsDeletedFalse(Long seasonId, Long venueId);
}
