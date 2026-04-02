package presentation;

import model.Booking;
import model.BookingDetail;
import model.Equipment;
import model.Room;
import model.Service;
import model.User;
import service.*;
import util.InputUtils;

import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class EmployeeMenu {
    private final BookingService bookingService;
    private final RoomService roomService;
    private final EquipmentService equipmentService;
    private final ServiceService serviceService;
    private final UserService userService;
    private final User currentUser;

    public EmployeeMenu(User user) {
        this.bookingService = new BookingService();
        this.roomService = new RoomService();
        this.equipmentService = new EquipmentService();
        this.serviceService = new ServiceService();
        this.userService = new UserService();
        this.currentUser = user;
    }

    public void show() {
        while (true) {
            System.out.println("\n+------------------------------------------+");
            System.out.println("|              MENU NHÂN VIÊN              |");
            System.out.println("+------------------------------------------+");
            System.out.println("| 1. Xem danh sách phòng                   |");
            System.out.println("| 2. Đặt phòng họp                         |");
            System.out.println("| 3. Xem lịch sử đặt phòng                 |");
            System.out.println("| 4. Hủy đặt phòng                         |");
            System.out.println("| 5. Xem và cập nhật hồ sơ                 |");
            System.out.println("| 6. Đăng xuất                             |");
            System.out.println("+------------------------------------------+");
            
            int choice = InputUtils.readInt("Chọn: ", 1, 6);
            switch (choice) {
                case 1: showAllRooms(); break;
                case 2: bookRoom(); break;
                case 3: showMyBookings(); break;
                case 4: cancelBooking(); break;
                case 5: updateProfile(); break;
                case 6: return;
            }
        }
    }

    private void updateProfile() {
        System.out.println("\n--- HỒ SƠ CÁ NHÂN ---");
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Họ tên: " + currentUser.getFullName());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("Số điện thoại: " + currentUser.getPhone());
        System.out.println("Vai trò: " + currentUser.getRole());

        String confirm = InputUtils.readString("\nBạn có muốn cập nhật thông tin không? (y/n): ", true);
        if (!confirm.equalsIgnoreCase("y")) return;

        String fullName = InputUtils.readString("Nhập họ tên mới (Để trống để giữ nguyên): ", false);
        if (!fullName.isEmpty()) currentUser.setFullName(fullName);

        String email = InputUtils.readString("Nhập email mới (Để trống để giữ nguyên): ", false);
        if (!email.isEmpty()) currentUser.setEmail(email);

        String phone = InputUtils.readString("Nhập số điện thoại mới (Để trống để giữ nguyên): ", false);
        if (!phone.isEmpty()) currentUser.setPhone(phone);

        if (userService.updateProfile(currentUser)) {
            System.out.println("Cập nhật hồ sơ thành công.");
        } else {
            System.out.println("Cập nhật thất bại.");
        }
    }

    private void showAllRooms() {
        List<Room> rooms = roomService.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("Chưa có phòng nào.");
            return;
        }
        System.out.println("\n+------+---------------------------+----------+----------------------+-------------+");
        System.out.println("| ID   | Tên phòng                 | Sức chứa | Vị trí               | Trạng thái  |");
        System.out.println("+------+---------------------------+----------+----------------------+-------------+");
        for (Room room : rooms) {
            System.out.printf("| %-4d | %-25s | %-8d | %-20s | %-11s |\n",
                    room.getRoomId(), room.getRoomName(), room.getCapacity(), room.getLocation(), room.getStatus());
        }
        System.out.println("+------+---------------------------+----------+----------------------+-------------+");
    }

    private void bookRoom() {
        System.out.println("\n--- ĐẶT PHÒNG HỌP ---");
        Date date = InputUtils.readDate("Nhập ngày họp");
        Time startTime = InputUtils.readTime("Giờ bắt đầu");
        Time endTime = InputUtils.readTime("Giờ kết thúc");

        if (!endTime.after(startTime)) {
            System.out.println("Lỗi: Giờ kết thúc phải sau giờ bắt đầu.");
            return;
        }

        List<Room> availableRooms = bookingService.getAvailableRooms(date, startTime, endTime);
        if (availableRooms.isEmpty()) {
            System.out.println("Không có phòng nào trống trong khoảng thời gian này.");
            return;
        }

        System.out.println("\nDanh sách phòng trống:");
        System.out.println("+------+---------------------------+----------+----------------------+");
        System.out.println("| ID   | Tên phòng                 | Sức chứa | Vị trí               |");
        System.out.println("+------+---------------------------+----------+----------------------+");
        for (Room room : availableRooms) {
            System.out.printf("| %-4d | %-25s | %-8d | %-20s |\n",
                    room.getRoomId(), room.getRoomName(), room.getCapacity(), room.getLocation());
        }
        System.out.println("+------+---------------------------+----------+----------------------+");

        int roomId = InputUtils.readInt("Chọn ID phòng muốn đặt: ", 1, Integer.MAX_VALUE);
        Room selectedRoom = roomService.getRoomById(roomId);
        if (selectedRoom == null) {
            System.out.println("Lỗi: Phòng không tồn tại.");
            return;
        }

        int participants = InputUtils.readInt("Nhập số người tham gia: ", 1, 1000);
        if (participants > selectedRoom.getCapacity()) {
            System.out.printf("Lỗi: Số người tham gia (%d) vượt quá sức chứa của phòng (%d).\n", 
                    participants, selectedRoom.getCapacity());
            return;
        }

        String purpose = InputUtils.readString("Nhập mục đích họp: ", true);

        Booking booking = new Booking();
        booking.setUserId(currentUser.getUserId());
        booking.setRoomId(roomId);
        booking.setBookingDate(date);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setPurpose(purpose);
        booking.setStatus("PENDING");

        List<BookingDetail> details = new ArrayList<>();

        String useEquip = InputUtils.readString("Bạn có muốn mượn thiết bị không? (y/n): ", true);
        if (useEquip.equalsIgnoreCase("y")) {
            addEquipmentDetails(details);
        }

        String useService = InputUtils.readString("Bạn có muốn đặt thêm dịch vụ không? (y/n): ", true);
        if (useService.equalsIgnoreCase("y")) {
            addServiceDetails(details);
        }

        if (bookingService.createBooking(booking, details)) {
            System.out.println("Gửi yêu cầu đặt phòng thành công. Trạng thái: PENDING.");
        } else {
            System.out.println("Đặt phòng thất bại. Vui lòng kiểm tra lại thời gian hoặc ID phòng.");
        }
    }

    private void addEquipmentDetails(List<BookingDetail> details) {
        List<Equipment> equipmentList = equipmentService.getAllEquipments();
        System.out.println("\n--- DANH SÁCH THIẾT BỊ ---");
        for (Equipment e : equipmentList) {
            System.out.printf("ID: %d | %-20s | Sẵn có: %d\n", e.getEquipmentId(), e.getEquipmentName(), e.getAvailableQuantity());
        }

        while (true) {
            int id = InputUtils.readInt("Nhập ID thiết bị (hoặc 0 để dừng): ", 0, Integer.MAX_VALUE);
            if (id == 0) break;
            
            Equipment equip = equipmentService.getEquipmentById(id);
            if (equip == null) {
                System.out.println("Lỗi: Thiết bị không tồn tại.");
                continue;
            }

            int qty = InputUtils.readInt("Nhập số lượng: ", 1, equip.getAvailableQuantity());

            BookingDetail detail = new BookingDetail();
            detail.setEquipmentId(id);
            detail.setQuantity(qty);
            details.add(detail);
        }
    }

    private void addServiceDetails(List<BookingDetail> details) {
        List<Service> serviceList = serviceService.getAllServices();
        System.out.println("\n--- DANH SÁCH DỊCH VỤ ---");
        for (Service s : serviceList) {
            System.out.printf("ID: %d | %-20s | Giá: %.2f\n", s.getServiceId(), s.getServiceName(), s.getPrice());
        }

        while (true) {
            int id = InputUtils.readInt("Nhập ID dịch vụ (hoặc 0 để dừng): ", 0, Integer.MAX_VALUE);
            if (id == 0) break;

            Service service = serviceService.getServiceById(id);
            if (service == null) {
                System.out.println("Lỗi: Dịch vụ không tồn tại.");
                continue;
            }

            int qty = InputUtils.readInt("Nhập số lượng: ", 1, 100);

            BookingDetail detail = new BookingDetail();
            detail.setServiceId(id);
            detail.setQuantity(qty);
            details.add(detail);
        }
    }

    private void showMyBookings() {
        List<Booking> myBookings = bookingService.getBookingsByUserId(currentUser.getUserId());
        System.out.println("\n--- LỊCH SỬ ĐẶT PHÒNG ---");
        if (myBookings.isEmpty()) {
            System.out.println("Bạn chưa có yêu cầu đặt phòng nào.");
            return;
        }
        System.out.println("+------+------------+-------------+---------+------------+------------+");
        System.out.println("| ID   | Ngày       | Giờ         | Phòng   | Trạng thái | Chuẩn bị   |");
        System.out.println("+------+------------+-------------+---------+------------+------------+");
        for (Booking b : myBookings) {
            String prepStatus = (b.getPrepStatus() != null) ? b.getPrepStatus() : "N/A";
            System.out.printf("| %-4d | %-10s | %s-%s | %-7d | %-10s | %-10s |\n",
                    b.getBookingId(), b.getBookingDate(), b.getStartTime(), b.getEndTime(), 
                    b.getRoomId(), b.getStatus(), prepStatus);
        }
        System.out.println("+------+------------+-------------+---------+------------+------------+");
    }

    private void cancelBooking() {
        int bookingId = InputUtils.readInt("\nNhập ID booking muốn hủy: ", 1, Integer.MAX_VALUE);
        
        Booking booking = bookingService.getBookingById(bookingId);
        if (booking == null) {
            System.out.println("Lỗi: Không tìm thấy đặt phòng với ID này.");
            return;
        }

        if (!"PENDING".equals(booking.getStatus())) {
            System.out.println("Lỗi: Không thể hủy. Chỉ cho phép hủy các yêu cầu đang ở trạng thái PENDING.");
            System.out.println("Trạng thái hiện tại: " + booking.getStatus());
            return;
        }

        if (bookingService.cancelBooking(bookingId)) {
            System.out.println("Hủy đặt phòng thành công.");
        } else {
            System.out.println("Hủy thất bại. Vui lòng thử lại sau.");
        }
    }
}
