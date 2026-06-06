package com.barber.ai.service;

import com.barber.ai.constant.AIChatbotConstant;
import com.barber.ai.dto.AvailableSlotDTO;
import com.barber.ai.dto.BookingDTO;
import com.barber.ai.dto.BookingResponseDTO;
import com.barber.ai.entity.Barber;
import com.barber.ai.entity.Booking;
import com.barber.ai.repository.BarberRepository;
import com.barber.ai.repository.BookingRepository;
import com.barber.ai.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final BarberRepository barberRepository;
    private final ServiceRepository serviceRepository;

    private static final LocalTime SHOP_OPEN_TIME = LocalTime.of(8, 0);
    private static final LocalTime SHOP_CLOSE_TIME = LocalTime.of(20, 0);
    private static final int SLOT_INTERVAL_MINUTES = 30;

    @Transactional(readOnly = true)
    public AvailableSlotDTO checkAvailability(Long barberId, LocalDate date, int totalDuration) {
        List<Booking> dailyBookings = bookingRepository
                .findByBarberIdAndBookingDateAndBookingStatusNotOrderByStartTimeAsc(
                        barberId, date, AIChatbotConstant.BOOKING_STATUS_CANCELLED);

        List<String> availableSlots = new ArrayList<>();
        LocalTime currentTime = SHOP_OPEN_TIME;

        // Bỏ qua thời gian trong quá khứ nếu khách đặt trong ngày hôm nay
        if (date.isEqual(LocalDate.now()) && currentTime.isBefore(LocalTime.now())) {
            int currentMinute = LocalTime.now().getMinute();
            int currentHour = LocalTime.now().getHour();
            if (currentMinute > 30) {
                currentTime = LocalTime.of(currentHour + 1, 0);
            } else {
                currentTime = LocalTime.of(currentHour, 30);
            }
            if (currentTime.isBefore(SHOP_OPEN_TIME)) currentTime = SHOP_OPEN_TIME;
        }

        while (true) {
            LocalTime proposedEndTime = currentTime.plusMinutes(totalDuration);

            // Vượt quá giờ đóng cửa -> Dừng
            if (proposedEndTime.isAfter(SHOP_CLOSE_TIME)) {
                break;
            }

            boolean isOverlapping = false;
            for (Booking booking : dailyBookings) {
                // Điều kiện chồng lấn: startTime < proposedEndTime AND endTime > currentTime
                if (booking.getStartTime().isBefore(proposedEndTime) && booking.getEndTime().isAfter(currentTime)) {
                    isOverlapping = true;
                    // Dịch chuyển thời gian tới lúc kết thúc lịch hẹn gây trùng
                    currentTime = booking.getEndTime();
                    break;
                }
            }

            if (!isOverlapping) {
                availableSlots.add(currentTime.toString());
                currentTime = currentTime.plusMinutes(SLOT_INTERVAL_MINUTES);
            }
        }

        return new AvailableSlotDTO(availableSlots);
    }

    @Transactional
    public BookingResponseDTO createBooking(String customerName, String phone, Long barberId, List<Long> serviceIds, LocalDate date, LocalTime startTime) {
        Barber barber = barberRepository.findById(barberId)
                .orElseThrow(() -> new IllegalArgumentException("Thợ cắt tóc không tồn tại."));

        List<com.barber.ai.entity.Service> services = serviceRepository.findAllById(serviceIds);
        if (services.isEmpty()) {
            throw new IllegalArgumentException("Không tìm thấy dịch vụ đã chọn.");
        }

        int totalDuration = services.stream().mapToInt(com.barber.ai.entity.Service::getDuration).sum();
        double totalPrice = services.stream().mapToDouble(com.barber.ai.entity.Service::getPrice).sum();
        LocalTime endTime = startTime.plusMinutes(totalDuration);

        // SQL Overlap Check
        boolean overlap = bookingRepository.isTimeSlotOverlapping(
                barberId, date, AIChatbotConstant.BOOKING_STATUS_CANCELLED, startTime, endTime);

        if (overlap) {
            throw new IllegalStateException("Rất tiếc, khung giờ này vừa có người đặt. Vui lòng chọn giờ khác.");
        }

        Booking booking = new Booking();
        String code = "BB-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        booking.setBookingCode(code);
        booking.setCustomerName(customerName);
        booking.setCustomerPhone(phone);
        booking.setBarber(barber);
        booking.setBookingDate(date);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setTotalPrice(totalPrice);
        booking.setServices(services);
        booking.setBookingStatus(AIChatbotConstant.BOOKING_STATUS_CONFIRMED);

        bookingRepository.save(booking);

        return new BookingResponseDTO(code, AIChatbotConstant.BOOKING_STATUS_CONFIRMED);
    }

    @Transactional
    public BookingResponseDTO cancelBooking(String phone, String bookingCode) {
        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new IllegalArgumentException("Mã đặt lịch không tồn tại."));

        if (!booking.getCustomerPhone().equals(phone)) {
            throw new IllegalArgumentException("Số điện thoại xác thực không khớp với thông tin đặt lịch.");
        }

        if (AIChatbotConstant.BOOKING_STATUS_CANCELLED.equals(booking.getBookingStatus())) {
            throw new IllegalStateException("Lịch này đã được hủy trước đó.");
        }

        booking.setBookingStatus(AIChatbotConstant.BOOKING_STATUS_CANCELLED);
        bookingRepository.save(booking);

        return new BookingResponseDTO(bookingCode, AIChatbotConstant.BOOKING_STATUS_CANCELLED);
    }
    
    @Transactional(readOnly = true)
    public BookingDTO getBookingDetails(String bookingCode, String phone) {
        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() -> new IllegalArgumentException("Mã đặt lịch không tồn tại."));
        if (!booking.getCustomerPhone().equals(phone)) {
             throw new IllegalArgumentException("Số điện thoại xác thực không khớp.");
        }
        return BookingDTO.fromEntity(booking);
    }
}
