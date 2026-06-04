package com.divami.familyleague.repository;

import com.divami.familyleague.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    @Query("SELECT ur.user FROM UserRole ur WHERE ur.role.name = :roleName")
    List<com.divami.familyleague.entity.User> findUsersByRoleName(String roleName);
}
