package com.sawai.insurance.controller;

import com.sawai.insurance.entity.InsurancePolicy;
import com.sawai.insurance.service.InsurancePolicyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    @Autowired
    private InsurancePolicyService policyService;

    @GetMapping
    public ResponseEntity<List<InsurancePolicy>> getAllPolicies() {
        return ResponseEntity.ok(policyService.getAllPolicies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InsurancePolicy> getPolicyById(@PathVariable Long id) {
        return ResponseEntity.ok(policyService.getPolicyById(id));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<InsurancePolicy>> getPoliciesByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(policyService.getPoliciesByCustomerId(customerId));
    }

    @PostMapping
    public ResponseEntity<InsurancePolicy> createPolicy(@RequestBody Map<String, Object> requestBody) {
        InsurancePolicy policy = new InsurancePolicy();
        policy.setPolicyNumber((String) requestBody.get("policyNumber"));
        policy.setPolicyName((String) requestBody.get("policyName"));
        policy.setPolicyType((String) requestBody.get("policyType"));

        if (requestBody.get("premiumAmount") != null) {
            policy.setPremiumAmount(new java.math.BigDecimal(requestBody.get("premiumAmount").toString()));
        }
        if (requestBody.get("coverageTerm") != null) {
            policy.setCoverageTerm(Integer.parseInt(requestBody.get("coverageTerm").toString()));
        }
        if (requestBody.get("effectiveStartDate") != null) {
            policy.setEffectiveStartDate(java.time.LocalDate.parse(requestBody.get("effectiveStartDate").toString()));
        }

        Long customerId = Long.parseLong(requestBody.get("customerId").toString());
        InsurancePolicy created = policyService.createPolicy(policy, customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InsurancePolicy> updatePolicy(@PathVariable Long id,
                                                         @RequestBody Map<String, Object> requestBody) {
        InsurancePolicy policy = new InsurancePolicy();
        policy.setPolicyNumber((String) requestBody.get("policyNumber"));
        policy.setPolicyName((String) requestBody.get("policyName"));
        policy.setPolicyType((String) requestBody.get("policyType"));

        if (requestBody.get("premiumAmount") != null) {
            policy.setPremiumAmount(new java.math.BigDecimal(requestBody.get("premiumAmount").toString()));
        }
        if (requestBody.get("coverageTerm") != null) {
            policy.setCoverageTerm(Integer.parseInt(requestBody.get("coverageTerm").toString()));
        }
        if (requestBody.get("effectiveStartDate") != null) {
            policy.setEffectiveStartDate(java.time.LocalDate.parse(requestBody.get("effectiveStartDate").toString()));
        }

        Long customerId = requestBody.get("customerId") != null
                ? Long.parseLong(requestBody.get("customerId").toString()) : null;

        return ResponseEntity.ok(policyService.updatePolicy(id, policy, customerId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePolicy(@PathVariable Long id) {
        policyService.deletePolicy(id);
        return ResponseEntity.noContent().build();
    }
}
