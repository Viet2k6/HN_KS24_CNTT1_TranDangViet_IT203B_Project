package presentation;

import model.User;
import service.AuthService;


import java.util.Scanner;

public class AuthMenu {
    private final AuthService authService;
    private final Scanner scanner;

    public AuthMenu() {
        this.authService = new AuthService();
        this.scanner = new Scanner(System.in);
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
            System.out.print("Chọn: ");

            int choice = Integer.parseInt(scanner.nextLine());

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
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void registerEmployee() {
        System.out.println("\n--- ĐĂNG KÝ EMPLOYEE ---");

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

        boolean result = authService.registerEmployee(username, password, fullName, email, phone);

        if (result) {
            System.out.println("Đăng ký thành công.");
        } else {
            System.out.println("Đăng ký thất bại. Username có thể đã tồn tại.");
        }
    }

    private void login() {
        System.out.println("\n--- ĐĂNG NHẬP ---");

        System.out.print("Nhập username: ");
        String username = scanner.nextLine();

        System.out.print("Nhập password: ");
        String password = scanner.nextLine();

        User user = authService.login(username, password);

        if (user == null) {
            System.out.println("Đăng nhập thất bại. Sai username hoặc password.");
            return;
        }

        System.out.println("Đăng nhập thành công. Vai trò: " + user.getRole());

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            AdminMenu adminMenu = new AdminMenu(user);
            adminMenu.show();
        } else if ("SUPPORT".equalsIgnoreCase(user.getRole())) {
            SupportMenu supportMenu = new SupportMenu(user);
            supportMenu.show();
        } else if ("EMPLOYEE".equalsIgnoreCase(user.getRole())) {
            EmployeeMenu employeeMenu = new EmployeeMenu(user);
            employeeMenu.show();
        }
    }
}