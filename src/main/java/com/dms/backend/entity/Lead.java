package com.dms.backend.entity;

import com.dms.backend.enums.LeadStage;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Dealer-scoped sales lead record.
 *
 * <p>Each lead must reference an existing customer.
 */
@Entity
@Table(
    name = "leads",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_lead_dealer_code", columnNames = {"dealer_id", "lead_code"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dealer_id", nullable = false)
    private Dealer dealer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_employee_id")
    private Employee assignedEmployee;

    @Column(name = "lead_code", length = 50, updatable = false)
    private String leadCode;

    @Column(length = 200)
    private String title;

    @Column(length = 100)
    private String source;

    @Column(length = 20)
    private String priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeadStage stage = LeadStage.NEW;

    @Column(name = "interested_model", length = 120)
    private String interestedModel;

    @Column(name = "expected_purchase_timeline", length = 80)
    private String expectedPurchaseTimeline;

    @Column(length = 1000)
    private String notes;

    @Column(name = "next_follow_up_at")
    private LocalDateTime nextFollowUpAt;

    @Column(name = "last_contact_at")
    private LocalDateTime lastContactAt;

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
