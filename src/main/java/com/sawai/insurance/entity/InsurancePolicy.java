package com.sawai.insurance.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "insurance_policies")
public class InsurancePolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Policy number is required")
    @Column(name = "policy_number", nullable = false, unique = true, length = 50)
    private String policyNumber;

    @NotBlank(message = "Policy name is required")
    @Column(name = "policy_name", nullable = false, length = 200)
    private String policyName;

    @Column(name = "policy_type", length = 50)
    private String policyType;

    @Column(name = "premium_amount", precision = 12, scale = 2)
    private BigDecimal premiumAmount;

    @Column(name = "coverage_term")
    private Integer coverageTerm; // in months

    @Column(name = "effective_start_date")
    private LocalDate effectiveStartDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // Constructors
    public InsurancePolicy() {}

    public InsurancePolicy(String policyNumber, String policyName, String policyType,
                           BigDecimal premiumAmount, Integer coverageTerm,
                           LocalDate effectiveStartDate, Customer customer) {
        this.policyNumber = policyNumber;
        this.policyName = policyName;
        this.policyType = policyType;
        this.premiumAmount = premiumAmount;
        this.coverageTerm = coverageTerm;
        this.effectiveStartDate = effectiveStartDate;
        this.customer = customer;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }

    public String getPolicyType() { return policyType; }
    public void setPolicyType(String policyType) { this.policyType = policyType; }

    public BigDecimal getPremiumAmount() { return premiumAmount; }
    public void setPremiumAmount(BigDecimal premiumAmount) { this.premiumAmount = premiumAmount; }

    public Integer getCoverageTerm() { return coverageTerm; }
    public void setCoverageTerm(Integer coverageTerm) { this.coverageTerm = coverageTerm; }

    public LocalDate getEffectiveStartDate() { return effectiveStartDate; }
    public void setEffectiveStartDate(LocalDate effectiveStartDate) { this.effectiveStartDate = effectiveStartDate; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
}
