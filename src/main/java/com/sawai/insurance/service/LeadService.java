package com.sawai.insurance.service;

import com.sawai.insurance.entity.Lead;
import com.sawai.insurance.exception.ResourceNotFoundException;
import com.sawai.insurance.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeadService {

    @Autowired
    private LeadRepository leadRepository;

    public List<Lead> getAllLeads() {
        return leadRepository.findAll();
    }

    public Lead getLeadById(Long id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));
    }

    public Lead createLead(Lead lead) {
        if (lead.getLeadStatus() == null || lead.getLeadStatus().isBlank()) {
            lead.setLeadStatus("NEW");
        }
        return leadRepository.save(lead);
    }

    public Lead updateLead(Long id, Lead leadDetails) {
        Lead lead = getLeadById(id);
        lead.setProspectName(leadDetails.getProspectName());
        lead.setContactInfo(leadDetails.getContactInfo());
        lead.setReferralSource(leadDetails.getReferralSource());
        lead.setLeadStatus(leadDetails.getLeadStatus());
        lead.setAssignedAgent(leadDetails.getAssignedAgent());
        return leadRepository.save(lead);
    }

    public void deleteLead(Long id) {
        Lead lead = getLeadById(id);
        leadRepository.delete(lead);
    }
}
