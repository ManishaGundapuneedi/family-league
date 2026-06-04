package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Venue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {
    Page<Venue> findAllByIsDeletedFalse(Pageable pageable);
    Page<Venue> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name, Pageable pageable);
    Optional<Venue> findByIdAndIsDeletedFalse(Long id);
}
