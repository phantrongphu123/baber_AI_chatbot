package com.barber.ai.repository;

import com.barber.ai.entity.Booking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @EntityGraph(attributePaths = {"barber", "services"})
    Optional<Booking> findByBookingCode(String bookingCode);

    List<Booking> findByBarberIdAndBookingDateAndBookingStatusNotOrderByStartTimeAsc(
            Long barberId, LocalDate bookingDate, String bookingStatus);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.barber.id = :barberId " +
           "AND b.bookingDate = :date AND b.bookingStatus <> :cancelledStatus " +
           "AND b.startTime < :newEndTime AND b.endTime > :newStartTime")
    boolean isTimeSlotOverlapping(
            @Param("barberId") Long barberId,
            @Param("date") LocalDate date,
            @Param("cancelledStatus") String cancelledStatus,
            @Param("newStartTime") LocalTime newStartTime,
            @Param("newEndTime") LocalTime newEndTime);
}
