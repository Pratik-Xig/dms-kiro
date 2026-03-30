package com.dms.backend.mapper;

import com.dms.backend.dto.CreateQuotationRequest;
import com.dms.backend.dto.QuotationResponse;
import com.dms.backend.dto.UpdateQuotationRequest;
import com.dms.backend.entity.Quotation;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * MapStruct mapper for Quotation entity and DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface QuotationMapper {

    @Mapping(target = "leadId", expression = "java(quotation.getLead() != null ? quotation.getLead().getId() : null)")
    @Mapping(target = "leadCode", expression = "java(quotation.getLead() != null ? quotation.getLead().getLeadCode() : null)")
    @Mapping(target = "customerId", expression = "java(quotation.getCustomer() != null ? quotation.getCustomer().getId() : null)")
    @Mapping(target = "customerName", expression = "java(quotation.getCustomer() != null ? quotation.getCustomer().getFullName() : null)")
    @Mapping(target = "dealerId", expression = "java(quotation.getDealer() != null ? quotation.getDealer().getId() : null)")
    @Mapping(target = "dealerName", expression = "java(quotation.getDealer() != null ? quotation.getDealer().getName() : null)")
    @Mapping(target = "assignedEmployeeId", expression = "java(quotation.getAssignedEmployee() != null ? quotation.getAssignedEmployee().getId() : null)")
    @Mapping(target = "assignedEmployeeCode", expression = "java(quotation.getAssignedEmployee() != null ? quotation.getAssignedEmployee().getEmployeeCode() : null)")
    @Mapping(target = "assignedEmployeeName", expression = "java(quotation.getAssignedEmployee() != null && quotation.getAssignedEmployee().getUser() != null ? quotation.getAssignedEmployee().getUser().getName() : null)")
    @Mapping(target = "validUntil", expression = "java(quotation.getValidUntil() != null ? quotation.getValidUntil().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    @Mapping(target = "createdAt", expression = "java(quotation.getCreatedAt() != null ? quotation.getCreatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    @Mapping(target = "updatedAt", expression = "java(quotation.getUpdatedAt() != null ? quotation.getUpdatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    QuotationResponse toResponse(Quotation quotation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lead", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "finalAmount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Quotation toEntity(CreateQuotationRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lead", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "quotationCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "finalAmount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UpdateQuotationRequest request, @MappingTarget Quotation quotation);
}
