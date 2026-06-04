package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Sport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SportRepository extends JpaRepository<Sport, Long> {
    List<Sport> findAll();
    Optional<Sport> findByNameIgnoreCase(String name);
}
