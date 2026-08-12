package vn.edu.eaut.lab5.dal;

import vn.edu.eaut.lab5.config.DBHelper;
import java.math.BigDecimal;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class ThongKeDAL {
    public int countSanPham() throws SQLException {
        String sql = "SELECT COUNT(*) FROM san_pham";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public int countKhachHang() throws SQLException {
        String sql = "SELECT COUNT(*) FROM khach_hang";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public int countHoaDon() throws SQLException {
        String sql = "SELECT COUNT(*) FROM hoa_don";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public BigDecimal tongDoanhThu() throws SQLException {
        String sql = "SELECT COALESCE(SUM(tong_tien), 0) FROM hoa_don";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public Map<String, Integer> thongKeSanPhamBanChay() throws SQLException {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT sp.ten_sp, COALESCE(SUM(cthd.so_luong), 0) as total " +
                "FROM san_pham sp " +
                "LEFT JOIN chi_tiet_hoa_don cthd ON sp.ma_sp = cthd.ma_sp " +
                "GROUP BY sp.ma_sp, sp.ten_sp " +
                "ORDER BY total DESC LIMIT 10";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("ten_sp"), rs.getInt("total"));
            }
        }
        return map;
    }

    public Map<String, BigDecimal> doanhThuTheoNgay() throws SQLException {
        Map<String, BigDecimal> map = new HashMap<>();
        String sql = "SELECT ngay_lap, COALESCE(SUM(tong_tien), 0) as total " +
                "FROM hoa_don " +
                "GROUP BY ngay_lap " +
                "ORDER BY ngay_lap DESC LIMIT 30";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getDate("ngay_lap").toString(), rs.getBigDecimal("total"));
            }
        }
        return map;
    }
}