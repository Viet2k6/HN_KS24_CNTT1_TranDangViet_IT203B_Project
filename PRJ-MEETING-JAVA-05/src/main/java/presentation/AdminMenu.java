package presentation;

import model.Room;
import model.User;
import service.RoomService;
import service.UserService;
import model.Equipment;
import service.EquipmentService;
import model.Service;
import service.ServiceService;
import model.Booking;
import service.BookingService;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    private final RoomService roomService;
    private final UserService userService;
    private final EquipmentService equipmentService;
    private final ServiceService serviceService;
    private final User currentUser;
    private final Scanner scanner;


    public AdminMenu(User user) {
        this.roomService = new RoomService();
        this.userService = new UserService();
        this.equipmentService = new EquipmentService();
        this.serviceService = new ServiceService();
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
    }

    public void show() {
        while (true) {
            System.out.println("\n+------------------------------------------+");
            System.out.println("|                MENU ADMIN                |");
            System.out.println("+------------------------------------------+");
            System.out.println("| 1. Xem danh sách phòng                   |");
            System.out.println("| 2. Thêm phòng                            |");
            System.out.println("| 3. Sửa phòng                             |");
            System.out.println("| 4. Xóa phòng                             |");
            System.out.println("| 5. Tạo tài khoản Support                 |");
            System.out.println("| 6. Xem danh sách người dùng              |");
            System.out.println("| 7. Xem danh sách thiết bị                |");
            System.out.println("| 8. Thêm thiết bị                         |");
            System.out.println("| 9. Cập nhật số lượng khả dụng            |");
            System.out.println("| 10. Xóa thiết bị                         |");
            System.out.println("| 11. Quản lý yêu cầu đặt phòng            |");
            System.out.println("| 12. Quản lý dịch vụ                      |");
            System.out.println("| 13. Xem và cập nhật hồ sơ                |");
            System.out.println("| 14. Đăng xuất                            |");
            System.out.println("+------------------------------------------+");
            System.out.print("Chọn: ");

            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1:
                    showAllRooms();
                    break;
                case 2:
                    addRoom();
                    break;
                case 3:
                    updateRoom();
                    break;
                case 4:
                    deleteRoom();
                    break;
                case 5:
                    createSupportAccount();
                    break;
                case 6:
                    showAllUsers();
                    break;
                case 7:
                    showAllEquipments();
                    break;
                case 8:
                    addEquipment();
                    break;
                case 9:
                    updateAvailableQuantity();
                    break;
                case 10:
                    deleteEquipment();
                    break;
                case 11:
                    manageBookings();
                    break;
                case 12:
                    manageServices();
                    break;
                case 13:
                    updateProfile();
                    break;
                case 14:
                    System.out.println("Đăng xuất admin.");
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

    private void manageBookings() {
        BookingService bookingService = new BookingService();
        List<Booking> bookings = bookingService.getAllBookings();

        System.out.println("\n--- DANH SÁCH YÊU CẦU ĐẶT PHÒNG ---");
        for (Booking b : bookings) {
            System.out.printf("ID: %d | Ngày: %s | Giờ: %s-%s | Phòng: %d | Mục đích: %s | Trạng thái: %s | NV hỗ trợ: %s | Chuẩn bị: %s\n",
                    b.getBookingId(), b.getBookingDate(), b.getStartTime(), b.getEndTime(),
                    b.getRoomId(), b.getPurpose(), b.getStatus(),
                    b.getAssignedTo() != null ? b.getAssignedTo() : "Chưa phân công",
                    b.getPrepStatus() != null ? b.getPrepStatus() : "N/A");
        }

        System.out.print("\nNhập ID booking để duyệt/từ chối (hoặc 0 để quay lại): ");
        int bookingId = Integer.parseInt(scanner.nextLine());
        if (bookingId == 0) return;

        System.out.println("1. Duyệt (Approve)");
        System.out.println("2. Từ chối (Reject)");
        System.out.print("Chọn: ");
        int action = Integer.parseInt(scanner.nextLine());

        if (action == 1) {
            approveBooking(bookingId);
        } else if (action == 2) {
            bookingService.updateBookingStatus(bookingId, "REJECTED");
            System.out.println("Đã từ chối yêu cầu.");
        }
    }

    private void approveBooking(int bookingId) {
        BookingService bookingService = new BookingService();
        List<User> supports = userService.getUsersByRole("SUPPORT");

        if (supports.isEmpty()) {
            System.out.println("Không có nhân viên hỗ trợ nào để phân công. Vui lòng tạo tài khoản Support trước.");
            return;
        }

        System.out.println("\n--- CHỌN NHÂN VIÊN HỖ TRỢ ---");
        for (User u : supports) {
            System.out.printf("ID: %d | %s\n", u.getUserId(), u.getFullName());
        }

        System.out.print("Nhập ID nhân viên hỗ trợ: ");
        int supportId = Integer.parseInt(scanner.nextLine());

        boolean success = bookingService.approveAndAssign(bookingId, supportId);
        if (success) {
            System.out.println("Đã duyệt và phân công nhân viên hỗ trợ.");
        } else {
            System.out.println("Thao tác thất bại. Vui lòng kiểm tra lại ID booking hoặc nhân viên hỗ trợ.");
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
                    room.getRoomId(),
                    room.getRoomName(),
                    room.getCapacity(),
                    room.getLocation(),
                    room.getStatus());
        }
        System.out.println("+------+---------------------------+----------+----------------------+-------------+");
    }

    private void addRoom() {
        System.out.println("\n--- THÊM PHÒNG ---");

        System.out.print("Nhập tên phòng: ");
        String roomName = scanner.nextLine();

        System.out.print("Nhập sức chứa: ");
        int capacity = Integer.parseInt(scanner.nextLine());

        System.out.print("Nhập vị trí: ");
        String location = scanner.nextLine();

        System.out.print("Nhập trạng thái (AVAILABLE/UNAVAILABLE): ");
        String status = scanner.nextLine();

        boolean result = roomService.addRoom(roomName, capacity, location, status);

        if (result) {
            System.out.println("Thêm phòng thành công.");
        } else {
            System.out.println("Thêm phòng thất bại. Có thể trùng tên phòng.");
        }
    }

    private void addEquipment() {
        System.out.println("\n--- THÊM THIẾT BỊ ---");

        System.out.print("Nhập tên thiết bị: ");
        String equipmentName = scanner.nextLine();

        System.out.print("Nhập tổng số lượng: ");
        int totalQuantity = Integer.parseInt(scanner.nextLine());

        System.out.print("Nhập số lượng khả dụng: ");
        int availableQuantity = Integer.parseInt(scanner.nextLine());

        System.out.print("Nhập trạng thái (AVAILABLE/BROKEN): ");
        String status = scanner.nextLine();

        boolean result = equipmentService.addEquipment(equipmentName, totalQuantity, availableQuantity, status);

        if (result) {
            System.out.println("Thêm thiết bị thành công.");
        } else {
            System.out.println("Thêm thiết bị thất bại. Vui lòng kiểm tra lại dữ liệu.");
        }
    }

    private void updateRoom() {
        System.out.println("\n--- SỬA PHÒNG ---");

        System.out.print("Nhập ID phòng: ");
        int roomId = Integer.parseInt(scanner.nextLine());

        Room oldRoom = roomService.getRoomById(roomId);
        if (oldRoom == null) {
            System.out.println("Không tìm thấy phòng.");
            return;
        }

        System.out.println("Thông tin cũ:");
        System.out.println("Tên: " + oldRoom.getRoomName());
        System.out.println("Sức chứa: " + oldRoom.getCapacity());
        System.out.println("Vị trí: " + oldRoom.getLocation());
        System.out.println("Trạng thái: " + oldRoom.getStatus());

        System.out.print("Nhập tên phòng mới: ");
        String roomName = scanner.nextLine();

        System.out.print("Nhập sức chứa mới: ");
        int capacity = Integer.parseInt(scanner.nextLine());

        System.out.print("Nhập vị trí mới: ");
        String location = scanner.nextLine();

        System.out.print("Nhập trạng thái mới (AVAILABLE/UNAVAILABLE): ");
        String status = scanner.nextLine();

        boolean result = roomService.updateRoom(roomId, roomName, capacity, location, status);

        if (result) {
            System.out.println("Cập nhật phòng thành công.");
        } else {
            System.out.println("Cập nhật phòng thất bại.");
        }
    }

    private void updateAvailableQuantity() {
        System.out.println("\n--- CẬP NHẬT SỐ LƯỢNG KHẢ DỤNG ---");

        System.out.print("Nhập ID thiết bị: ");
        int equipmentId = Integer.parseInt(scanner.nextLine());

        Equipment equipment = equipmentService.getEquipmentById(equipmentId);
        if (equipment == null) {
            System.out.println("Không tìm thấy thiết bị.");
            return;
        }

        System.out.println("Thông tin hiện tại:");
        System.out.println("Tên: " + equipment.getEquipmentName());
        System.out.println("Tổng số lượng: " + equipment.getTotalQuantity());
        System.out.println("Số lượng khả dụng hiện tại: " + equipment.getAvailableQuantity());

        System.out.print("Nhập số lượng khả dụng mới: ");
        int availableQuantity = Integer.parseInt(scanner.nextLine());

        boolean result = equipmentService.updateAvailableQuantity(equipmentId, availableQuantity);

        if (result) {
            System.out.println("Cập nhật số lượng khả dụng thành công.");
        } else {
            System.out.println("Cập nhật thất bại. Số lượng khả dụng phải >= 0 và <= tổng số lượng.");
        }
    }

    private void deleteEquipment() {
        System.out.println("\n--- XÓA THIẾT BỊ ---");
        System.out.print("Nhập ID thiết bị muốn xóa: ");
        int id = Integer.parseInt(scanner.nextLine());
        if (equipmentService.deleteEquipment(id)) {
            System.out.println("Xóa thành công.");
        } else {
            System.out.println("Xóa thất bại.");
        }
    }

    private void deleteRoom() {
        System.out.println("\n--- XÓA PHÒNG ---");

        System.out.print("Nhập ID phòng: ");
        int roomId = Integer.parseInt(scanner.nextLine());

        Room room = roomService.getRoomById(roomId);
        if (room == null) {
            System.out.println("Không tìm thấy phòng.");
            return;
        }

        System.out.print("Bạn có chắc chắn muốn xóa? (y/n): ");
        String confirm = scanner.nextLine();

        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("Đã hủy thao tác xóa.");
            return;
        }

        boolean result = roomService.deleteRoom(roomId);

        if (result) {
            System.out.println("Xóa phòng thành công.");
        } else {
            System.out.println("Xóa phòng thất bại.");
        }
    }

    private void createSupportAccount() {
        System.out.println("\n--- TẠO TÀI KHOẢN SUPPORT ---");

        System.out.print("Nhập username: ");
        String username = scanner.nextLine();

        System.out.print("Nhập password: ");
        String password = scanner.nextLine();

        System.out.print("Nhập full name: ");
        String fullName = scanner.nextLine();

        System.out.print("Nhập email: ");
        String email = scanner.nextLine();

        System.out.print("Nhập phone: ");
        String phone = scanner.nextLine();

        boolean result = userService.createSupportAccount(username, password, fullName, email, phone);

        if (result) {
            System.out.println("Tạo tài khoản support thành công.");
        } else {
            System.out.println("Tạo tài khoản thất bại. Username có thể đã tồn tại.");
        }
    }

    private void showAllEquipments() {
        List<Equipment> equipments = equipmentService.getAllEquipments();

        if (equipments.isEmpty()) {
            System.out.println("Chưa có thiết bị nào.");
            return;
        }

        System.out.println("\n+------+---------------------------+-------------+------------+-------------+");
        System.out.println("| ID   | Tên thiết bị              | Tổng số     | Khả dụng   | Trạng thái  |");
        System.out.println("+------+---------------------------+-------------+------------+-------------+");
        for (Equipment equipment : equipments) {
            System.out.printf("| %-4d | %-25s | %-11d | %-10d | %-11s |\n",
                    equipment.getEquipmentId(),
                    equipment.getEquipmentName(),
                    equipment.getTotalQuantity(),
                    equipment.getAvailableQuantity(),
                    equipment.getStatus());
        }
        System.out.println("+------+---------------------------+-------------+------------+-------------+");
    }

    private void showAllUsers() {
        List<User> users = userService.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("Chưa có người dùng nào.");
            return;
        }

        System.out.println("\n+------+--------------------+---------------------------+------------+-------------+");
        System.out.println("| ID   | Username           | Họ tên                    | Vai trò    | Trạng thái  |");
        System.out.println("+------+--------------------+---------------------------+------------+-------------+");
        for (User user : users) {
            System.out.printf("| %-4d | %-18s | %-25s | %-10s | %-11s |\n",
                    user.getUserId(),
                    user.getUsername(),
                    user.getFullName(),
                    user.getRole(),
                    user.getStatus());
        }
        System.out.println("+------+--------------------+---------------------------+------------+-------------+");
    }

    private void manageServices() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ DỊCH VỤ ---");
            System.out.println("1. Xem danh sách dịch vụ");
            System.out.println("2. Thêm dịch vụ");
            System.out.println("3. Sửa dịch vụ");
            System.out.println("4. Xóa dịch vụ");
            System.out.println("5. Quay lại");
            System.out.print("Chọn: ");

            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1:
                    showAllServices();
                    break;
                case 2:
                    addService();
                    break;
                case 3:
                    updateService();
                    break;
                case 4:
                    deleteService();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void showAllServices() {
        List<Service> services = serviceService.getAllServices();
        if (services.isEmpty()) {
            System.out.println("Chưa có dịch vụ nào.");
            return;
        }
        System.out.println("\n--- DANH SÁCH DỊCH VỤ ---");
        for (Service s : services) {
            System.out.printf("ID: %d | %-20s | Giá: %.2f\n", s.getServiceId(), s.getServiceName(), s.getPrice());
        }
    }

    private void addService() {
        System.out.print("Nhập tên dịch vụ: ");
        String name = scanner.nextLine();
        System.out.print("Nhập giá: ");
        double price = Double.parseDouble(scanner.nextLine());

        Service s = new Service();
        s.setServiceName(name);
        s.setPrice(price);

        if (serviceService.addService(s)) {
            System.out.println("Thêm dịch vụ thành công.");
        } else {
            System.out.println("Thêm thất bại.");
        }
    }

    private void updateService() {
        System.out.print("Nhập ID dịch vụ muốn sửa: ");
        int id = Integer.parseInt(scanner.nextLine());
        Service s = serviceService.getServiceById(id);
        if (s == null) {
            System.out.println("Không tìm thấy dịch vụ.");
            return;
        }

        System.out.print("Nhập tên mới: ");
        s.setServiceName(scanner.nextLine());
        System.out.print("Nhập giá mới: ");
        s.setPrice(Double.parseDouble(scanner.nextLine()));

        if (serviceService.updateService(s)) {
            System.out.println("Cập nhật thành công.");
        } else {
            System.out.println("Cập nhật thất bại.");
        }
    }

    private void deleteService() {
        System.out.print("Nhập ID dịch vụ muốn xóa: ");
        int id = Integer.parseInt(scanner.nextLine());
        if (serviceService.deleteService(id)) {
            System.out.println("Xóa thành công.");
        } else {
            System.out.println("Xóa thất bại.");
        }
    }
}