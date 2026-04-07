package com.platform.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "startups")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Startup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "startup_name")
    private String startupName;

    @Enumerated(EnumType.STRING)
    @Column(name = "industry_type")
    private IndustryType industryType;

    @Column(name = "founders_count")
    private Integer foundersCount;

    @Column(name = "founders_different_nationality")
    private Integer foundersDifferentNationality;

    @Column(name = "founders_entrepreneurial_background")
    private Integer foundersEntrepreneurialBackground;

    @Column(name = "founders_male_count")
    private Integer foundersMaleCount;

    @Column(name = "founders_female_count")
    private Integer foundersFemaleCount;

    @Column(name = "founders_degree")
    private Integer foundersDegree;

    @Column(name = "round_count")
    private Integer roundCount;

    @Column(name = "investor_count")
    private Integer investorCount;

    @Column(name = "lead_investor_count")
    private Integer leadInvestorCount;

    @Column(name = "total_funding_amount")
    private Double totalFundingAmount;

    @Column(name = "last_round_investors_count")
    private Integer lastRoundInvestorsCount;

    @Column(name = "last_raised_amount")
    private Double lastRaisedAmount;

    @Column(name = "timelapse_until_fifth_year")
    private Double timelapseUntilFifthYear;

    @Column(name = "facebook_followers")
    private Long facebookFollowers;

    @Column(name = "twitter_followers")
    private Long twitterFollowers;

    @Column(name = "linkedin_followers")
    private Long linkedinFollowers;

    @Column(name = "employees_on_linkedin")
    private Integer employeesOnLinkedin;

    @Column(name = "trade_names_count")
    private Integer tradeNamesCount;

    @Column(name = "inventions_count")
    private Integer inventionsCount;

    @Column(name = "startup_age")
    private Integer startupAge;

    @Column(name = "success_prediction_score")
    private Double successPredictionScore;

    @Column(name = "prediction_updated_at")
    private LocalDateTime predictionUpdatedAt;

    @Column(name = "prediction_explanation", columnDefinition = "TEXT")
    private String predictionExplanation;

    @Column(name = "blockchain_tx_hash")
    private String blockchainTxHash;

    @Column(name = "blockchain_synced")
    private Boolean blockchainSynced = false;

    @Column(name = "blockchain_synced_at")
    private LocalDateTime blockchainSyncedAt;

    @OneToMany(mappedBy = "startup", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Investment> investments;

    @Column(name = "total_invested_amount")
    private Double totalInvestedAmount = 0.0;

    @Column(name = "total_investors")
    private Integer totalInvestors = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum IndustryType {
        B2B_SOFTWARE_AND_SERVICES("B2B Software and Services"),
        CONSUMER("Consumer"),
        HEALTHCARE("Healthcare"),
        FINANCIAL("Financial"),
        EDUCATION("Education"),
        REAL_ESTATE_AND_CONSTRUCTION("Real Estate and Construction"),
        INDUSTRIALS("Industrials"),
        GOVERNMENT("Government"),
        UNSPECIFIED("Unspecified");

        private final String displayName;
        IndustryType(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}