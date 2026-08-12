package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.bus.SanPhamBUS;
import vn.edu.eaut.lab5.model.SanPham;
import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class SanPhamPanel extends JPanel {
    private SanPhamBUS sanPhamBUS = new SanPhamBUS();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch, txtTen, txtDonGia, txtSoLuong;
    private JButton btnAdd, btnEdit, btnDelete, btnSearch, btnClear;
    private int selectedId = 0;

    public SanPhamPanel() {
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
        String[] columns = {"Mã SP", "Tên sản phẩm", "Đơn giá", "Số lượng"};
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
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Tên sản phẩm:"), gbc);
        gbc.gridx = 1;
        txtTen = new JTextField(20);
        formPanel.add(txtTen, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Đơn giá:"), gbc);
        gbc.gridx = 1;
        txtDonGia = new JTextField(20);
        formPanel.add(txtDonGia, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Số lượng:"), gbc);
        gbc.gridx = 1;
        txtSoLuong = new JTextField(20);
        formPanel.add(txtSoLuong, gbc);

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
                    txtDonGia.setText(tableModel.getValueAt(row, 2).toString());
                    txtSoLuong.setText(tableModel.getValueAt(row, 3).toString());
                }
            }
        });

        btnAdd.addActionListener(e -> addSanPham());
        btnEdit.addActionListener(e -> updateSanPham());
        btnDelete.addActionListener(e -> deleteSanPham());
        btnSearch.addActionListener(e -> searchSanPham());
        btnClear.addActionListener(e -> clearForm());
        txtSearch.addActionListener(e -> searchSanPham());
    }

    private void loadData() {
        try {
            List<SanPham> list = sanPhamBUS.findAll();
            tableModel.setRowCount(0);
            for (SanPham sp : list) {
                tableModel.addRow(new Object[]{
                        sp.getMaSp(),
                        sp.getTenSp(),
                        sp.getDonGia(),
                        sp.getSoLuong()
                });
            }
        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void addSanPham() {
        try {
            SanPham sp = getFormData();
            if (sanPhamBUS.save(sp)) {
                MessageUtil.showInfo(this, "Thêm sản phẩm thành công!");
                clearForm();
                loadData();
            }
        } catch (Exception e) {
            MessageUtil.showError(this, e.getMessage());
        }
    }

    private void updateSanPham() {
        if (selectedId == 0) {
            MessageUtil.showWarning(this, "Vui lòng chọn sản phẩm cần sửa!");
            return;
        }
        try {
            SanPham sp = getFormData();
            sp.setMaSp(selectedId);
            if (sanPhamBUS.save(sp)) {
                MessageUtil.showInfo(this, "Cập nhật sản phẩm thành công!");
                clearForm();
                loadData();
            }
        } catch (Exception e) {
            MessageUtil.showError(this, e.getMessage());
        }
    }

    private void deleteSanPham() {
        if (selectedId == 0) {
            MessageUtil.showWarning(this, "Vui lòng chọn sản phẩm cần xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa sản phẩm này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (sanPhamBUS.delete(selectedId)) {
                    MessageUtil.showInfo(this, "Xóa sản phẩm thành công!");
                    clearForm();
                    loadData();
                }
            } catch (SQLException e) {
                MessageUtil.showError(this, "Không thể xóa sản phẩm: " + e.getMessage());
            }
        }
    }

    private void searchSanPham() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            loadData();
            return;
        }
        try {
            List<SanPham> list = sanPhamBUS.searchByName(keyword);
            tableModel.setRowCount(0);
            for (SanPham sp : list) {
                tableModel.addRow(new Object[]{
                        sp.getMaSp(),
                        sp.getTenSp(),
                        sp.getDonGia(),
                        sp.getSoLuong()
                });
            }
        } catch (SQLException e) {
            MessageUtil.showError(this, "Lỗi tìm kiếm: " + e.getMessage());
        }
    }

    private SanPham getFormData() {
        String ten = txtTen.getText().trim();
        if (ten.isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        BigDecimal donGia;
        try {
            donGia = new BigDecimal(txtDonGia.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Đơn giá không hợp lệ");
        }
        int soLuong;
        try {
            soLuong = Integer.parseInt(txtSoLuong.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Số lượng không hợp lệ");
        }
        return new SanPham(0, ten, donGia, soLuong);
    }

    private void clearForm() {
        selectedId = 0;
        txtTen.setText("");
        txtDonGia.setText("");
        txtSoLuong.setText("");
        txtSearch.setText("");
        table.clearSelection();
        loadData();
    }

    public void refreshTable() {
        loadData();
    }
}