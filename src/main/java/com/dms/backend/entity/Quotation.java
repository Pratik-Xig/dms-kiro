package com.dms.backend.entity;

import com.dms.backend.enums.QuotationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Sales quotation linked to a lead and customer.
 *
 * <p>Design constraints:
 * <ul>
 *   <li>Must always belong to a Lead and Customer</li>
 *   <li>dealerId must match lead.dealerId and customer.dealerId</li>
 *   <li>Single editable row per quotation with version tracking</li>
 *   <li>finalAmount always calculated in service, never from request</li>
 *   <li>Status machine: DRAFT → QUOTED/REJECTED/EXPIRED; QUOTED → ACCEPTED/REJECTED/EXPIRED;
 *       ACCEPTED → CONVERTED_TO_BOOKING</li>
 *   <li>Soft delete only</li>
 * </ul>
 */
@Entity
@Table(
    name = "quotations",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_quotation_dealer_code", columnNames = {"dealer_id", "quotation_code"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Quotation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dealer_id", nullable = false)
    private Dealer dealer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_employee_id")
    private Employee assignedEmployee;

    @Column(name = "quotation_code", length = 50, updatable = false)
    private String quotationCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuotationStatus status = QuotationStatus.DRAFT;

    @Column(name = "version", nullable = false)
    private Integer version = 1;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    @Column(name = "discount_amount")
    private BigDecimal discountAmount;

    @Column(name = "tax_percentage")
    private BigDecimal taxPercentage;

    @Column(name = "final_amount")
    private BigDecimal finalAmount;

    @Column(name = "valid_until")
    private LocalDateTime validUntil;

    @Column(length = 1000)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
