package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Player;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    Page<Player> findAllByIsDeletedFalse(Pageable pageable);
    Page<Player> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name, Pageable pageable);
    Optional<Player> findByIdAndIsDeletedFalse(Long id);
}
