/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.gui;


import com.mycompany.smartproject.dao.BarangDAO;
import com.mycompany.smartproject.dao.TransaksiDAO;
import com.mycompany.smartproject.model.Barang;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel{
     private final BarangDAO barangDAO = BarangDAO.getInstance();
    private final TransaksiDAO transaksiDAO = TransaksiDAO.getInstance();

    private JLabel lblTotalBarang, lblTotalKritis, lblTotalTransaksi;
    private JPanel kritisListPanel;

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250));
        initComponents();
        refreshData();
    }

    private void initComponents() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        JLabel lblJudul = new JLabel("🏠  Dashboard");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblJudul.setForeground(new Color(52, 73, 94));

        JButton btnRefresh = new JButton("↺ Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setBackground(new Color(149, 165, 166));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false); btnRefresh.setBorderPainted(false);
        btnRefresh.setOpaque(true);
        btnRefresh.addActionListener(e -> refreshData());

        headerPanel.add(lblJudul, BorderLayout.WEST);
        headerPanel.add(btnRefresh, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Kartu statistik
        JPanel kartuPanel = new JPanel(new GridLayout(1, 3, 16, 0));
        kartuPanel.setBackground(new Color(245, 247, 250));
        kartuPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 12, 16));

        lblTotalBarang    = new JLabel("0", SwingConstants.CENTER);
        lblTotalKritis    = new JLabel("0", SwingConstants.CENTER);
        lblTotalTransaksi = new JLabel("0", SwingConstants.CENTER);

        kartuPanel.add(buildKartu("Total Barang",  lblTotalBarang,    new Color(41, 128, 185),  "📦"));
        kartuPanel.add(buildKartu("Stok Kritis",   lblTotalKritis,    new Color(231, 76, 60),   "⚠"));
        kartuPanel.add(buildKartu("Total Transaksi",lblTotalTransaksi, new Color(39, 174, 96),   "🔄"));
        add(kartuPanel, BorderLayout.CENTER);

        // Panel stok kritis
        JPanel kritisWrapper = new JPanel(new BorderLayout());
        kritisWrapper.setBackground(new Color(245, 247, 250));
        kritisWrapper.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));

        JLabel lblKritisJudul = new JLabel("⚠  Barang dengan Stok Kritis");
        lblKritisJudul.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblKritisJudul.setForeground(new Color(180, 0, 0));
        lblKritisJudul.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        kritisListPanel = new JPanel();
        kritisListPanel.setLayout(new BoxLayout(kritisListPanel, BoxLayout.Y_AXIS));
        kritisListPanel.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(kritisListPanel);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(231, 76, 60), 1));
        scroll.setPreferredSize(new Dimension(0, 200));

        kritisWrapper.add(lblKritisJudul, BorderLayout.NORTH);
        kritisWrapper.add(scroll, BorderLayout.CENTER);
        add(kritisWrapper, BorderLayout.SOUTH);
    }

    public void refreshData() {
        List<Barang> semua   = barangDAO.getAllBarang();
        List<Barang> kritis  = barangDAO.getStokKritis();
        int totalTransaksi   = transaksiDAO.getAllTransaksi().size();

        lblTotalBarang.setText(String.valueOf(semua.size()));
        lblTotalKritis.setText(String.valueOf(kritis.size()));
        lblTotalTransaksi.setText(String.valueOf(totalTransaksi));

        // Update daftar kritis
        kritisListPanel.removeAll();
        if (kritis.isEmpty()) {
            JLabel lbl = new JLabel("  ✅ Tidak ada barang dengan stok kritis");
            lbl.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            lbl.setForeground(new Color(39, 174, 96));
            lbl.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            kritisListPanel.add(lbl);
        } else {
            for (Barang b : kritis) {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
                row.setBackground(new Color(255, 245, 245));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
                row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 220, 220)));

                JLabel lblNama = new JLabel("⚠ " + b.getNama());
                lblNama.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lblNama.setForeground(new Color(150, 0, 0));

                JLabel lblStok = new JLabel("[" + b.getKategori() + "]  Stok: "
                        + b.getStok() + " / min " + b.getStokMinimum() + " " + b.getSatuan());
                lblStok.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lblStok.setForeground(new Color(100, 0, 0));

                row.add(lblNama);
                row.add(lblStok);
                kritisListPanel.add(row);
            }
        }
        kritisListPanel.revalidate();
        kritisListPanel.repaint();
    }

    private JPanel buildKartu(String judul, JLabel lblNilai, Color warna, String ikon) {
        JPanel kartu = new JPanel(new BorderLayout(0, 6));
        kartu.setBackground(warna);
        kartu.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblIkon = new JLabel(ikon + "  " + judul, SwingConstants.LEFT);
        lblIkon.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblIkon.setForeground(new Color(255, 255, 255, 200));

        lblNilai.setFont(new Font("Segoe UI", Font.BOLD, 40));
        lblNilai.setForeground(Color.WHITE);

        kartu.add(lblIkon,  BorderLayout.NORTH);
        kartu.add(lblNilai, BorderLayout.CENTER);
        return kartu;
    }
}
