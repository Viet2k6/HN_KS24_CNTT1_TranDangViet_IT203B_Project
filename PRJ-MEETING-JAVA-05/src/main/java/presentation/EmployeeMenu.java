package presentation;

import model.Booking;
import model.BookingDetail;
import model.Equipment;
import model.Room;
import model.Service;
import model.User;
import service.*;

import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EmployeeMenu {
    private final BookingService bookingService;
    private final RoomService roomService;
    private final EquipmentService equipmentService;
    private final ServiceService serviceService;
    private final UserService userService;
    private final User currentUser;
    private final Scanner scanner;

    public EmployeeMenu(User user) {
        this.bookingService = new BookingService();
        this.roomService = new RoomService();
        this.equipmentService = new EquipmentService();
        this.serviceService = new ServiceService();
        this.userService = new UserService();
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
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
            System.out.print("Chọn: ");

            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1:
                    showAllRooms();
                    break;
                case 2:
                    bookRoom();
                    break;
                case 3:
                    showMyBookings();
                    break;
                case 4:
                    cancelBooking();
                    break;
                case 5:
                    updateProfile();
                    break;
                case 6:
                    System.out.println("Đăng xuất nhân viên.");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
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

        System.out.print("\nBạn có muốn cập nhật thông tin không? (y/n): ");
        if (!scanner.nextLine().equalsIgnoreCase("y")) return;

        System.out.print("Nhập họ tên mới (Để trống để giữ nguyên): ");
        String fullName = scanner.nextLine();
        if (!fullName.isEmpty()) currentUser.setFullName(fullName);

        System.out.print("Nhập email mới (Để trống để giữ nguyên): ");
        String email = scanner.nextLine();
        if (!email.isEmpty()) currentUser.setEmail(email);

        System.out.print("Nhập số điện thoại mới (Để trống để giữ nguyên): ");
        String phone = scanner.nextLine();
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
        System.out.println("\n--- DANH SÁCH PHÒNG ---");
        for (Room room : rooms) {
            System.out.printf("ID: %d | %-20s | Sức chứa: %d | Vị trí: %-20s | %s\n",
                    room.getRoomId(), room.getRoomName(), room.getCapacity(), room.getLocation(), room.getStatus());
        }
    }

    private void bookRoom() {
        System.out.println("\n--- ĐẶT PHÒNG HỌP ---");
        System.out.print("Nhập ngày họp (yyyy-mm-dd): ");
        Date date = Date.valueOf(scanner.nextLine());
        System.out.print("Giờ bắt đầu (hh:mm:ss): ");
        Time startTime = Time.valueOf(scanner.nextLine());
        System.out.print("Giờ kết thúc (hh:mm:ss): ");
        Time endTime = Time.valueOf(scanner.nextLine());

        if (!endTime.after(startTime)) {
            System.out.println("Giờ kết thúc phải sau giờ bắt đầu.");
            return;
        }

        List<Room> availableRooms = bookingService.getAvailableRooms(date, startTime, endTime);
        if (availableRooms.isEmpty()) {
            System.out.println("Không có phòng nào trống trong khoảng thời gian này.");
            return;
        }

        System.out.println("\nDanh sách phòng trống:");
        for (Room room : availableRooms) {
            System.out.printf("ID: %d | %-20s | Sức chứa: %d | Vị trí: %s\n",
                    room.getRoomId(), room.getRoomName(), room.getCapacity(), room.getLocation());
        }

        System.out.print("Chọn ID phòng muốn đặt: ");
        int roomId = Integer.parseInt(scanner.nextLine());

        System.out.print("Nhập mục đích họp: ");
        String purpose = scanner.nextLine();

        Booking booking = new Booking();
        booking.setUserId(currentUser.getUserId());
        booking.setRoomId(roomId);
        booking.setBookingDate(date);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setPurpose(purpose);
        booking.setStatus("PENDING");

        List<BookingDetail> details = new ArrayList<>();

        System.out.print("Bạn có muốn mượn thiết bị không? (y/n): ");
        if (scanner.nextLine().equalsIgnoreCase("y")) {
            addEquipmentDetails(details);
        }

        System.out.print("Bạn có muốn đặt thêm dịch vụ không? (y/n): ");
        if (scanner.nextLine().equalsIgnoreCase("y")) {
            addServiceDetails(details);
        }

        boolean success = bookingService.createBooking(booking, details);
        if (success) {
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
            System.out.print("Nhập ID thiết bị (hoặc 0 để dừng): ");
            int id = Integer.parseInt(scanner.nextLine());
            if (id == 0) break;
            System.out.print("Nhập số lượng: ");
            int qty = Integer.parseInt(scanner.nextLine());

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
            System.out.print("Nhập ID dịch vụ (hoặc 0 để dừng): ");
            int id = Integer.parseInt(scanner.nextLine());
            if (id == 0) break;
            System.out.print("Nhập số lượng: ");
            int qty = Integer.parseInt(scanner.nextLine());

            BookingDetail detail = new BookingDetail();
            detail.setServiceId(id);
            detail.setQuantity(qty);
            details.add(detail);
        }
    }

    private void showMyBookings() {
        List<Booking> myBookings = bookingService.getBookingsByUserId(currentUser.getUserId());
        System.out.println("\n--- LỊCH SỬ ĐẶT PHÒNG CỦA BẠN ---");
        if (myBookings.isEmpty()) {
            System.out.println("Bạn chưa có yêu cầu đặt phòng nào.");
        } else {
            for (Booking b : myBookings) {
                String prepStatus = (b.getPrepStatus() != null) ? b.getPrepStatus() : "N/A";
                System.out.printf("ID: %d | Ngày: %s | Giờ: %s-%s | Phòng: %d | Status: %s | Chuẩn bị: %s\n",
                        b.getBookingId(), b.getBookingDate(), b.getStartTime(), b.getEndTime(), 
                        b.getRoomId(), b.getStatus(), prepStatus);
            }
        }
    }

    private void cancelBooking() {
        System.out.print("\nNhập ID booking muốn hủy: ");
        int bookingId = Integer.parseInt(scanner.nextLine());
        boolean result = bookingService.cancelBooking(bookingId);
        if (result) {
            System.out.println("Hủy đặt phòng thành công.");
        } else {
            System.out.println("Hủy thất bại. Vui lòng kiểm tra lại ID hoặc trạng thái booking.");
        }
    }
}
