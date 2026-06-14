/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.gui;

/**
 *
 * @author Andreas
 */


import com.mycompany.smartproject.dao.TransaksiDAO;
import com.mycompany.smartproject.model.Transaksi;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel untuk menampilkan riwayat transaksi stok masuk & keluar
 */
public class TransaksiPanel extends JPanel {

    private JTable tblTransaksi;
    private DefaultTableModel tableModel;
    private final TransaksiDAO transaksiDAO = TransaksiDAO.getInstance();

    public TransaksiPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(245, 247, 250));
        initComponents();
        refreshTable();
    }

    private void initComponents() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        JLabel lblJudul = new JLabel("🔄  Riwayat Transaksi Stok");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblJudul.setForeground(new Color(39, 174, 96));
        headerPanel.add(lblJudul, BorderLayout.WEST);

        JButton btnRefresh = new JButton("↺ Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setBackground(new Color(149, 165, 166));
        btnRefresh.setForeground(Color.black);
        btnRefresh.setFocusPainted(false); btnRefresh.setBorderPainted(false);
        btnRefresh.setOpaque(true);
        btnRefresh.addActionListener(e -> refreshTable());
        headerPanel.add(btnRefresh, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Tabel
        String[] cols = {"No", "Waktu", "Nama Barang", "Jenis", "Jumlah", "Keterangan"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTransaksi = new JTable(tableModel);
        tblTransaksi.setRowHeight(28);
        tblTransaksi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblTransaksi.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblTransaksi.getTableHeader().setBackground(new Color(39, 174, 96));
        tblTransaksi.getTableHeader().setForeground(Color.black);
        tblTransaksi.setShowGrid(true);
        tblTransaksi.setGridColor(new Color(220, 230, 240));
        tblTransaksi.setFillsViewportHeight(true);

        // Renderer warna MASUK/KELUAR
        tblTransaksi.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    String v = value != null ? value.toString() : "";
                    if (v.equals("MASUK")) {
                        c.setBackground(new Color(212, 239, 223));
                        c.setForeground(new Color(30, 130, 76));
                    } else {
                        c.setBackground(new Color(250, 219, 216));
                        c.setForeground(new Color(169, 50, 38));
                    }
                    setFont(getFont().deriveFont(Font.BOLD));
                    setHorizontalAlignment(CENTER);
                }
                return c;
            }
        });

        // Lebar kolom
        int[] widths = {40, 140, 180, 80, 60, 220};
        for (int i = 0; i < widths.length; i++) {
            tblTransaksi.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(tblTransaksi);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        add(scroll, BorderLayout.CENTER);
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Transaksi> list = transaksiDAO.getAllTransaksi();
        int no = 1;
        for (Transaksi t : list) {
            tableModel.addRow(new Object[]{
                no++,
                t.getWaktuFormatted(),
                t.getNamaBarang(),
                t.getJenisString(),
                t.getJumlah(),
                t.getKeterangan()
            });
        }
    }
}

