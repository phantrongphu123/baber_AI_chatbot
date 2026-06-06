package com.barber.ai.dto;

import com.barber.ai.entity.Booking;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookingDTO(
        String bookingCode,
        String customerName,
        String barberName,
        LocalDate bookingDate,
        LocalTime startTime,
        LocalTime endTime,
        String status,
        Double totalPrice
) {
    public static BookingDTO fromEntity(Booking entity) {
        if (entity == null) return null;
        return new BookingDTO(
                entity.getBookingCode(),
                entity.getCustomerName(),
                entity.getBarber() != null ? entity.getBarber().getName() : "N/A",
                entity.getBookingDate(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getBookingStatus(),
                entity.getTotalPrice()
        );
    }
}
