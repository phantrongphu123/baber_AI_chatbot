package com.barber.ai.service;

import com.barber.ai.constant.AIChatbotConstant;
import com.barber.ai.dto.AvailableSlotDTO;
import com.barber.ai.entity.Booking;
import com.barber.ai.repository.BarberRepository;
import com.barber.ai.repository.BookingRepository;
import com.barber.ai.repository.ServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private BarberRepository barberRepository;
    @Mock
    private ServiceRepository serviceRepository;

    @InjectMocks
    private BookingService bookingService;

    // Giả lập một ngày ở tương lai để thuật toán không bị ép lấy thời gian hiện tại
    private final LocalDate testDate = LocalDate.of(2026, 12, 25); 

    @BeforeEach
    void setUp() {}

    @Test
    void testCheckAvailability_NoBookings_ShouldReturnAllSlots() {
        // Arrange
        when(bookingRepository.findByBarberIdAndBookingDateAndBookingStatusNotOrderByStartTimeAsc(
                eq(1L), eq(testDate), eq(AIChatbotConstant.BOOKING_STATUS_CANCELLED)))
                .thenReturn(new ArrayList<>());

        // Act - Khách muốn cắt tóc 60 phút
        AvailableSlotDTO slots = bookingService.checkAvailability(1L, testDate, 60);

        // Assert
        assertNotNull(slots);
        assertFalse(slots.availableSlots().isEmpty());
        
        List<String> available = slots.availableSlots();
        assertTrue(available.contains("08:00"));
        // Slot cuối cùng có thể bắt đầu là 19:00 (vì 19:00 + 60p = 20:00 Đóng cửa)
        assertTrue(available.contains("19:00"));
        assertFalse(available.contains("19:30")); // Sẽ bị quá giờ đóng cửa
    }

    @Test
    void testCheckAvailability_WithOverlappingBookings_ShouldSkipOccupiedSlots() {
        // Arrange
        Booking b1 = new Booking();
        b1.setStartTime(LocalTime.of(9, 0));
        b1.setEndTime(LocalTime.of(10, 0));

        Booking b2 = new Booking();
        b2.setStartTime(LocalTime.of(14, 0));
        b2.setEndTime(LocalTime.of(15, 30));

        List<Booking> existingBookings = List.of(b1, b2);

        when(bookingRepository.findByBarberIdAndBookingDateAndBookingStatusNotOrderByStartTimeAsc(
                eq(1L), eq(testDate), eq(AIChatbotConstant.BOOKING_STATUS_CANCELLED)))
                .thenReturn(existingBookings);

        // Act - Khách đặt dịch vụ 60 phút
        AvailableSlotDTO slots = bookingService.checkAvailability(1L, testDate, 60);

        // Assert
        List<String> available = slots.availableSlots();
        
        // 08:00 hợp lệ vì kết thúc lúc 09:00, vừa sát lúc b1 bắt đầu
        assertTrue(available.contains("08:00"));
        
        // 08:30 KHÔNG hợp lệ vì 08:30 + 60p = 09:30 (Đâm vào giữa b1)
        assertFalse(available.contains("08:30"));
        assertFalse(available.contains("09:00"));
        assertFalse(available.contains("09:30"));
        
        // Từ 10:00 (khi b1 kết thúc) lại hợp lệ
        assertTrue(available.contains("10:00"));

        // Kiểm tra block lịch b2 (14:00 - 15:30)
        assertFalse(available.contains("14:00"));
        assertFalse(available.contains("14:30"));
        assertFalse(available.contains("15:00"));
        
        // 15:30 hợp lệ
        assertTrue(available.contains("15:30"));
    }
}
