package com.divami.familyleague.repository;

import com.divami.familyleague.entity.PlayerSkillAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerSkillAssignmentRepository extends JpaRepository<PlayerSkillAssignment, Long> {
}
