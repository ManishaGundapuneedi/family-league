package com.divami.familyleague.entity;

import com.divami.familyleague.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "user_season_score",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "season_id"}))
public class UserSeasonScore extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false)
    private Season season;

    // System-calculated only — never accepted via API
    @Column(name = "total_points", nullable = false)
    private Integer totalPoints = 0;

    @Column(name = "rank")
    private Integer rank;

    @Column(name = "last_calculated_at")
    private LocalDateTime lastCalculatedAt;
}
