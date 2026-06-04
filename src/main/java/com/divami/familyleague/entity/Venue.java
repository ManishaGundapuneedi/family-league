package com.divami.familyleague.entity;

import com.divami.familyleague.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "venue")
public class Venue extends BaseEntity {

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    // ISO 3-char country code — VARCHAR(3) so Hibernate validates correctly against PostgreSQL
    @Column(name = "country", nullable = false, length = 3)
    private String country;

    @Column(name = "capacity")
    private Integer capacity;
}
