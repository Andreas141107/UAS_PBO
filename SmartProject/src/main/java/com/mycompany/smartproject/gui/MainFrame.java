/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.gui;



import com.mycompany.smartproject.util.DatabaseConnection;
import com.mycompany.smartproject.util.Session;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;
    private InventoryPanel inventoryPanel;
    private TransaksiPanel transaksiPanel;

    public MainFrame() {
        super("Smart Inventory Management - Gudang Digital");
        initComponents();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) { onClose(); }
        });
        setSize(1050, 700);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initComponents() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        dashboardPanel = new DashboardPanel();
        inventoryPanel = new InventoryPanel();
        transaksiPanel = new TransaksiPanel();

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.addTab("🏠  Dashboard",  dashboardPanel);
        tabbedPane.addTab("📦  Inventori",  inventoryPanel);
        tabbedPane.addTab("🔄  Transaksi",  transaksiPanel);

        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 0) dashboardPanel.refreshData();
            if (idx == 2) transaksiPanel.refreshTable();
        });

        // ── Top bar (user info + actions) ───────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(52, 73, 94));
        topBar.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));

        JLabel lblUser = new JLabel("👤  " + Session.getInstance().getUser().getNamaLengkap()
                + "  [" + Session.getInstance().getUser().getRole().toUpperCase() + "]");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(174, 214, 241));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        btnPanel.setBackground(new Color(52, 73, 94));

        JButton btnLaporan = topBarButton("📋 Laporan", new Color(39, 174, 96));
        btnLaporan.addActionListener(e -> {
            LaporanTransaksiDialog dlg = new LaporanTransaksiDialog(this);
            dlg.setVisible(true);
        });

        JButton btnLogout = topBarButton("🔒 Logout", new Color(231, 76, 60));
        btnLogout.addActionListener(e -> onLogout());

        btnPanel.add(btnLaporan);
        btnPanel.add(btnLogout);

        topBar.add(lblUser, BorderLayout.WEST);
        topBar.add(btnPanel, BorderLayout.EAST);

        // ── Status bar bawah ────────────────────────────────────────────
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        statusBar.setBackground(new Color(44, 62, 80));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(30, 50, 70)));

        JLabel lblApp = new JLabel("Smart Inventory Management v2.0  |  MySQL (Laragon)");
        lblApp.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblApp.setForeground(new Color(189, 195, 199));

        JLabel lblOop = new JLabel("Konsep OOP: Inheritance | Encapsulation | Polymorphism");
        lblOop.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblOop.setForeground(new Color(127, 140, 141));

        statusBar.add(lblApp);
        statusBar.add(new JLabel("|") {{ setForeground(new Color(80, 100, 110)); }});
        statusBar.add(lblOop);

        setLayout(new BorderLayout());
        add(topBar,     BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(statusBar,  BorderLayout.SOUTH);
    }

    private void onLogout() {
        int opt = JOptionPane.showConfirmDialog(this,
                "Logout dari akun " + Session.getInstance().getUser().getUsername() + "?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            Session.getInstance().logout();
            dispose();
            // Tampilkan login lagi
            SwingUtilities.invokeLater(App::showLogin);
        }
    }

    private void onClose() {
        int opt = JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            DatabaseConnection.closeConnection();
            System.exit(0);
        }
    }

    private JButton topBarButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 26));
        return btn;
    }
}

