package com.barber.ai.mcp.tools;

import com.barber.ai.service.BarberService;
import com.barber.ai.service.BookingService;
import com.barber.ai.service.HaircutService;
import com.barber.ai.service.HairstyleService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class BarberTools {

    private final BarberService barberService;
    private final BookingService bookingService;
    private final HaircutService haircutService;
    private final HairstyleService hairstyleService;

    @Tool("Lấy danh sách thợ cắt tóc đang làm việc tại Barber Shop.")
    public Object getBarbers() {
        return barberService.getAllActiveBarbers();
    }

    @Tool("Lấy danh sách các dịch vụ cắt tóc hiện có kèm giá tiền và thời lượng.")
    public Object getServices() {
        return haircutService.getAllActiveServices();
    }

    @Tool("Kiểm tra lịch trống của một thợ cắt tóc cụ thể trong một ngày. Đầu vào cần có ID thợ, ngày cần đặt (YYYY-MM-DD), và tổng thời gian phục vụ (phút).")
    public Object checkAvailability(
            @P("ID của thợ cắt tóc") Long barberId,
            @P("Ngày muốn đặt lịch (định dạng YYYY-MM-DD)") String date,
            @P("Tổng thời gian của các dịch vụ (phút)") int duration
    ) {
        try {
            return bookingService.checkAvailability(barberId, LocalDate.parse(date), duration);
        } catch (Exception e) {
            return Map.of("error", "Tham số không hợp lệ hoặc lỗi xử lý: " + e.getMessage());
        }
    }

    @Tool("Tạo một lịch hẹn mới cho khách hàng.")
    public Object createBooking(
            @P("Tên khách hàng") String customerName,
            @P("Số điện thoại khách hàng") String phone,
            @P("ID của thợ cắt tóc") Long barberId,
            @P("Danh sách ID các dịch vụ cắt tóc") List<Long> serviceIds,
            @P("Ngày đặt lịch (định dạng YYYY-MM-DD)") String date,
            @P("Giờ đặt lịch (định dạng HH:mm)") String startTime
    ) {
        try {
            return bookingService.createBooking(
                    customerName, phone, barberId, serviceIds,
                    LocalDate.parse(date), LocalTime.parse(startTime)
            );
        } catch (Exception e) {
            return Map.of("error", "Lỗi khi tạo booking: " + e.getMessage());
        }
    }

    @Tool("Hủy lịch hẹn của khách. Yêu cầu mã đặt lịch (bookingCode) và số điện thoại người đặt (để bảo mật).")
    public Object cancelBooking(
            @P("Số điện thoại người đặt") String phone,
            @P("Mã đặt lịch") String bookingCode
    ) {
        try {
            return bookingService.cancelBooking(phone, bookingCode);
        } catch (Exception e) {
            return Map.of("error", "Lỗi khi hủy lịch: " + e.getMessage());
        }
    }

    @Tool("Gợi ý kiểu tóc phù hợp dựa trên đặc trưng nhận diện được từ ảnh (khuôn mặt, loại tóc, độ dài). Hãy gọi tool này NGAY LẬP TỨC sau khi bạn phân tích xong ảnh của khách.")
    public Object recommendHairstyles(
            @P("Hình dáng khuôn mặt (vd: ROUND, SQUARE, OVAL, LONG)") String faceShape,
            @P("Loại tóc (vd: STRAIGHT, WAVY, CURLY, THIN, THICK)") String hairType,
            @P("Độ dài tóc hiện tại (vd: SHORT, MEDIUM, LONG)") String hairLength
    ) {
        try {
            return hairstyleService.recommend(faceShape, hairType, hairLength);
        } catch (Exception e) {
            return Map.of("error", "Lỗi khi tìm kiểu tóc: " + e.getMessage());
        }
    }
}
