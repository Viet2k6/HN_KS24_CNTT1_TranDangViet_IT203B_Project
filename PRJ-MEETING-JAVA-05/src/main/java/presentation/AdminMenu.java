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
import util.InputUtils;

import java.util.List;

public class AdminMenu {
    private final RoomService roomService;
    private final UserService userService;
    private final EquipmentService equipmentService;
    private final ServiceService serviceService;
    private final User currentUser;

    public AdminMenu(User user) {
        this.roomService = new RoomService();
        this.userService = new UserService();
        this.equipmentService = new EquipmentService();
        this.serviceService = new ServiceService();
        this.currentUser = user;
    }

    public void show() {
        while (true) {
            System.out.println("\n+------------------------------------------+");
            System.out.println("|                MENU ADMIN                |");
            System.out.println("+------------------------------------------+");
            System.out.println("| 1. Quản lý phòng                         |");
            System.out.println("| 2. Quản lý thiết bị                      |");
            System.out.println("| 3. Quản lý dịch vụ                       |");
            System.out.println("| 4. Quản lý người dùng                    |");
            System.out.println("| 5. Quản lý yêu cầu đặt phòng             |");
            System.out.println("| 6. Xem và cập nhật hồ sơ                 |");
            System.out.println("| 7. Đăng xuất                             |");
            System.out.println("+------------------------------------------+");
            
            int choice = InputUtils.readInt("Chọn: ", 1, 7);
            switch (choice) {
                case 1: manageRooms(); break;
                case 2: manageEquipments(); break;
                case 3: manageServices(); break;
                case 4: manageUsers(); break;
                case 5: manageBookings(); break;
                case 6: updateProfile(); break;
                case 7: return;
            }
        }
    }

