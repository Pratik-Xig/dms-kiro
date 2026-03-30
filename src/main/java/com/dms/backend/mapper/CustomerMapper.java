package com.dms.backend.mapper;

import com.dms.backend.dto.CreateCustomerRequest;
import com.dms.backend.dto.CustomerResponse;
import com.dms.backend.dto.UpdateCustomerRequest;
import com.dms.backend.entity.Customer;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * MapStruct mapper for Customer entity and DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "dealerId", expression = "java(customer.getDealer() != null ? customer.getDealer().getId() : null)")
    @Mapping(target = "dealerName", expression = "java(customer.getDealer() != null ? customer.getDealer().getName() : null)")
    @Mapping(target = "assignedEmployeeId", expression = "java(customer.getAssignedEmployee() != null ? customer.getAssignedEmployee().getId() : null)")
    @Mapping(target = "assignedEmployeeCode", expression = "java(customer.getAssignedEmployee() != null ? customer.getAssignedEmployee().getEmployeeCode() : null)")
    @Mapping(target = "assignedEmployeeName", expression = "java(customer.getAssignedEmployee() != null && customer.getAssignedEmployee().getUser() != null ? customer.getAssignedEmployee().getUser().getName() : null)")
    @Mapping(target = "dateOfBirth", expression = "java(customer.getDateOfBirth() != null ? customer.getDateOfBirth().toString() : null)")
    @Mapping(target = "createdAt", expression = "java(customer.getCreatedAt() != null ? customer.getCreatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    @Mapping(target = "updatedAt", expression = "java(customer.getUpdatedAt() != null ? customer.getUpdatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    CustomerResponse toResponse(Customer customer);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Customer toEntity(CreateCustomerRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "customerCode", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UpdateCustomerRequest request, @MappingTarget Customer customer);
}
