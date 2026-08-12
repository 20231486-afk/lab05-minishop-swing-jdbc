package vn.edu.eaut.lab5.bus;

import vn.edu.eaut.lab5.dal.HoaDonDAL;
import vn.edu.eaut.lab5.dal.SanPhamDAL;
import vn.edu.eaut.lab5.model.ChiTietHoaDon;
import vn.edu.eaut.lab5.model.HoaDon;
import vn.edu.eaut.lab5.model.SanPham;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class HoaDonBUS {
    private final HoaDonDAL hoaDonDAL = new HoaDonDAL();
    private final SanPhamDAL sanPhamDAL = new SanPhamDAL();

    public List<HoaDon> findAll() throws SQLException {
        return hoaDonDAL.findAll();
    }

    public HoaDon findById(int maHd) throws SQLException {
        HoaDon hd = hoaDonDAL.findById(maHd);
        if (hd != null) {
            List<ChiTietHoaDon> chiTietList = hoaDonDAL.getChiTietByMaHd(maHd);
            hd.setChiTietList(chiTietList);
        }
        return hd;
    }

    public int createHoaDon(HoaDon hd, List<ChiTietHoaDon> chiTietList) throws SQLException {
        validate(hd, chiTietList);

        // Calculate total
        BigDecimal tongTien = BigDecimal.ZERO;
        for (ChiTietHoaDon ct : chiTietList) {
            tongTien = tongTien.add(ct.getThanhTien());
        }
        hd.setTongTien(tongTien);

        // Insert hoa don
        int maHd = hoaDonDAL.insertHoaDon(hd);
        if (maHd <= 0) {
            throw new SQLException("Khong the tao hoa don");
        }

        // Insert chi tiet and update stock
        for (ChiTietHoaDon ct : chiTietList) {
            ct.setMaHd(maHd);
            if (!hoaDonDAL.insertChiTietHoaDon(ct)) {
                throw new SQLException("Khong the them chi tiet hoa don");
            }

            // Update stock
            SanPham sp = sanPhamDAL.findAll().stream()
                    .filter(p -> p.getMaSp() == ct.getMaSp())
                    .findFirst()
                    .orElse(null);
            if (sp != null) {
                sp.setSoLuong(sp.getSoLuong() - ct.getSoLuong());
                sanPhamDAL.update(sp);
            }
        }

        return maHd;
    }

    public boolean deleteHoaDon(int maHd) throws SQLException {
        // Get chi tiet to restore stock
        List<ChiTietHoaDon> chiTietList = hoaDonDAL.getChiTietByMaHd(maHd);

        // Delete hoa don
        boolean result = hoaDonDAL.deleteHoaDon(maHd);

        if (result) {
            // Restore stock
            for (ChiTietHoaDon ct : chiTietList) {
                SanPham sp = sanPhamDAL.findAll().stream()
                        .filter(p -> p.getMaSp() == ct.getMaSp())
                        .findFirst()
                        .orElse(null);
                if (sp != null) {
                    sp.setSoLuong(sp.getSoLuong() + ct.getSoLuong());
                    sanPhamDAL.update(sp);
                }
            }
        }

        return result;
    }

    private void validate(HoaDon hd, List<ChiTietHoaDon> chiTietList) {
        if (hd.getNgayLap() == null) {
            throw new IllegalArgumentException("Ngay lap khong duoc rong");
        }
        if (hd.getMaKh() <= 0) {
            throw new IllegalArgumentException("Vui long chon khach hang");
        }
        if (chiTietList == null || chiTietList.isEmpty()) {
            throw new IllegalArgumentException("Hoa don phai co it nhat 1 san pham");
        }

        for (ChiTietHoaDon ct : chiTietList) {
            if (ct.getSoLuong() <= 0) {
                throw new IllegalArgumentException("So luong phai lon hon 0");
            }
        }
    }
}