package com.dms.backend.service;

import com.dms.backend.dto.AssignLeadRequest;
import com.dms.backend.dto.ChangeLeadStageRequest;
import com.dms.backend.dto.CreateLeadRequest;
import com.dms.backend.dto.LeadFilterRequest;
import com.dms.backend.dto.LeadResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateLeadRequest;

/**
 * Contract for lead-domain operations.
 */
public interface LeadService {

    LeadResponse createLead(CreateLeadRequest request);

    LeadResponse updateLead(Long leadId, UpdateLeadRequest request);

    LeadResponse assignLead(Long leadId, AssignLeadRequest request);

    LeadResponse changeLeadStage(Long leadId, ChangeLeadStageRequest request);

    LeadResponse findLeadById(Long leadId);

    PagedResponse<LeadResponse> searchLeads(LeadFilterRequest request);

    void softDeleteLead(Long leadId);
}
