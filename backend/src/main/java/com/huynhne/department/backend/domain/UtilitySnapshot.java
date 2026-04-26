package com.huynhne.department.backend.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "utility_snapshots")
public class UtilitySnapshot extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDate billingMonth;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal electricityPrevious;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal electricityCurrent;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal electricityUsage;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal electricityUnitPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal electricityCost;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal waterPrevious;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal waterCurrent;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal waterUsage;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal waterUnitPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal waterCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCost;

    @Column(length = 500)
    private String electricityImageUrl;

    @Column(length = 500)
    private String electricityPublicId;

    @Column(length = 500)
    private String waterImageUrl;

    @Column(length = 500)
    private String waterPublicId;
}
