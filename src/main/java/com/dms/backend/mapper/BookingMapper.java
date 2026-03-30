package com.dms.backend.mapper;

import com.dms.backend.dto.BookingResponse;
import com.dms.backend.dto.CreateBookingRequest;
import com.dms.backend.dto.UpdateBookingRequest;
import com.dms.backend.entity.Booking;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * MapStruct mapper for Booking entity and DTO conversion.
 */
@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(target = "quotationId", expression = "java(booking.getQuotation() != null ? booking.getQuotation().getId() : null)")
    @Mapping(target = "quotationCode", expression = "java(booking.getQuotation() != null ? booking.getQuotation().getQuotationCode() : null)")
    @Mapping(target = "leadId", expression = "java(booking.getLead() != null ? booking.getLead().getId() : null)")
    @Mapping(target = "leadCode", expression = "java(booking.getLead() != null ? booking.getLead().getLeadCode() : null)")
    @Mapping(target = "customerId", expression = "java(booking.getCustomer() != null ? booking.getCustomer().getId() : null)")
    @Mapping(target = "customerName", expression = "java(booking.getCustomer() != null ? booking.getCustomer().getFullName() : null)")
    @Mapping(target = "dealerId", expression = "java(booking.getDealer() != null ? booking.getDealer().getId() : null)")
    @Mapping(target = "dealerName", expression = "java(booking.getDealer() != null ? booking.getDealer().getName() : null)")
    @Mapping(target = "assignedEmployeeId", expression = "java(booking.getAssignedEmployee() != null ? booking.getAssignedEmployee().getId() : null)")
    @Mapping(target = "assignedEmployeeCode", expression = "java(booking.getAssignedEmployee() != null ? booking.getAssignedEmployee().getEmployeeCode() : null)")
    @Mapping(target = "assignedEmployeeName", expression = "java(booking.getAssignedEmployee() != null && booking.getAssignedEmployee().getUser() != null ? booking.getAssignedEmployee().getUser().getName() : null)")
    @Mapping(target = "bookingDate", expression = "java(booking.getBookingDate() != null ? booking.getBookingDate().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    @Mapping(target = "expectedDeliveryDate", expression = "java(booking.getExpectedDeliveryDate() != null ? booking.getExpectedDeliveryDate().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    @Mapping(target = "createdAt", expression = "java(booking.getCreatedAt() != null ? booking.getCreatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    @Mapping(target = "updatedAt", expression = "java(booking.getUpdatedAt() != null ? booking.getUpdatedAt().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)")
    BookingResponse toResponse(Booking booking);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "quotation", ignore = true)
    @Mapping(target = "lead", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "bookingAmount", ignore = true)
    @Mapping(target = "balanceAmount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Booking toEntity(CreateBookingRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "quotation", ignore = true)
    @Mapping(target = "lead", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "dealer", ignore = true)
    @Mapping(target = "assignedEmployee", ignore = true)
    @Mapping(target = "bookingCode", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "bookingAmount", ignore = true)
    @Mapping(target = "balanceAmount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(UpdateBookingRequest request, @MappingTarget Booking booking);
}
