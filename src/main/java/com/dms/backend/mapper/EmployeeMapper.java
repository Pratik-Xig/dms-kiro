package com.dms.backend.mapper;

import com.dms.backend.dto.CreateEmployeeRequest;
import com.dms.backend.dto.EmployeeResponse;
import com.dms.backend.dto.UpdateEmployeeRequest;
import com.dms.backend.entity.Employee;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * MapStruct mapper for Employee entity and DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(target = "userId", expression = "java(employee.getUser() != null ? employee.getUser().getId() : null)")
    @Mapping(target = "userName", expression = "java(employee.getUser() != null ? employee.getUser().getName() : null)")
    @Mapping(target = "userEmail", expression = "java(employee.getUser() != null ? employee.getUser().getEmail() : null)")
    @Mapping(target = "userStatus", expression = "java(employee.getUser() != null ? employee.getUser().getStatus() : null)")
    @Mapping(target = "dealerId", expression = "java(employee.getDealer() != null ? employee.getDealer().getId() : null)")
    @Mapping(target = "dealerName", expression = "java(employee.getDealer() != null ? employee.getDealer().getName() : null)")
    @Mapping(target = "joiningDate", expression = "java(employee.getJoiningDate() != null ? employee.getJoiningDate().toString() : null)")
    @Mapping(target = "createdAt", expression = "java(employee.getCreatedAt() != null ? employee.getCreatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    EmployeeResponse toResponse(Employee employee);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Employee toEntity(CreateEmployeeRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "employeeCode", ignore = true)
    @Mapping(target = "joiningDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UpdateEmployeeRequest request, @MappingTarget Employee employee);
}
