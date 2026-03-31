package presentation;

import model.Booking;
import model.BookingDetail;
import model.User;
import service.BookingService;
import service.UserService;

import java.util.List;
import java.util.Scanner;

public class SupportMenu {
    private final BookingService bookingService;
    private final UserService userService;
    private final User currentUser;
    private final Scanner scanner;

    public SupportMenu(User user) {
        this.bookingService = new BookingService();
        this.userService = new UserService();
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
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
            System.out.print("Chọn: ");

            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1:
                    showAssignedTasks();
                    break;
                case 2:
                    updatePreparation();
                    break;
                case 3:
                    updateProfile();
                    break;
                case 4:
                    System.out.println("Đăng xuất Support Staff.");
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

    private void showAssignedTasks() {
        List<Booking> tasks = bookingService.getBookingsBySupportId(currentUser.getUserId());
        if (tasks.isEmpty()) {
            System.out.println("Bạn chưa có công việc nào được phân công.");
            return;
        }

        System.out.println("\n--- CÔNG VIỆC ĐƯỢC PHÂN CÔNG ---");
        for (Booking b : tasks) {
            System.out.printf("ID: %d | Ngày: %s | Giờ: %s-%s | Phòng ID: %d | Prep Status: %s\n",
                    b.getBookingId(), b.getBookingDate(), b.getStartTime(), b.getEndTime(),
                    b.getRoomId(), b.getPrepStatus());

            List<BookingDetail> details = bookingService.getBookingDetailsByBookingId(b.getBookingId());
            if (!details.isEmpty()) {
                System.out.print("   Chi tiết: ");
                for (BookingDetail d : details) {
                    if (d.getEquipmentId() != null) {
                        System.out.print("[Thiết bị ID: " + d.getEquipmentId() + ", SL: " + d.getQuantity() + "] ");
                    }
                    if (d.getServiceId() != null) {
                        System.out.print("[Dịch vụ ID: " + d.getServiceId() + ", SL: " + d.getQuantity() + "] ");
                    }
                }
                System.out.println();
            }
        }
    }

    private void updatePreparation() {
        System.out.print("\nNhập ID booking để cập nhật trạng thái chuẩn bị: ");
        int bookingId = Integer.parseInt(scanner.nextLine());

        System.out.println("Chọn trạng thái chuẩn bị:");
        System.out.println("1. PREPARING");
        System.out.println("2. READY");
        System.out.println("3. THIẾU THIẾT BỊ");
        System.out.print("Chọn: ");
        int choice = Integer.parseInt(scanner.nextLine());

        String status = "";
        switch (choice) {
            case 1:
                status = "PREPARING";
                break;
            case 2:
                status = "READY";
                break;
            case 3:
                status = "THIẾU THIẾT BỊ";
                break;
            default:
                System.out.println("Lựa chọn không hợp lệ.");
                return;
        }

        boolean success = bookingService.updatePrepStatus(bookingId, status);
        if (success) {
            System.out.println("Cập nhật thành công.");
        } else {
            System.out.println("Cập nhật thất bại. Vui lòng kiểm tra lại ID booking.");
        }
    }
}
