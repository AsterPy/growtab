package com.mylian.growtab.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "plants")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Plant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "growth_difficulty", nullable = false, precision = 5, scale = 2)
    private BigDecimal growthDifficulty;

    @Column(name = "max_stages", nullable = false)
    private int maxStages;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "stages_config")
    private String stagesConfig;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}