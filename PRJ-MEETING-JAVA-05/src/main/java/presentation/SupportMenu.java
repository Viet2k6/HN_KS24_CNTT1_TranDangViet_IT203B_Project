package presentation;

import model.Booking;
import model.BookingDetail;
import model.User;
import service.BookingService;
import service.UserService;
import util.InputUtils;

import java.util.List;

public class SupportMenu {
    private final BookingService bookingService;
    private final UserService userService;
    private final User currentUser;

    public SupportMenu(User user) {
        this.bookingService = new BookingService();
        this.userService = new UserService();
        this.currentUser = user;
    }

    public void show() {
        while (true) {
            System.out.println("\n+------------------------------------------+");
            System.out.println("|              MENU SUPPORT STAFF          |");
            System.out.println("+------------------------------------------+");
            System.out.println("| 1. Xem công việc được phân công          |");
            System.out.println("| 2. Cập nhật trạng thái chuẩn bị          |");
            System.out.println("| 3. Xem và cập nhật hồ sơ                 |");
            System.out.println("| 4. Đăng xuất                             |");
            System.out.println("+------------------------------------------+");
            
            int choice = InputUtils.readInt("Chọn: ", 1, 4);
            switch (choice) {
                case 1: showAssignedTasks(); break;
                case 2: updatePreparation(); break;
                case 3: updateProfile(); break;
                case 4: return;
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

    private void showAssignedTasks() {
        List<Booking> tasks = bookingService.getBookingsBySupportId(currentUser.getUserId());
        if (tasks.isEmpty()) {
            System.out.println("Bạn chưa có công việc nào được phân công.");
            return;
        }

        System.out.println("\n--- CÔNG VIỆC ĐƯỢC PHÂN CÔNG ---");
        System.out.println("+------+------------+-------------+---------+-----------------+");
        System.out.println("| ID   | Ngày       | Giờ         | Phòng   | Trạng thái chuẩn bị |");
        System.out.println("+------+------------+-------------+---------+-----------------+");
        for (Booking b : tasks) {
            System.out.printf("| %-4d | %-10s | %s-%s | %-7d | %-15s |\n",
                    b.getBookingId(), b.getBookingDate(), b.getStartTime(), b.getEndTime(),
                    b.getRoomId(), b.getPrepStatus());

            List<BookingDetail> details = bookingService.getBookingDetailsByBookingId(b.getBookingId());
            if (!details.isEmpty()) {
                System.out.print("   Chi tiết: ");
                for (BookingDetail d : details) {
                    if (d.getEquipmentId() != null) {
                        System.out.print("[TB " + d.getEquipmentId() + ", SL: " + d.getQuantity() + "] ");
                    }
                    if (d.getServiceId() != null) {
                        System.out.print("[DV " + d.getServiceId() + ", SL: " + d.getQuantity() + "] ");
                    }
                }
                System.out.println();
            }
        }
        System.out.println("+------+------------+-------------+---------+-----------------+");
    }

    private void updatePreparation() {
        int bookingId = InputUtils.readInt("\nNhập ID booking để cập nhật: ", 1, Integer.MAX_VALUE);

        System.out.println("Chọn trạng thái chuẩn bị:");
        System.out.println("1. PREPARING");
        System.out.println("2. READY");
        System.out.println("3. THIẾU THIẾT BỊ/DỊCH VỤ");
        int choice = InputUtils.readInt("Chọn: ", 1, 3);

        String status = "";
        switch (choice) {
            case 1: status = "PREPARING"; break;
            case 2: status = "READY"; break;
            case 3: status = "THIẾU THIẾT BỊ/DỊCH VỤ"; break;
        }

        if (bookingService.updatePrepStatus(bookingId, status)) {
            System.out.println("Cập nhật thành công.");
        } else {
            System.out.println("Cập nhật thất bại. Vui lòng kiểm tra lại ID booking.");
        }
    }
}
