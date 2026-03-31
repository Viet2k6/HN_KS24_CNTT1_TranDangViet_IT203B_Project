package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JDBCConnection {

    private static JDBCConnection instance;

    private static final String URL = "jdbc:mysql://localhost:3306/meeting_management";
    private static final String USER = "root";
    private static final String PASSWORD = "Viet2006**";

    private JDBCConnection() {
    }

    public static JDBCConnection getInstance() {
        if (instance == null) {
            instance = new JDBCConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public void testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("Ket noi MySQL thanh cong");
            }
        } catch (SQLException e) {
            System.out.println("Ket noi that bai");
            e.printStackTrace();
        }
    }
}