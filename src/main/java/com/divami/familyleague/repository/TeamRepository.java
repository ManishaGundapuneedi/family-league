package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    Page<Team> findAllByIsDeletedFalse(Pageable pageable);
    Page<Team> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name, Pageable pageable);
    Optional<Team> findByIdAndIsDeletedFalse(Long id);
    boolean existsByNameIgnoreCaseAndIsDeletedFalse(String name);
}
