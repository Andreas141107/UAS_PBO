/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.gui;

/**
 *
 * @author Andreas
 */


import com.mycompany.smartproject.model.Barang;
import com.mycompany.smartproject.model.Transaksi;
import javax.swing.*;
import java.awt.*;

/**
 * Dialog untuk input transaksi Stok Masuk / Stok Keluar
 */
public class TransaksiDialog extends JDialog {

    private JLabel lblBarang;
    private JTextField txtJumlah, txtKeterangan;
    private JComboBox<String> cmbJenis;
    private JButton btnSimpan, btnBatal;

    private Transaksi.JenisTransaksi jenisResult = null;
    private int jumlahResult = 0;
    private String keteranganResult = "";
    private boolean confirmed = false;

    private final Barang barang;

    public TransaksiDialog(Frame parent, Barang barang) {
        super(parent, "Transaksi Stok", true);
        this.barang = barang;
        initComponents();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 247, 250));

        // Header
        JLabel lblHeader = new JLabel("  Transaksi Stok", SwingConstants.LEFT);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setOpaque(true);
        lblHeader.setBackground(new Color(39, 174, 96));
        lblHeader.setForeground(Color.black);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        add(lblHeader, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Info barang
        lblBarang = new JLabel("<html><b>" + barang.getNama() + "</b><br>"
                + "Kategori: " + barang.getKategori()
                + " | Stok saat ini: <font color='#2980b9'>" + barang.getStok()
                + " " + barang.getSatuan() + "</font></html>");
        lblBarang.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(new Color(236, 240, 241));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        infoPanel.add(lblBarang);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        form.add(infoPanel, gbc);
        gbc.gridwidth = 1;

        // Jenis transaksi
        cmbJenis = new JComboBox<>(new String[]{"MASUK (dari Supplier)", "KELUAR (ke Departemen)"});
        cmbJenis.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbJenis.setPreferredSize(new Dimension(230, 30));

        addRow(form, gbc, 1, "Jenis Transaksi:", cmbJenis);

        // Jumlah
        txtJumlah = new JTextField(22);
        styleTextField(txtJumlah);
        addRow(form, gbc, 2, "Jumlah:", txtJumlah);

        // Keterangan
        txtKeterangan = new JTextField(22);
        styleTextField(txtKeterangan);
        JLabel lblHintKet = new JLabel("(Nama supplier / nama departemen)");
        lblHintKet.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblHintKet.setForeground(Color.GRAY);

        addRow(form, gbc, 3, "Keterangan:", txtKeterangan);
        gbc.gridx = 1; gbc.gridy = 4;
        form.add(lblHintKet, gbc);

        // Update label hint sesuai jenis
        cmbJenis.addActionListener(e -> {
            boolean masuk = cmbJenis.getSelectedIndex() == 0;
            lblHintKet.setText(masuk ? "(Nama supplier)" : "(Nama departemen tujuan)");
        });

        add(form, BorderLayout.CENTER);

        // Tombol
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(245, 247, 250));

        btnSimpan = new JButton("✔ Proses");
        btnBatal  = new JButton("✖ Batal");
        styleButton(btnSimpan, new Color(39, 174, 96), Color.WHITE);
        styleButton(btnBatal,  new Color(189, 195, 199), Color.DARK_GRAY);

        btnSimpan.addActionListener(e -> onSimpan());
        btnBatal.addActionListener(e -> dispose());

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void onSimpan() {
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah <= 0) { showError("Jumlah harus lebih dari 0!"); return; }

            boolean masuk = cmbJenis.getSelectedIndex() == 0;

            if (!masuk && jumlah > barang.getStok()) {
                showError("Stok tidak cukup!\nStok tersedia: " + barang.getStok());
                return;
            }

            jenisResult     = masuk ? Transaksi.JenisTransaksi.MASUK : Transaksi.JenisTransaksi.KELUAR;
            jumlahResult    = jumlah;
            keteranganResult = txtKeterangan.getText().trim();
            if (keteranganResult.isEmpty()) keteranganResult = masuk ? "Supplier" : "Departemen";
            confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            showError("Jumlah harus berupa angka!");
        }
    }

    public boolean isConfirmed()              { return confirmed; }
    public Transaksi.JenisTransaksi getJenis(){ return jenisResult; }
    public int getJumlah()                    { return jumlahResult; }
    public String getKeterangan()             { return keteranganResult; }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row,
                        String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lbl, gbc);
        gbc.gridx = 1;
        panel.add(comp, gbc);
    }

    private void styleTextField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg); btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 34));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.WARNING_MESSAGE);
    }
}
