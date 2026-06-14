/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.gui;

/**
 *
 * @author Andreas
 */
import com.mycompany.smartproject.model.*;
import javax.swing.*;
import java.awt.*;

public class BarangDialog extends JDialog{
    private JTextField txtNama, txtStok, txtStokMin, txtHarga, txtSatuan;
    private JTextField txtExtra1, txtExtra2; // field dinamis sesuai kategori
    private JComboBox<String> cmbKategori;
    private JLabel lblExtra1, lblExtra2;
    private JButton btnSimpan, btnBatal;

    private Barang result = null;
    private Barang editTarget = null;

    private static final String[] KATEGORI = {"Elektronik", "ATK", "Umum"};

    public BarangDialog(Frame parent, Barang barangEdit) {
        super(parent, barangEdit == null ? "Tambah Barang Baru" : "Edit Barang", true);
        this.editTarget = barangEdit;
        initComponents();
        if (barangEdit != null) populateFields(barangEdit);
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 247, 250));

        // Header
        JLabel lblHeader = new JLabel(editTarget == null ? "  Tambah Barang Baru" : "  Edit Barang",
                SwingConstants.LEFT);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setOpaque(true);
        lblHeader.setBackground(new Color(41, 128, 185));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        add(lblHeader, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        txtNama    = new JTextField(22);
        txtStok    = new JTextField(22);
        txtStokMin = new JTextField(22);
        txtHarga   = new JTextField(22);
        txtSatuan  = new JTextField(22);
        txtExtra1  = new JTextField(22);
        txtExtra2  = new JTextField(22);
        cmbKategori = new JComboBox<>(KATEGORI);

        styleTextField(txtNama); styleTextField(txtStok); styleTextField(txtStokMin);
        styleTextField(txtHarga); styleTextField(txtSatuan);
        styleTextField(txtExtra1); styleTextField(txtExtra2);

        lblExtra1 = new JLabel("Merek:");
        lblExtra2 = new JLabel("Spesifikasi:");

        addRow(formPanel, gbc, 0, "Nama Barang:", txtNama);
        addRow(formPanel, gbc, 1, "Kategori:", cmbKategori);
        addRow(formPanel, gbc, 2, "Stok Awal:", txtStok);
        addRow(formPanel, gbc, 3, "Stok Minimum:", txtStokMin);
        addRow(formPanel, gbc, 4, "Harga (Rp):", txtHarga);
        addRow(formPanel, gbc, 5, "Satuan:", txtSatuan);

        gbc.gridx = 0; gbc.gridy = 6; formPanel.add(lblExtra1, gbc);
        gbc.gridx = 1; formPanel.add(txtExtra1, gbc);
        gbc.gridx = 0; gbc.gridy = 7; formPanel.add(lblExtra2, gbc);
        gbc.gridx = 1; formPanel.add(txtExtra2, gbc);

        cmbKategori.addActionListener(e -> updateExtraFields());
        updateExtraFields();

        add(formPanel, BorderLayout.CENTER);

        // Tombol
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(245, 247, 250));

        btnSimpan = new JButton("💾 Simpan");
        btnBatal  = new JButton("✖ Batal");
        styleButton(btnSimpan, new Color(41, 128, 185), Color.WHITE);
        styleButton(btnBatal, new Color(189, 195, 199), Color.DARK_GRAY);

        btnSimpan.addActionListener(e -> onSimpan());
        btnBatal.addActionListener(e -> dispose());

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void updateExtraFields() {
        String kat = (String) cmbKategori.getSelectedItem();
        if ("Elektronik".equals(kat)) {
            lblExtra1.setText("Merek:");      txtExtra1.setVisible(true);
            lblExtra2.setText("Spesifikasi:"); txtExtra2.setVisible(true);
        } else if ("ATK".equals(kat)) {
            lblExtra1.setText("Jenis ATK:");  txtExtra1.setVisible(true);
            lblExtra2.setText("");             txtExtra2.setVisible(false);
        } else {
            lblExtra1.setText("Deskripsi:");  txtExtra1.setVisible(true);
            lblExtra2.setText("");             txtExtra2.setVisible(false);
        }
    }

    private void populateFields(Barang b) {
        txtNama.setText(b.getNama());
        txtStok.setText(String.valueOf(b.getStok()));
        txtStokMin.setText(String.valueOf(b.getStokMinimum()));
        txtHarga.setText(String.valueOf((long) b.getHarga()));
        txtSatuan.setText(b.getSatuan());

        // Set kategori
        for (int i = 0; i < KATEGORI.length; i++) {
            if (KATEGORI[i].equals(b.getKategori())) {
                cmbKategori.setSelectedIndex(i);
                break;
            }
        }
        updateExtraFields();

        if (b instanceof BarangElektronik) {
            txtExtra1.setText(((BarangElektronik) b).getMerek());
            txtExtra2.setText(((BarangElektronik) b).getSpesifikasi());
        } else if (b instanceof BarangATK) {
            txtExtra1.setText(((BarangATK) b).getJenis());
        } else if (b instanceof BarangUmum) {
            txtExtra1.setText(((BarangUmum) b).getDeskripsi());
        }
    }

    private void onSimpan() {
        try {
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) { showError("Nama barang harus diisi!"); return; }
            int stok    = Integer.parseInt(txtStok.getText().trim());
            int stokMin = Integer.parseInt(txtStokMin.getText().trim());
            double harga = Double.parseDouble(txtHarga.getText().trim());
            String satuan = txtSatuan.getText().trim();
            if (satuan.isEmpty()) satuan = "Unit";
            String kat = (String) cmbKategori.getSelectedItem();
            int id = editTarget != null ? editTarget.getId() : 0;

            if ("Elektronik".equals(kat)) {
                result = new BarangElektronik(id, nama, stok, stokMin, harga, satuan,
                        txtExtra1.getText().trim(), txtExtra2.getText().trim());
            } else if ("ATK".equals(kat)) {
                result = new BarangATK(id, nama, stok, stokMin, harga, satuan,
                        txtExtra1.getText().trim());
            } else {
                result = new BarangUmum(id, nama, stok, stokMin, harga, satuan,
                        txtExtra1.getText().trim());
            }
            dispose();
        } catch (NumberFormatException ex) {
            showError("Stok dan harga harus berupa angka!");
        }
    }

    public Barang getResult() { return result; }

    // Helper styling
    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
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
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 34));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validasi", JOptionPane.WARNING_MESSAGE);
    }
}
