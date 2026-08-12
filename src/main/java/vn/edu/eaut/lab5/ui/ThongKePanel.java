package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.bus.ThongKeBUS;
import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;

public class ThongKePanel extends JPanel {
    private ThongKeBUS thongKeBUS = new ThongKeBUS();
    private JLabel lblSoSanPham, lblSoKhachHang, lblSoHoaDon, lblTongDoanhThu;
    private JTextArea txtSanPhamBanChay;
    private JButton btnRefresh;

    public ThongKePanel() {
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: refresh button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRefresh = new JButton("Cập nhật");
        topPanel.add(btnRefresh);
        add(topPanel, BorderLayout.NORTH);

        // Center: statistics
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Thống kê tổng quát"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(new JLabel("Tổng số sản phẩm:"), gbc);
        gbc.gridx = 1;
        lblSoSanPham = new JLabel("0");
        lblSoSanPham.setFont(new Font("Arial", Font.BOLD, 16));
        centerPanel.add(lblSoSanPham, gbc);

        gbc.gridx = 2;
        centerPanel.add(new JLabel("Tổng số khách hàng:"), gbc);
        gbc.gridx = 3;
        lblSoKhachHang = new JLabel("0");
        lblSoKhachHang.setFont(new Font("Arial", Font.BOLD, 16));
        centerPanel.add(lblSoKhachHang, gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 1;
        centerPanel.add(new JLabel("Tổng số hóa đơn:"), gbc);
        gbc.gridx = 1;
        lblSoHoaDon = new JLabel("0");
        lblSoHoaDon.setFont(new Font("Arial", Font.BOLD, 16));
        centerPanel.add(lblSoHoaDon, gbc);

        gbc.gridx = 2;
        centerPanel.add(new JLabel("Tổng doanh thu:"), gbc);
        gbc.gridx = 3;
        lblTongDoanhThu = new JLabel("0 VND");
        lblTongDoanhThu.setFont(new Font("Arial", Font.BOLD, 16));
        lblTongDoanhThu.setForeground(new Color(0, 128, 0));
        centerPanel.add(lblTongDoanhThu, gbc);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom: best selling products
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Top sản phẩm bán chạy"));
        txtSanPhamBanChay = new JTextArea(10, 40);
        txtSanPhamBanChay.setEditable(false);
        txtSanPhamBanChay.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(txtSanPhamBanChay);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> refreshData());
    }

    public void refreshData() {
        try {
            // Thong ke tong quan
            int soSanPham = thongKeBUS.getSoLuongSanPham();
            int soKhachHang = thongKeBUS.getSoLuongKhachHang();
            int soHoaDon = thongKeBUS.getSoLuongHoaDon();
            BigDecimal tongDoanhThu = thongKeBUS.getTongDoanhThu();

            lblSoSanPham.setText(String.valueOf(soSanPham));
            lblSoKhachHang.setText(String.valueOf(soKhachHang));
            lblSoHoaDon.setText(String.valueOf(soHoaDon));
            lblTongDoanhThu.setText(String.format("%,.0f VND", tongDoanhThu));

            // San pham ban chay
            Map<String, Integer> topProducts = thongKeBUS.getSanPhamBanChay();
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-5s %-30s %s\n", "STT", "Tên sản phẩm", "Số lượng bán"));
            sb.append("------------------------------------------------\n");
            int i = 1;
            for (Map.Entry<String, Integer> entry : topProducts.entrySet()) {
                if (i > 10) break;
                sb.append(String.format("%-5d %-30s %d\n", i, entry.getKey(), entry.getValue()));
                i++;
            }
            if (topProducts.isEmpty()) {
                sb.append("Chưa có dữ liệu bán hàng");
            }
            txtSanPhamBanChay.setText(sb.toString());

        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi tải thống kê: " + e.getMessage());
        }
    }
}