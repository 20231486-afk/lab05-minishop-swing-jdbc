package vn.edu.eaut.lab5.dal;

import vn.edu.eaut.lab5.config.DBHelper;
import vn.edu.eaut.lab5.model.ChiTietHoaDon;
import vn.edu.eaut.lab5.model.HoaDon;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAL {
    public List<HoaDon> findAll() throws SQLException {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT hd.ma_hd, hd.ngay_lap, hd.ma_kh, kh.ten_kh, hd.tong_tien " +
                "FROM hoa_don hd JOIN khach_hang kh ON hd.ma_kh = kh.ma_kh " +
                "ORDER BY hd.ma_hd DESC";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHd(rs.getInt("ma_hd"));
                hd.setNgayLap(rs.getDate("ngay_lap"));
                hd.setMaKh(rs.getInt("ma_kh"));
                hd.setTenKh(rs.getString("ten_kh"));
                hd.setTongTien(rs.getBigDecimal("tong_tien"));
                list.add(hd);
            }
        }
        return list;
    }

    public HoaDon findById(int maHd) throws SQLException {
        String sql = "SELECT hd.ma_hd, hd.ngay_lap, hd.ma_kh, kh.ten_kh, hd.tong_tien " +
                "FROM hoa_don hd JOIN khach_hang kh ON hd.ma_kh = kh.ma_kh " +
                "WHERE hd.ma_hd = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    HoaDon hd = new HoaDon();
                    hd.setMaHd(rs.getInt("ma_hd"));
                    hd.setNgayLap(rs.getDate("ngay_lap"));
                    hd.setMaKh(rs.getInt("ma_kh"));
                    hd.setTenKh(rs.getString("ten_kh"));
                    hd.setTongTien(rs.getBigDecimal("tong_tien"));
                    return hd;
                }
            }
        }
        return null;
    }

    public List<ChiTietHoaDon> getChiTietByMaHd(int maHd) throws SQLException {
        List<ChiTietHoaDon> list = new ArrayList<>();
        String sql = "SELECT cthd.ma_sp, sp.ten_sp, cthd.so_luong, cthd.don_gia, cthd.thanh_tien " +
                "FROM chi_tiet_hoa_don cthd JOIN san_pham sp ON cthd.ma_sp = sp.ma_sp " +
                "WHERE cthd.ma_hd = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHd);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon ct = new ChiTietHoaDon();
                    ct.setMaSp(rs.getInt("ma_sp"));
                    ct.setTenSp(rs.getString("ten_sp"));
                    ct.setSoLuong(rs.getInt("so_luong"));
                    ct.setDonGia(rs.getBigDecimal("don_gia"));
                    ct.setThanhTien(rs.getBigDecimal("thanh_tien"));
                    list.add(ct);
                }
            }
        }
        return list;
    }

    public int insertHoaDon(HoaDon hd) throws SQLException {
        String sql = "INSERT INTO hoa_don(ngay_lap, ma_kh, tong_tien) VALUES (?, ?, ?)";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, hd.getNgayLap());
            ps.setInt(2, hd.getMaKh());
            ps.setBigDecimal(3, hd.getTongTien());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean insertChiTietHoaDon(ChiTietHoaDon ct) throws SQLException {
        String sql = "INSERT INTO chi_tiet_hoa_don(ma_hd, ma_sp, so_luong, don_gia, thanh_tien) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ct.getMaHd());
            ps.setInt(2, ct.getMaSp());
            ps.setInt(3, ct.getSoLuong());
            ps.setBigDecimal(4, ct.getDonGia());
            ps.setBigDecimal(5, ct.getThanhTien());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTongTien(int maHd, BigDecimal tongTien) throws SQLException {
        String sql = "UPDATE hoa_don SET tong_tien = ? WHERE ma_hd = ?";
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, tongTien);
            ps.setInt(2, maHd);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteHoaDon(int maHd) throws SQLException {
        Connection conn = null;
        try {
            conn = DBHelper.getConnection();
            conn.setAutoCommit(false);

            // Delete chi tiet first
            String sql1 = "DELETE FROM chi_tiet_hoa_don WHERE ma_hd = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql1)) {
                ps.setInt(1, maHd);
                ps.executeUpdate();
            }

            // Delete hoa don
            String sql2 = "DELETE FROM hoa_don WHERE ma_hd = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql2)) {
                ps.setInt(1, maHd);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }
}