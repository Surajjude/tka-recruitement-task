package com.sawai.insurance.service;

import com.sawai.insurance.entity.Customer;
import com.sawai.insurance.entity.InsurancePolicy;
import com.sawai.insurance.exception.ResourceNotFoundException;
import com.sawai.insurance.repository.CustomerRepository;
import com.sawai.insurance.repository.InsurancePolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InsurancePolicyService {

    @Autowired
    private InsurancePolicyRepository policyRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public List<InsurancePolicy> getAllPolicies() {
        return policyRepository.findAll();
    }

    public InsurancePolicy getPolicyById(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", "id", id));
    }

    public List<InsurancePolicy> getPoliciesByCustomerId(Long customerId) {
        return policyRepository.findByCustomerCustomerId(customerId);
    }

    public InsurancePolicy createPolicy(InsurancePolicy policy, Long customerId) {
        if (policyRepository.existsByPolicyNumber(policy.getPolicyNumber())) {
            throw new IllegalArgumentException("Policy number already exists: " + policy.getPolicyNumber());
        }
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));
        policy.setCustomer(customer);
        return policyRepository.save(policy);
    }

    public InsurancePolicy updatePolicy(Long id, InsurancePolicy policyDetails, Long customerId) {
        InsurancePolicy policy = getPolicyById(id);

        // Check policy number uniqueness if changing
        if (!policy.getPolicyNumber().equals(policyDetails.getPolicyNumber())
                && policyRepository.existsByPolicyNumber(policyDetails.getPolicyNumber())) {
            throw new IllegalArgumentException("Policy number already exists: " + policyDetails.getPolicyNumber());
        }

        if (customerId != null) {
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));
            policy.setCustomer(customer);
        }

        policy.setPolicyNumber(policyDetails.getPolicyNumber());
        policy.setPolicyName(policyDetails.getPolicyName());
        policy.setPolicyType(policyDetails.getPolicyType());
        policy.setPremiumAmount(policyDetails.getPremiumAmount());
        policy.setCoverageTerm(policyDetails.getCoverageTerm());
        policy.setEffectiveStartDate(policyDetails.getEffectiveStartDate());
        return policyRepository.save(policy);
    }

    public void deletePolicy(Long id) {
        InsurancePolicy policy = getPolicyById(id);
        policyRepository.delete(policy);
    }
}
