package presentation;

import model.User;
import service.AuthService;
import util.InputUtils;

public class AuthMenu {
    private final AuthService authService;

    public AuthMenu() {
        this.authService = new AuthService();
    }

    public void show() {
        while (true) {
            System.out.println("\n+------------------------------------------+");
            System.out.println("|      HỆ THỐNG QUẢN LÝ ĐẶT PHÒNG HỌP      |");
            System.out.println("+------------------------------------------+");
            System.out.println("| 1. Đăng ký Employee                      |");
            System.out.println("| 2. Đăng nhập                             |");
            System.out.println("| 3. Thoát                                 |");
            System.out.println("+------------------------------------------+");
            
            int choice = InputUtils.readInt("Chọn: ", 1, 3);

            switch (choice) {
                case 1:
                    registerEmployee();
                    break;
                case 2:
                    login();
                    break;
                case 3:
                    System.out.println("Thoát chương trình.");
                    return;
            }
        }
    }

    private void registerEmployee() {
        System.out.println("\n--- ĐĂNG KÝ EMPLOYEE ---");

        String username = InputUtils.readString("Nhập username: ", true);
        String password = InputUtils.readString("Nhập password: ", true);
        String fullName = InputUtils.readString("Nhập full name: ", true);
        String email = InputUtils.readEmail("Nhập email: ");
        String phone = InputUtils.readPhone("Nhập phone: ");

        boolean result = authService.registerEmployee(username, password, fullName, email, phone);

        if (result) {
            System.out.println("Đăng ký thành công.");
        } else {
            System.out.println("Đăng ký thất bại. Username có thể đã tồn tại.");
        }
    }

    private void login() {
        System.out.println("\n--- ĐĂNG NHẬP ---");

        String username = InputUtils.readString("Nhập username: ", true);
        String password = InputUtils.readString("Nhập password: ", true);

        User user = authService.login(username, password);

        if (user == null) {
            System.out.println("Đăng nhập thất bại. Sai username hoặc password.");
            return;
        }

        if ("INACTIVE".equalsIgnoreCase(user.getStatus())) {
            System.out.println("Tài khoản của bạn đã bị khóa.");
            return;
        }

        System.out.println("Đăng nhập thành công. Chào mừng " + user.getFullName() + " (" + user.getRole() + ")");

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            new AdminMenu(user).show();
        } else if ("SUPPORT".equalsIgnoreCase(user.getRole())) {
            new SupportMenu(user).show();
        } else if ("EMPLOYEE".equalsIgnoreCase(user.getRole())) {
            new EmployeeMenu(user).show();
        }
    }
}
