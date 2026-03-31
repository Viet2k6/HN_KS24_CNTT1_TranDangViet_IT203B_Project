package org.example;

import presentation.AuthMenu;
import util.JDBCConnection;

public class Main {
    public static void main(String[] args) {
        JDBCConnection jdbc = JDBCConnection.getInstance();
        jdbc.testConnection();

        AuthMenu authMenu = new AuthMenu();
        authMenu.show();
    }
}