    private void manageRooms() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ PHÒNG ---");
            System.out.println("1. Xem danh sách phòng");
            System.out.println("2. Thêm phòng");
            System.out.println("3. Sửa phòng");
            System.out.println("4. Xóa phòng");
            System.out.println("5. Quay lại");
            int choice = InputUtils.readInt("Chọn: ", 1, 5);
            switch (choice) {
                case 1: showAllRooms(); break;
                case 2: addRoom(); break;
                case 3: updateRoom(); break;
                case 4: deleteRoom(); break;
                case 5: return;
            }
        }
    }

    private void manageEquipments() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ THIẾT BỊ ---");
            System.out.println("1. Xem danh sách thiết bị");
            System.out.println("2. Thêm thiết bị");
            System.out.println("3. Cập nhật số lượng");
            System.out.println("4. Xóa thiết bị");
            System.out.println("5. Quay lại");
            int choice = InputUtils.readInt("Chọn: ", 1, 5);
            switch (choice) {
                case 1: showAllEquipments(); break;
                case 2: addEquipment(); break;
                case 3: updateAvailableQuantity(); break;
                case 4: deleteEquipment(); break;
                case 5: return;
            }
        }
    }

    private void manageUsers() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ NGƯỜI DÙNG ---");
            System.out.println("1. Xem danh sách người dùng");
            System.out.println("2. Tạo tài khoản Support");
            System.out.println("3. Khóa/Mở khóa tài khoản");
            System.out.println("4. Quay lại");
            int choice = InputUtils.readInt("Chọn: ", 1, 4);
            switch (choice) {
                case 1: showAllUsers(); break;
                case 2: createSupportAccount(); break;
                case 3: toggleUserStatus(); break;
                case 4: return;
            }
        }
    }

    private void toggleUserStatus() {
        int userId = InputUtils.readInt("Nhập ID người dùng: ", 1, Integer.MAX_VALUE);
        User user = userService.getUserById(userId);
        if (user == null) {
            System.out.println("Không tìm thấy người dùng.");
            return;
        }
        String newStatus = user.getStatus().equalsIgnoreCase("ACTIVE") ? "INACTIVE" : "ACTIVE";
        if (userService.updateUserStatus(userId, newStatus)) {
            System.out.println("Đã cập nhật trạng thái người dùng thành: " + newStatus);
        } else {
            System.out.println("Cập nhật thất bại.");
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

    private void manageBookings() {
        BookingService bookingService = new BookingService();
        List<Booking> bookings = bookingService.getAllBookings();

        if (bookings.isEmpty()) {
            System.out.println("Chưa có yêu cầu đặt phòng nào.");
            return;
        }

        System.out.println("\n+------+------------+-------------+---------+----------------------+------------+------------+");
        System.out.println("| ID   | Ngày       | Giờ         | Phòng   | Mục đích             | Trạng thái | Support    |");
        System.out.println("+------+------------+-------------+---------+----------------------+------------+------------+");
        for (Booking b : bookings) {
            System.out.printf("| %-4d | %-10s | %s-%s | %-7d | %-20s | %-10s | %-10s |\n",
                    b.getBookingId(), b.getBookingDate(), b.getStartTime(), b.getEndTime(),
                    b.getRoomId(), b.getPurpose(), b.getStatus(),
                    b.getAssignedTo() != null ? b.getAssignedTo() : "None");
        }
        System.out.println("+------+------------+-------------+---------+----------------------+------------+------------+");

        int bookingId = InputUtils.readInt("\nNhập ID booking để duyệt/từ chối (hoặc 0 để quay lại): ", 0, Integer.MAX_VALUE);
        if (bookingId == 0) return;

        System.out.println("1. Duyệt (Approve)");
        System.out.println("2. Từ chối (Reject)");
        int action = InputUtils.readInt("Chọn: ", 1, 2);

        if (action == 1) {
            approveBooking(bookingId);
        } else {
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

        int supportId = InputUtils.readInt("Nhập ID nhân viên hỗ trợ: ", 1, Integer.MAX_VALUE);

        boolean success = bookingService.approveAndAssign(bookingId, supportId);
        if (success) {
            System.out.println("Đã duyệt và phân công nhân viên hỗ trợ.");
        } else {
            System.out.println("Thao tác thất bại.");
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

    private void addRoom() {
        System.out.println("\n--- THÊM PHÒNG ---");
        String roomName = InputUtils.readString("Nhập tên phòng: ", true);
        int capacity = InputUtils.readInt("Nhập sức chứa: ", 1, 1000);
        String location = InputUtils.readString("Nhập vị trí: ", true);
        String status = InputUtils.readString("Nhập trạng thái (AVAILABLE/UNAVAILABLE): ", true).toUpperCase();

        if (roomService.addRoom(roomName, capacity, location, status)) {
            System.out.println("Thêm phòng thành công.");
        } else {
            System.out.println("Thêm phòng thất bại.");
        }
    }

    private void addEquipment() {
        System.out.println("\n--- THÊM THIẾT BỊ ---");
        String equipmentName = InputUtils.readString("Nhập tên thiết bị: ", true);
        int totalQuantity = InputUtils.readInt("Nhập tổng số lượng: ", 1, 1000);
        int availableQuantity = InputUtils.readInt("Nhập số lượng khả dụng: ", 0, totalQuantity);
        String status = InputUtils.readString("Nhập trạng thái (AVAILABLE/BROKEN): ", true).toUpperCase();

        if (equipmentService.addEquipment(equipmentName, totalQuantity, availableQuantity, status)) {
            System.out.println("Thêm thiết bị thành công.");
        } else {
            System.out.println("Thêm thiết bị thất bại.");
        }
    }

    private void updateRoom() {
        int roomId = InputUtils.readInt("Nhập ID phòng: ", 1, Integer.MAX_VALUE);
        Room room = roomService.getRoomById(roomId);
        if (room == null) {
            System.out.println("Không tìm thấy phòng.");
            return;
        }
        String roomName = InputUtils.readString("Nhập tên phòng mới (Để trống để giữ nguyên): ", false);
        if (roomName.isEmpty()) roomName = room.getRoomName();

        int capacity = InputUtils.readInt("Nhập sức chứa mới (0 để giữ nguyên): ", 0, 1000);
        if (capacity == 0) capacity = room.getCapacity();

        String location = InputUtils.readString("Nhập vị trí mới (Để trống để giữ nguyên): ", false);
        if (location.isEmpty()) location = room.getLocation();

        String status = InputUtils.readString("Nhập trạng thái mới (AVAILABLE/UNAVAILABLE, Để trống để giữ nguyên): ", false).toUpperCase();
        if (status.isEmpty()) status = room.getStatus();

        if (roomService.updateRoom(roomId, roomName, capacity, location, status)) {
            System.out.println("Cập nhật phòng thành công.");
        } else {
            System.out.println("Cập nhật phòng thất bại.");
        }
    }

    private void updateAvailableQuantity() {
        int equipmentId = InputUtils.readInt("Nhập ID thiết bị: ", 1, Integer.MAX_VALUE);
        Equipment equipment = equipmentService.getEquipmentById(equipmentId);
        if (equipment == null) {
            System.out.println("Không tìm thấy thiết bị.");
            return;
        }
        int availableQuantity = InputUtils.readInt("Nhập số lượng khả dụng mới: ", 0, equipment.getTotalQuantity());
        if (equipmentService.updateAvailableQuantity(equipmentId, availableQuantity)) {
            System.out.println("Cập nhật thành công.");
        } else {
            System.out.println("Cập nhật thất bại.");
        }
    }

    private void deleteEquipment() {
        int id = InputUtils.readInt("Nhập ID thiết bị muốn xóa: ", 1, Integer.MAX_VALUE);
        if (equipmentService.deleteEquipment(id)) {
            System.out.println("Xóa thành công.");
        } else {
            System.out.println("Xóa thất bại.");
        }
    }

    private void deleteRoom() {
        int roomId = InputUtils.readInt("Nhập ID phòng: ", 1, Integer.MAX_VALUE);
        if (roomService.deleteRoom(roomId)) {
            System.out.println("Xóa phòng thành công.");
        } else {
            System.out.println("Xóa phòng thất bại.");
        }
    }

    private void createSupportAccount() {
        System.out.println("\n--- TẠO TÀI KHOẢN SUPPORT ---");
        String username = InputUtils.readString("Nhập username: ", true);
        String password = InputUtils.readString("Nhập password: ", true);
        String fullName = InputUtils.readString("Nhập full name: ", true);
        String email = InputUtils.readEmail("Nhập email: ");
        String phone = InputUtils.readPhone("Nhập phone: ");

        if (userService.createSupportAccount(username, password, fullName, email, phone)) {
            System.out.println("Tạo tài khoản support thành công.");
        } else {
            System.out.println("Tạo tài khoản thất bại.");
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
                    equipment.getEquipmentId(), equipment.getEquipmentName(),
                    equipment.getTotalQuantity(), equipment.getAvailableQuantity(), equipment.getStatus());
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
                    user.getUserId(), user.getUsername(), user.getFullName(), user.getRole(), user.getStatus());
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
            int choice = InputUtils.readInt("Chọn: ", 1, 5);
            switch (choice) {
                case 1: showAllServices(); break;
                case 2: addService(); break;
                case 3: updateService(); break;
                case 4: deleteService(); break;
                case 5: return;
            }
        }
    }

    private void showAllServices() {
        List<Service> services = serviceService.getAllServices();
        if (services.isEmpty()) {
            System.out.println("Chưa có dịch vụ nào.");
            return;
        }
        System.out.println("\n+------+----------------------+------------+");
        System.out.println("| ID   | Tên dịch vụ          | Giá        |");
        System.out.println("+------+----------------------+------------+");
        for (Service s : services) {
            System.out.printf("| %-4d | %-20s | %-10.2f |\n", s.getServiceId(), s.getServiceName(), s.getPrice());
        }
        System.out.println("+------+----------------------+------------+");
    }

    private void addService() {
        String name = InputUtils.readString("Nhập tên dịch vụ: ", true);
        double price = InputUtils.readDouble("Nhập giá: ", 0);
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
        int id = InputUtils.readInt("Nhập ID dịch vụ: ", 1, Integer.MAX_VALUE);
        Service s = serviceService.getServiceById(id);
        if (s == null) {
            System.out.println("Không tìm thấy dịch vụ.");
            return;
        }
        s.setServiceName(InputUtils.readString("Nhập tên mới: ", true));
        s.setPrice(InputUtils.readDouble("Nhập giá mới: ", 0));
        if (serviceService.updateService(s)) {
            System.out.println("Cập nhật thành công.");
        } else {
            System.out.println("Cập nhật thất bại.");
        }
    }

    private void deleteService() {
        int id = InputUtils.readInt("Nhập ID dịch vụ muốn xóa: ", 1, Integer.MAX_VALUE);
        if (serviceService.deleteService(id)) {
            System.out.println("Xóa thành công.");
        } else {
            System.out.println("Xóa thất bại.");
        }
    }
}
