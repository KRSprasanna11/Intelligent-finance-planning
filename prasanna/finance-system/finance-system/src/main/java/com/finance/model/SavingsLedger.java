package com.finance.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "savings_ledger")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SavingsLedger {

    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY)
    private Long id;

    // ==========================================
    // USER RELATIONSHIP
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false)
    private User user;

    // ==========================================
    // TOTAL SAVINGS BALANCE
    // ==========================================

    // Current total bank savings
    @Column(name = "total_savings",
            nullable = false)
    private Double totalSavings = 0.0;

    // ==========================================
    // LAST TRANSFER INFO
    // ==========================================

    // Amount transferred in last month-end
    @Column(name = "last_transfer_amount")
    private Double lastTransferAmount = 0.0;

    // Date of last transfer
    @Column(name = "last_transfer_date")
    private LocalDateTime lastTransferDate;

    // Month-year of last transfer
    // e.g. "MARCH-2026"
    @Column(name = "last_transfer_month")
    private String lastTransferMonth;

    // ==========================================
    // AUTO TRANSFER SETTINGS
    // ==========================================

    // Whether auto-transfer is enabled
    @Column(name = "auto_transfer_enabled")
    private Boolean autoTransferEnabled = true;

    // ==========================================
    // TIMESTAMPS
    // ==========================================

    @Column(name = "created_at",
            updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.totalSavings == null) {
            this.totalSavings = 0.0;
        }
        if (this.lastTransferAmount == null) {
            this.lastTransferAmount = 0.0;
        }
        if (this.autoTransferEnabled == null) {
            this.autoTransferEnabled = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}