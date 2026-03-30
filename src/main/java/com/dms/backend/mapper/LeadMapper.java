package com.dms.backend.mapper;

import com.dms.backend.dto.CreateLeadRequest;
import com.dms.backend.dto.LeadResponse;
import com.dms.backend.dto.UpdateLeadRequest;
import com.dms.backend.entity.Lead;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * MapStruct mapper for Lead entity and DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface LeadMapper {

    @Mapping(target = "dealerId", expression = "java(lead.getDealer() != null ? lead.getDealer().getId() : null)")
    @Mapping(target = "dealerName", expression = "java(lead.getDealer() != null ? lead.getDealer().getName() : null)")
    @Mapping(target = "customerId", expression = "java(lead.getCustomer() != null ? lead.getCustomer().getId() : null)")
    @Mapping(target = "customerName", expression = "java(lead.getCustomer() != null ? lead.getCustomer().getFullName() : null)")
    @Mapping(target = "customerMobile", expression = "java(lead.getCustomer() != null ? lead.getCustomer().getMobileNumber() : null)")
    @Mapping(target = "assignedEmployeeId", expression = "java(lead.getAssignedEmployee() != null ? lead.getAssignedEmployee().getId() : null)")
    @Mapping(target = "assignedEmployeeCode", expression = "java(lead.getAssignedEmployee() != null ? lead.getAssignedEmployee().getEmployeeCode() : null)")
    @Mapping(target = "assignedEmployeeName", expression = "java(lead.getAssignedEmployee() != null && lead.getAssignedEmployee().getUser() != null ? lead.getAssignedEmployee().getUser().getName() : null)")
    @Mapping(target = "nextFollowUpAt", expression = "java(lead.getNextFollowUpAt() != null ? lead.getNextFollowUpAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    @Mapping(target = "lastContactAt", expression = "java(lead.getLastContactAt() != null ? lead.getLastContactAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    @Mapping(target = "createdAt", expression = "java(lead.getCreatedAt() != null ? lead.getCreatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    @Mapping(target = "updatedAt", expression = "java(lead.getUpdatedAt() != null ? lead.getUpdatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    LeadResponse toResponse(Lead lead);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "stage", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Lead toEntity(CreateLeadRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "leadCode", ignore = true)
    @Mapping(target = "stage", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UpdateLeadRequest request, @MappingTarget Lead lead);
}
