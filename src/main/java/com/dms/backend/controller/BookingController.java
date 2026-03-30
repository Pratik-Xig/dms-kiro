package com.dms.backend.controller;

import com.dms.backend.dto.ApiResponse;
import com.dms.backend.dto.BookingFilterRequest;
import com.dms.backend.dto.BookingResponse;
import com.dms.backend.dto.ChangeBookingStatusRequest;
import com.dms.backend.dto.CreateBookingRequest;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateBookingRequest;
import com.dms.backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Booking-domain controller.
 *
 * <p>Thin controller: validate request, delegate to service, return ApiResponse.
 */
@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody CreateBookingRequest request) {
        BookingResponse response = bookingService.createBooking(request);
        return ResponseEntity.ok(ApiResponse.success("Booking created", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> updateBooking(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBookingRequest request) {
        BookingResponse response = bookingService.updateBooking(id, request);
        return ResponseEntity.ok(ApiResponse.success("Booking updated", response));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<BookingResponse>> changeBookingStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeBookingStatusRequest request) {
        BookingResponse response = bookingService.changeBookingStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Booking status updated", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> softDeleteBooking(@PathVariable Long id) {
        bookingService.softDeleteBooking(id);
        return ResponseEntity.ok(ApiResponse.success("Booking deleted", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> findBookingById(@PathVariable Long id) {
        BookingResponse response = bookingService.findBookingById(id);
        return ResponseEntity.ok(ApiResponse.success("Booking retrieved", response));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<BookingResponse>>> searchBookings(
            @Valid @RequestBody BookingFilterRequest request) {
        PagedResponse<BookingResponse> response = bookingService.searchBookings(request);
        return ResponseEntity.ok(ApiResponse.paged("Bookings retrieved", response));
    }
}
