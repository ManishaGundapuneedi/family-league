package com.divami.familyleague.entity;

import com.divami.familyleague.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "season")
public class Season extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id", nullable = false)
    private League league;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", nullable = false)
    private SeasonStatus status;

    // Stored with unit in the name to remove ambiguity (4 hrs = 240 mins)
    @Column(name = "league_lock_offset_minutes", nullable = false)
    private Integer leagueLockOffsetMinutes = 240;

    @Column(name = "match_lock_offset_minutes", nullable = false)
    private Integer matchLockOffsetMinutes = 60;
}
