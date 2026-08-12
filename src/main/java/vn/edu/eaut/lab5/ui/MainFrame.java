package vn.edu.eaut.lab5.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private SanPhamPanel sanPhamPanel;
    private KhachHangPanel khachHangPanel;
    private HoaDonPanel hoaDonPanel;
    private ThongKePanel thongKePanel;

    public MainFrame() {
        initComponents();
        setTitle("Quản lý cửa hàng MiniShop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        sanPhamPanel = new SanPhamPanel();
        khachHangPanel = new KhachHangPanel();
        hoaDonPanel = new HoaDonPanel();
        thongKePanel = new ThongKePanel();

        tabbedPane.addTab("Sản phẩm", sanPhamPanel);
        tabbedPane.addTab("Khách hàng", khachHangPanel);
        tabbedPane.addTab("Hóa đơn", hoaDonPanel);
        tabbedPane.addTab("Thống kê", thongKePanel);

        add(tabbedPane);
    }

    public void refreshAll() {
        sanPhamPanel.refreshTable();
        khachHangPanel.refreshTable();
        hoaDonPanel.refreshTable();
        thongKePanel.refreshData();
    }
}