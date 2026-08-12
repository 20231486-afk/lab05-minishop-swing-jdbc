package vn.edu.eaut.lab5.util;

public class SessionManager {
    private static String currentUser;
    private static String role;

    public static void login(String username, String role) {
        currentUser = username;
        SessionManager.role = role;
    }

    public static boolean hasPermission(String action) {
        if ("ADMIN".equals(role)) return true;
        if ("NHANVIEN".equals(role)) {
            return !action.equals("DELETE") && !action.equals("THONGKE");
        }
        if ("KETOAN".equals(role)) {
            return action.equals("VIEW") || action.equals("THONGKE");
        }
        return false;
    }
}
