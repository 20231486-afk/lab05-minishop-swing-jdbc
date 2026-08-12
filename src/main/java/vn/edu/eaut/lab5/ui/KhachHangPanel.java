package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.bus.KhachHangBUS;
import vn.edu.eaut.lab5.model.KhachHang;
import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class KhachHangPanel extends JPanel {
    private KhachHangBUS khachHangBUS = new KhachHangBUS();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch, txtTen, txtSDT, txtDiaChi;
    private JButton btnAdd, btnEdit, btnDelete, btnSearch, btnClear;
    private int selectedId = 0;

    public KhachHangPanel() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Tìm kiếm:"));
        txtSearch = new JTextField(20);
        searchPanel.add(txtSearch);
        btnSearch = new JButton("Tìm");
        searchPanel.add(btnSearch);
        add(searchPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Mã KH", "Tên khách hàng", "SĐT", "Địa chỉ"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Tên khách hàng:"), gbc);
        gbc.gridx = 1;
        txtTen = new JTextField(20);
        formPanel.add(txtTen, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Số điện thoại:"), gbc);
        gbc.gridx = 1;
        txtSDT = new JTextField(20);
        formPanel.add(txtSDT, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Địa chỉ:"), gbc);
        gbc.gridx = 1;
        txtDiaChi = new JTextField(20);
        formPanel.add(txtDiaChi, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnAdd = new JButton("Thêm");
        btnEdit = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        btnClear = new JButton("Làm mới");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.SOUTH);

        // Events
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectedId = (int) tableModel.getValueAt(row, 0);
                    txtTen.setText((String) tableModel.getValueAt(row, 1));
                    txtSDT.setText((String) tableModel.getValueAt(row, 2));
                    txtDiaChi.setText((String) tableModel.getValueAt(row, 3));
                }
            }
        });

        btnAdd.addActionListener(e -> addKhachHang());
        btnEdit.addActionListener(e -> updateKhachHang());
        btnDelete.addActionListener(e -> deleteKhachHang());
        btnSearch.addActionListener(e -> searchKhachHang());
        btnClear.addActionListener(e -> clearForm());
        txtSearch.addActionListener(e -> searchKhachHang());
    }

    private void loadData() {
        try {
            List<KhachHang> list = khachHangBUS.findAll();
            tableModel.setRowCount(0);
            for (KhachHang kh : list) {
                tableModel.addRow(new Object[]{
                        kh.getMaKh(),
                        kh.getTenKh(),
                        kh.getSdt(),
                        kh.getDiaChi()
                });
            }
        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void addKhachHang() {
        try {
            KhachHang kh = getFormData();
            if (khachHangBUS.save(kh)) {
                MessageUtil.showInfo(this, "Thêm khách hàng thành công!");
                clearForm();
                loadData();
            }
        } catch (Exception e) {
            MessageUtil.showError(this, e.getMessage());
        }
    }

    private void updateKhachHang() {
        if (selectedId == 0) {
            MessageUtil.showWarning(this, "Vui lòng chọn khách hàng cần sửa!");
            return;
        }
        try {
            KhachHang kh = getFormData();
            kh.setMaKh(selectedId);
            if (khachHangBUS.save(kh)) {
                MessageUtil.showInfo(this, "Cập nhật khách hàng thành công!");
                clearForm();
                loadData();
            }
        } catch (Exception e) {
            MessageUtil.showError(this, e.getMessage());
        }
    }

    private void deleteKhachHang() {
        if (selectedId == 0) {
            MessageUtil.showWarning(this, "Vui lòng chọn khách hàng cần xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa khách hàng này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (khachHangBUS.delete(selectedId)) {
                    MessageUtil.showInfo(this, "Xóa khách hàng thành công!");
                    clearForm();
                    loadData();
                }
            } catch (SQLException e) {
                MessageUtil.showError(this, "Không thể xóa khách hàng: " + e.getMessage());
            }
        }
    }

    private void searchKhachHang() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }
        try {
            List<KhachHang> list = khachHangBUS.searchByName(keyword);
            tableModel.setRowCount(0);
            for (KhachHang kh : list) {
                tableModel.addRow(new Object[]{
                        kh.getMaKh(),
                        kh.getTenKh(),
                        kh.getSdt(),
                        kh.getDiaChi()
                });
            }
        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi tìm kiếm: " + e.getMessage());
        }
    }

    private KhachHang getFormData() {
        String ten = txtTen.getText().trim();
        if (ten.isEmpty()) {
            throw new IllegalArgumentException("Tên khách hàng không được để trống");
        }
        String sdt = txtSDT.getText().trim();
        if (sdt.isEmpty()) {
            throw new IllegalArgumentException("Số điện thoại không được để trống");
        }
        if (!sdt.matches("\\d{10}")) {
            throw new IllegalArgumentException("Số điện thoại phải có 10 chữ số");
        }
        String diaChi = txtDiaChi.getText().trim();
        return new KhachHang(0, ten, sdt, diaChi);
    }

    private void clearForm() {
        selectedId = 0;
        txtTen.setText("");
        txtSDT.setText("");
        txtDiaChi.setText("");
        txtSearch.setText("");
        table.clearSelection();
        loadData();
    }

    public void refreshTable() {
        loadData();
    }
}