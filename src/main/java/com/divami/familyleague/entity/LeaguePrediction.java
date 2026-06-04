package com.divami.familyleague.entity;

import com.divami.familyleague.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "league_prediction",
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"user_id", "season_id", "predicted_position"}),
            @UniqueConstraint(columnNames = {"user_id", "season_id", "team_id"})
        })
public class LeaguePrediction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false)
    private Season season;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    // 1 = champion, 2 = runner-up, ... n
    @Column(name = "predicted_position", nullable = false)
    private Integer predictedPosition;
}
