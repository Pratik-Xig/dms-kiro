package com.dms.backend.service;

import com.dms.backend.dto.BookingFilterRequest;
import com.dms.backend.dto.BookingResponse;
import com.dms.backend.dto.ChangeBookingStatusRequest;
import com.dms.backend.dto.CreateBookingRequest;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateBookingRequest;

/**
 * Contract for booking-domain operations.
 */
public interface BookingService {

    BookingResponse createBooking(CreateBookingRequest request);

    BookingResponse updateBooking(Long bookingId, UpdateBookingRequest request);

    BookingResponse changeBookingStatus(Long bookingId, ChangeBookingStatusRequest request);

    BookingResponse findBookingById(Long bookingId);

    PagedResponse<BookingResponse> searchBookings(BookingFilterRequest request);

    void softDeleteBooking(Long bookingId);
}
