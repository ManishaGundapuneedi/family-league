package com.divami.familyleague.repository;

import com.divami.familyleague.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    /** Returns users who have NOT submitted a match prediction for the given match. */
    @Query("SELECT u FROM User u WHERE u.isDeleted = false AND u.id NOT IN " +
           "(SELECT mp.user.id FROM MatchPrediction mp " +
           " WHERE mp.match.id = :matchId AND mp.isDeleted = false)")
    List<User> findUsersWithoutPredictionForMatch(@Param("matchId") Long matchId);

    /** Returns users who have NOT submitted any league prediction for the given season. */
    @Query("SELECT u FROM User u WHERE u.isDeleted = false AND u.id NOT IN " +
           "(SELECT lp.user.id FROM LeaguePrediction lp " +
           " WHERE lp.season.id = :seasonId AND lp.isDeleted = false)")
    List<User> findUsersWithoutLeaguePredictionForSeason(@Param("seasonId") Long seasonId);
}
