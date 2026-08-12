package vn.edu.eaut.lab5.ui;

import vn.edu.eaut.lab5.util.MessageUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnExit;

    public LoginFrame() {
        initComponents();
        setTitle("Đăng nhập - MiniShop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 102, 204));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(lblTitle, gbc);

        // Username
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(new JLabel("Tên đăng nhập:"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(20);
        add(txtUsername, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Mật khẩu:"), gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(20);
        add(txtPassword, gbc);

        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        btnLogin = new JButton("Đăng nhập");
        btnLogin.setBackground(new Color(0, 153, 0));
        btnLogin.setForeground(Color.WHITE);
        btnExit = new JButton("Thoát");
        btnExit.setBackground(new Color(204, 0, 0));
        btnExit.setForeground(Color.WHITE);
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnExit);
        add(buttonPanel, gbc);

        // Events
        btnLogin.addActionListener(e -> login());
        btnExit.addActionListener(e -> System.exit(0));
        txtUsername.addActionListener(e -> login());
        txtPassword.addActionListener(e -> login());
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            MessageUtil.showWarning(this, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        // Giả lập đăng nhập (sẽ kết nối CSDL sau)
        if ("admin".equals(username) && "123".equals(password)) {
            MessageUtil.showInfo(this, "Đăng nhập thành công!");
            openMainFrame();
        } else {
            MessageUtil.showError(this, "Tên đăng nhập hoặc mật khẩu không đúng!");
        }
    }

    private void openMainFrame() {
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
            dispose();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}