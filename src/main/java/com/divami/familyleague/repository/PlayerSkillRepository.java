package com.divami.familyleague.repository;

import com.divami.familyleague.entity.PlayerSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerSkillRepository extends JpaRepository<PlayerSkill, Long> {
}
