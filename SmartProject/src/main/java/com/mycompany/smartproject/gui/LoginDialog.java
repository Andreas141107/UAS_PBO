/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.gui;

import com.mycompany.smartproject.dao.userDAO;
import com.mycompany.smartproject.model.User;
import com.mycompany.smartproject.util.DatabaseConnection;
import com.mycompany.smartproject.util.Session;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
public class LoginDialog extends JDialog {
      private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnKeluar;
    private JLabel lblStatus;
    private boolean loginSuccess = false;

    public LoginDialog(Frame parent) {
        super(parent, "Login — Smart Inventory", true);
        initComponents();
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { onKeluar(); }
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 247, 250));

        // ── Header ──────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41, 128, 185));
        header.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel lblIcon = new JLabel("📦", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        JLabel lblTitle = new JLabel("Smart Inventory", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Silakan login untuk melanjutkan", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(200, 220, 240));

        JPanel titlePanel = new JPanel(new GridLayout(3, 1, 0, 4));
        titlePanel.setBackground(new Color(41, 128, 185));
        titlePanel.add(lblIcon);
        titlePanel.add(lblTitle);
        titlePanel.add(lblSub);

        header.add(titlePanel, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ── Form ────────────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(28, 36, 20, 36));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Use rname
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblU = new JLabel("Username");
        lblU.setFont(new Font("Segoe UI", Font.BOLD, 12));
        form.add(lblU, gbc);

        gbc.gridy = 1;
        txtUsername = new JTextField(22);
        styleField(txtUsername);
        form.add(txtUsername, gbc);

        // Password
        gbc.gridy = 2;
        JLabel lblP = new JLabel("Password");
        lblP.setFont(new Font("Segoe UI", Font.BOLD, 12));
        form.add(lblP, gbc);

        gbc.gridy = 3;
        txtPassword = new JPasswordField(22);
        styleField(txtPassword);
        form.add(txtPassword, gbc);

        // Show password toggle
        gbc.gridy = 4; gbc.gridwidth = 1;
        JCheckBox chkShow = new JCheckBox("Tampilkan password");
        chkShow.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        chkShow.setBackground(Color.WHITE);
        chkShow.addActionListener(e ->
            txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : '●'));
        form.add(chkShow, gbc);

        // Status label
        gbc.gridy = 5; gbc.gridwidth = 2;
        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(new Color(231, 76, 60));
        form.add(lblStatus, gbc);

        // Buttons
        gbc.gridy = 6; gbc.gridwidth = 2;
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setBackground(Color.WHITE);

        btnLogin  = createButton("🔐  Login",  new Color(41, 128, 185), Color.WHITE);
        btnKeluar = createButton("✖  Keluar", new Color(189, 195, 199), Color.DARK_GRAY);

        btnRow.add(btnLogin);
        btnRow.add(btnKeluar);
        form.add(btnRow, gbc);

        // Hint
        gbc.gridy = 7;
        JLabel hint = new JLabel("<html><center><font color='#aaa'>Default: admin / admin123</font></center></html>",
                SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        form.add(hint, gbc);

        add(form, BorderLayout.CENTER);

        // ── Events ──────────────────────────────────────────────────────
        btnLogin.addActionListener(e -> onLogin());
        btnKeluar.addActionListener(e -> onKeluar());

        // Enter key
        ActionListener enterAction = e -> onLogin();
        txtUsername.addActionListener(enterAction);
        txtPassword.addActionListener(enterAction);
    }

    private void onLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Username dan password harus diisi!");
            shake();
            return;
        }

        btnLogin.setEnabled(false);
        lblStatus.setText("Memeriksa...");
        lblStatus.setForeground(new Color(52, 152, 219));

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return userDAO.getInstance().login(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        Session.getInstance().setUser(user);
                        loginSuccess = true;
                        dispose();
                    } else {
                        lblStatus.setText("Username atau password salah!");
                        lblStatus.setForeground(new Color(231, 76, 60));
                        txtPassword.setText("");
                        shake();
                    }
                } catch (Exception ex) {
                    lblStatus.setText("Gagal konek database: " + ex.getCause().getMessage());
                    lblStatus.setForeground(new Color(231, 76, 60));
                } finally {
                    btnLogin.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void onKeluar() {
        int opt = JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            DatabaseConnection.closeConnection();
            System.exit(0);
        }
    }

    /** Animasi shake saat login gagal */
    private void shake() {
        Point loc = getLocation();
        Timer t = new Timer(30, null);
        final int[] count = {0};
        final int[] dx = {-8, 8, -6, 6, -4, 4, -2, 2, 0};
        t.addActionListener(e -> {
            if (count[0] < dx.length) {
                setLocation(loc.x + dx[count[0]], loc.y);
                count[0]++;
            } else {
                setLocation(loc);
                ((Timer) e.getSource()).stop();
            }
        });
        t.start();
    }

    public boolean isLoginSuccess() { return loginSuccess; }

    private void styleField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(174, 214, 241), 2, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        tf.setPreferredSize(new Dimension(280, 38));
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 38));
        return btn;
    }
}
