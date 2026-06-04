package com.divami.familyleague.repository;

import com.divami.familyleague.entity.SeasonStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SeasonStatusRepository extends JpaRepository<SeasonStatus, Long> {
    Optional<SeasonStatus> findByCode(String code);
}
