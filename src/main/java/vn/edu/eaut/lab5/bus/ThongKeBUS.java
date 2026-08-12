package vn.edu.eaut.lab5.bus;

import vn.edu.eaut.lab5.dal.ThongKeDAL;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;

public class ThongKeBUS {
    private final ThongKeDAL thongKeDAL = new ThongKeDAL();

    public int getSoLuongSanPham() throws SQLException {
        return thongKeDAL.countSanPham();
    }

    public int getSoLuongKhachHang() throws SQLException {
        return thongKeDAL.countKhachHang();
    }

    public int getSoLuongHoaDon() throws SQLException {
        return thongKeDAL.countHoaDon();
    }

    public BigDecimal getTongDoanhThu() throws SQLException {
        return thongKeDAL.tongDoanhThu();
    }

    public Map<String, Integer> getSanPhamBanChay() throws SQLException {
        return thongKeDAL.thongKeSanPhamBanChay();
    }

    public Map<String, BigDecimal> getDoanhThuTheoNgay() throws SQLException {
        return thongKeDAL.doanhThuTheoNgay();
    }
}