package com.platform.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "investments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "startup_id", nullable = false)
    private Startup startup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "investor_id", nullable = false)
    private Investor investor;

    @Column(nullable = false)
    private Double amount;

    @Column(name = "investment_date")
    private LocalDateTime investmentDate;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "blockchain_tx_hash")
    private String blockchainTxHash;

    @Column(name = "blockchain_synced")
    private Boolean blockchainSynced = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private InvestmentStatus status = InvestmentStatus.PENDING;

    public enum InvestmentStatus {
        PENDING, CONFIRMED, BLOCKCHAIN_RECORDED, FAILED
    }

    @PrePersist
    protected void onCreate() {
        investmentDate = LocalDateTime.now();
    }
}