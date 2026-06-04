package com.divami.familyleague.entity;

import com.divami.familyleague.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "team")
public class Team extends BaseEntity {

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "short_code", unique = true, length = 10)
    private String shortCode;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;
}
