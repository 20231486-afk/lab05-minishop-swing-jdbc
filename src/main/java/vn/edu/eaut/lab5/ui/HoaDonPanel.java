package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.bus.HoaDonBUS;
import vn.edu.eaut.lab5.bus.KhachHangBUS;
import vn.edu.eaut.lab5.bus.SanPhamBUS;
import vn.edu.eaut.lab5.model.ChiTietHoaDon;
import vn.edu.eaut.lab5.model.HoaDon;
import vn.edu.eaut.lab5.model.KhachHang;
import vn.edu.eaut.lab5.model.SanPham;
import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HoaDonPanel extends JPanel {
    private HoaDonBUS hoaDonBUS = new HoaDonBUS();
    private KhachHangBUS khachHangBUS = new KhachHangBUS();
    private SanPhamBUS sanPhamBUS = new SanPhamBUS();

    private JTable table, chiTietTable;
    private DefaultTableModel tableModel, chiTietTableModel;
    private JComboBox<KhachHang> cbKhachHang;
    private JComboBox<SanPham> cbSanPham;
    private JTextField txtSoLuong;
    private JButton btnAdd, btnDelete, btnAddCT, btnRemoveCT, btnExport;
    private List<ChiTietHoaDon> chiTietList = new ArrayList<>();
    private int selectedId = 0;

    public HoaDonPanel() {
        initComponents();
        loadData();
        loadKhachHang();
        loadSanPham();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel: create invoice
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Tạo hóa đơn"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0;
        gbc.gridy = row;
        topPanel.add(new JLabel("Khách hàng:"), gbc);
        gbc.gridx = 1;
        cbKhachHang = new JComboBox<>();
        cbKhachHang.setPreferredSize(new Dimension(200, 25));
        topPanel.add(cbKhachHang, gbc);

        gbc.gridx = 2;
        topPanel.add(new JLabel("Sản phẩm:"), gbc);
        gbc.gridx = 3;
        cbSanPham = new JComboBox<>();
        cbSanPham.setPreferredSize(new Dimension(200, 25));
        topPanel.add(cbSanPham, gbc);

        gbc.gridx = 4;
        topPanel.add(new JLabel("Số lượng:"), gbc);
        gbc.gridx = 5;
        txtSoLuong = new JTextField(10);
        topPanel.add(txtSoLuong, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 6;
        btnAddCT = new JButton("Thêm vào hóa đơn");
        topPanel.add(btnAddCT, gbc);

        add(topPanel, BorderLayout.NORTH);

        // Center: chi tiet table
        String[] chiTietColumns = {"Mã SP", "Tên sản phẩm", "Số lượng", "Đơn giá", "Thành tiền"};
        chiTietTableModel = new DefaultTableModel(chiTietColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        chiTietTable = new JTable(chiTietTableModel);
        JScrollPane chiTietScroll = new JScrollPane(chiTietTable);
        chiTietScroll.setBorder(BorderFactory.createTitledBorder("Chi tiết hóa đơn"));
        add(chiTietScroll, BorderLayout.CENTER);

        // South: bottom panel with buttons and table
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnRemoveCT = new JButton("Xóa sản phẩm");
        btnAdd = new JButton("Tạo hóa đơn");
        btnDelete = new JButton("Xóa hóa đơn");
        btnExport = new JButton("Xuất hóa đơn");
        buttonPanel.add(btnRemoveCT);
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnExport);
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);

        // Table hoa don
        String[] columns = {"Mã HD", "Ngày lập", "Khách hàng", "Tổng tiền"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn"));
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);

        // Events
        btnAddCT.addActionListener(e -> addChiTiet());
        btnRemoveCT.addActionListener(e -> removeChiTiet());
        btnAdd.addActionListener(e -> createHoaDon());
        btnDelete.addActionListener(e -> deleteHoaDon());
        btnExport.addActionListener(e -> exportHoaDon(selectedId));

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    loadChiTietHoaDon(selectedId);
                }
            }
        });
    }

    private void loadData() {
        try {
            List<HoaDon> list = hoaDonBUS.findAll();
            tableModel.setRowCount(0);
            for (HoaDon hd : list) {
                tableModel.addRow(new Object[]{
                        hd.getMaHd(),
                        hd.getNgayLap(),
                        hd.getTenKh(),
                        hd.getTongTien()
                });
            }
        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void loadKhachHang() {
        try {
            List<KhachHang> list = khachHangBUS.findAll();
            cbKhachHang.removeAllItems();
            for (KhachHang kh : list) {
                cbKhachHang.addItem(kh);
            }
        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi tải khách hàng: " + e.getMessage());
        }
    }

    private void loadSanPham() {
        try {
            List<SanPham> list = sanPhamBUS.findAll();
            cbSanPham.removeAllItems();
            for (SanPham sp : list) {
                if (sp.getSoLuong() > 0) {
                    cbSanPham.addItem(sp);
                }
            }
        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi tải sản phẩm: " + e.getMessage());
        }
    }

    private void loadChiTietHoaDon(int maHd) {
        try {
            HoaDon hd = hoaDonBUS.findById(maHd);
            if (hd != null) {
                chiTietTableModel.setRowCount(0);
                for (ChiTietHoaDon ct : hd.getChiTietList()) {
                    chiTietTableModel.addRow(new Object[]{
                            ct.getMaSp(),
                            ct.getTenSp(),
                            ct.getSoLuong(),
                            ct.getDonGia(),
                            ct.getThanhTien()
                    });
                }
            }
        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi tải chi tiết: " + e.getMessage());
        }
    }

    private void addChiTiet() {
        SanPham sp = (SanPham) cbSanPham.getSelectedItem();
        if (sp == null) {
            MessageUtil.showWarning(this, "Vui lòng chọn sản phẩm!");
            return;
        }
        try {
            int soLuong = Integer.parseInt(txtSoLuong.getText().trim());
            if (soLuong <= 0) {
                MessageUtil.showWarning(this, "Số lượng phải lớn hơn 0!");
                return;
            }
            if (soLuong > sp.getSoLuong()) {
                MessageUtil.showWarning(this, "Số lượng vượt quá tồn kho!");
                return;
            }

            // Check if product already in list
            for (ChiTietHoaDon ct : chiTietList) {
                if (ct.getMaSp() == sp.getMaSp()) {
                    int newSoLuong = ct.getSoLuong() + soLuong;
                    if (newSoLuong > sp.getSoLuong()) {
                        MessageUtil.showWarning(this, "Số lượng vượt quá tồn kho!");
                        return;
                    }
                    ct.setSoLuong(newSoLuong);
                    updateChiTietTable();
                    txtSoLuong.setText("");
                    return;
                }
            }

            ChiTietHoaDon ct = new ChiTietHoaDon(
                    sp.getMaSp(),
                    sp.getTenSp(),
                    soLuong,
                    sp.getDonGia()
            );
            chiTietList.add(ct);
            updateChiTietTable();
            txtSoLuong.setText("");
        } catch (NumberFormatException e) {
            MessageUtil.showWarning(this, "Số lượng không hợp lệ!");
        }
    }

    private void removeChiTiet() {
        int row = chiTietTable.getSelectedRow();
        if (row >= 0) {
            chiTietList.remove(row);
            updateChiTietTable();
        } else {
            MessageUtil.showWarning(this, "Vui lòng chọn sản phẩm cần xóa!");
        }
    }

    private void updateChiTietTable() {
        chiTietTableModel.setRowCount(0);
        for (ChiTietHoaDon ct : chiTietList) {
            chiTietTableModel.addRow(new Object[]{
                    ct.getMaSp(),
                    ct.getTenSp(),
                    ct.getSoLuong(),
                    ct.getDonGia(),
                    ct.getThanhTien()
            });
        }
    }

    private void createHoaDon() {
        KhachHang kh = (KhachHang) cbKhachHang.getSelectedItem();
        if (kh == null) {
            MessageUtil.showWarning(this, "Vui lòng chọn khách hàng!");
            return;
        }
        if (chiTietList.isEmpty()) {
            MessageUtil.showWarning(this, "Hóa đơn chưa có sản phẩm nào!");
            return;
        }

        HoaDon hd = new HoaDon();
        hd.setNgayLap(Date.valueOf(LocalDate.now()));
        hd.setMaKh(kh.getMaKh());
        hd.setTenKh(kh.getTenKh());

        try {
            int maHd = hoaDonBUS.createHoaDon(hd, new ArrayList<>(chiTietList));
            if (maHd > 0) {
                MessageUtil.showInfo(this, "Tạo hóa đơn thành công! Mã HD: " + maHd);
                chiTietList.clear();
                updateChiTietTable();
                loadData();
                loadSanPham();
            }
        } catch (Exception e) {
            MessageUtil.showError(this, "Lỗi tạo hóa đơn: " + e.getMessage());
        }
    }

    private void deleteHoaDon() {
        if (selectedId == 0) {
            MessageUtil.showWarning(this, "Vui lòng chọn hóa đơn cần xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa hóa đơn này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (hoaDonBUS.deleteHoaDon(selectedId)) {
                    MessageUtil.showInfo(this, "Xóa hóa đơn thành công!");
                    selectedId = 0;
                    chiTietTableModel.setRowCount(0);
                    loadData();
                    loadSanPham();
                }
            } catch (SQLException e) {
                MessageUtil.showError(this, "Không thể xóa hóa đơn: " + e.getMessage());
            }
        }
    }

    private void exportHoaDon(int maHd) {
        if (maHd == 0) {
            MessageUtil.showWarning(this, "Vui lòng chọn hóa đơn cần xuất!");
            return;
        }
        try {
            HoaDon hd = hoaDonBUS.findById(maHd);
            if (hd == null) {
                MessageUtil.showError(this, "Không tìm thấy hóa đơn!");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("========================================\n");
            sb.append("          HÓA ĐƠN BÁN HÀNG            \n");
            sb.append("========================================\n");
            sb.append("Mã hóa đơn: ").append(hd.getMaHd()).append("\n");
            sb.append("Ngày lập: ").append(hd.getNgayLap()).append("\n");
            sb.append("Khách hàng: ").append(hd.getTenKh()).append("\n");
            sb.append("----------------------------------------\n");
            sb.append(String.format("%-5s %-20s %-10s %-15s %-15s\n",
                    "STT", "Tên sản phẩm", "Số lượng", "Đơn giá", "Thành tiền"));
            sb.append("----------------------------------------\n");

            int stt = 1;
            for (ChiTietHoaDon ct : hd.getChiTietList()) {
                sb.append(String.format("%-5d %-20s %-10d %-15.0f %-15.0f\n",
                        stt++,
                        ct.getTenSp(),
                        ct.getSoLuong(),
                        ct.getDonGia(),
                        ct.getThanhTien()
                ));
            }

            sb.append("----------------------------------------\n");
            sb.append(String.format("Tổng tiền: %,.0f VND\n", hd.getTongTien()));
            sb.append("========================================\n");

            String fileName = "HoaDon_" + maHd + ".txt";
            try (FileWriter fw = new FileWriter(fileName)) {
                fw.write(sb.toString());
            }

            MessageUtil.showInfo(this, "Xuất hóa đơn thành công!\nFile: " + fileName);
        } catch (IOException e) {
            MessageUtil.showError(this, "Lỗi ghi file: " + e.getMessage());
        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi đọc dữ liệu: " + e.getMessage());
        }
    }

    public void refreshTable() {
        loadData();
        loadSanPham();
        loadKhachHang();
    }
}