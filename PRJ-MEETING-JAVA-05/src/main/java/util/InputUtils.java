package util;

import java.util.Scanner;
import java.util.regex.Pattern;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.sql.Date;
import java.sql.Time;

public class InputUtils {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final String PHONE_REGEX = "^\\d{10,11}$";

    public static String readString(String prompt, boolean required) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (required && input.isEmpty()) {
                System.out.println("Lỗi: Trường này không được để trống.");
                continue;
            }
            return input;
        }
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Lỗi: Vui lòng nhập một số.");
                    continue;
                }
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.printf("Lỗi: Vui lòng nhập số trong khoảng từ %d đến %d.\n", min, max);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Vui lòng nhập một số nguyên hợp lệ.");
            }
        }
    }

    public static double readDouble(String prompt, double min) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Lỗi: Vui lòng nhập một số.");
                    continue;
                }
                double value = Double.parseDouble(input);
                if (value < min) {
                    System.out.printf("Lỗi: Vui lòng nhập số >= %.2f.\n", min);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Vui lòng nhập một số thực hợp lệ.");
            }
        }
    }

    public static String readEmail(String prompt) {
        while (true) {
            String email = readString(prompt, true);
            if (Pattern.compile(EMAIL_REGEX).matcher(email).matches()) {
                return email;
            }
            System.out.println("Lỗi: Định dạng email không hợp lệ (Ví dụ: abc@gmail.com).");
        }
    }

    public static String readPhone(String prompt) {
        while (true) {
            String phone = readString(prompt, true);
            if (Pattern.compile(PHONE_REGEX).matcher(phone).matches()) {
                return phone;
            }
            System.out.println("Lỗi: Số điện thoại phải có 10-11 chữ số.");
        }
    }

    public static Date readDate(String prompt) {
        while (true) {
            System.out.print(prompt + " (yyyy-mm-dd): ");
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Lỗi: Ngày không được để trống.");
                    continue;
                }
                Date date = Date.valueOf(input);
                if (date.before(Date.valueOf(LocalDate.now()))) {
                    System.out.println("Lỗi: Ngày không được ở trong quá khứ.");
                    continue;
                }
                return date;
            } catch (IllegalArgumentException e) {
                System.out.println("Lỗi: Định dạng ngày không hợp lệ (yyyy-mm-dd).");
            }
        }
    }

    public static Time readTime(String prompt) {
        while (true) {
            System.out.print(prompt + " (HH:mm): ");
            try {
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Lỗi: Giờ không được để trống.");
                    continue;
                }
                if (input.length() == 5) {
                    input += ":00";
                }
                return Time.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Lỗi: Định dạng giờ không hợp lệ (HH:mm).");
            }
        }
    }
}
