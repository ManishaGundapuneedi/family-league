package com.divami.familyleague.entity;

import com.divami.familyleague.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "match")
public class Match extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false)
    private Season season;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "home_team_id", nullable = false)
    private SeasonTeam homeTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "away_team_id", nullable = false)
    private SeasonTeam awayTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venue_id", nullable = false)
    private SeasonVenue venue;

    @Column(name = "scheduled_time", nullable = false)
    private LocalDateTime scheduledTime;

    // Stored explicitly so DB-level lock enforcement is possible via trigger/check
    @Column(name = "lock_time", nullable = false)
    private LocalDateTime lockTime;

    // SCHEDULED, LOCKED, COMPLETED — 3-value linear flow; not a lookup table
    @Column(name = "status", nullable = false, length = 20)
    private String status = "SCHEDULED";
}
