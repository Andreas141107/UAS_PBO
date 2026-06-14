/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.gui;

import com.mycompany.smartproject.dao.BarangDAO;
import com.mycompany.smartproject.dao.TransaksiDAO;
import com.mycompany.smartproject.model.Barang;
import com.mycompany.smartproject.model.Transaksi;
import com.mycompany.smartproject.util.BarangTableModel;
import com.mycompany.smartproject.util.StokKritisRenderer;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
public class InventoryPanel extends JPanel {
      private JTextField txtCari;
    private JComboBox<String> cmbKategori;
    private JTable tblBarang;
    private BarangTableModel tableModel;
    private JLabel lblStatus;
    private JButton btnTambah, btnEdit, btnHapus, btnTransaksi, btnRefresh;

    private final BarangDAO barangDAO = BarangDAO.getInstance();
    private final TransaksiDAO transaksiDAO = TransaksiDAO.getInstance();

    public InventoryPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(245, 247, 250));
        initComponents();
        refreshTable();
    }

    private void initComponents() {
        // ── TOP: Header + Search + Filter ──────────────────────────────────
        JPanel topPanel = new JPanel(new BorderLayout(10, 8));
        topPanel.setBackground(new Color(245, 247, 250));
        topPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        // Judul
        JLabel lblJudul = new JLabel("📦  Smart Inventory Management");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblJudul.setForeground(new Color(41, 128, 185));
        topPanel.add(lblJudul, BorderLayout.NORTH);

        // Baris search & filter
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        searchPanel.setBackground(new Color(245, 247, 250));

        JLabel lblCari = new JLabel("🔍 Cari:");
        lblCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        txtCari = new JTextField(20);
        txtCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(174, 214, 241), 2, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        txtCari.setToolTipText("Ketik nama barang untuk mencari...");

        JLabel lblFilter = new JLabel("  Kategori:");
        lblFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        cmbKategori = new JComboBox<>();
        cmbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbKategori.setPreferredSize(new Dimension(130, 30));
        refreshKategoriCombo();

        searchPanel.add(lblCari);
        searchPanel.add(txtCari);
        searchPanel.add(lblFilter);
        searchPanel.add(cmbKategori);

        topPanel.add(searchPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // ── CENTER: Tabel ─────────────────────────────────────────────────
        tableModel = new BarangTableModel(barangDAO.getAllBarang());
        tblBarang  = new JTable(tableModel);
        tblBarang.setRowHeight(28);
        tblBarang.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblBarang.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblBarang.getTableHeader().setBackground(new Color(41, 128, 185));
        tblBarang.getTableHeader().setForeground(Color.black);
        tblBarang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBarang.setShowGrid(true);
        tblBarang.setGridColor(new Color(220, 230, 240));
        tblBarang.setFillsViewportHeight(true);

        // Renderer stok kritis
        StokKritisRenderer renderer = new StokKritisRenderer(tableModel);
        for (int i = 0; i < tblBarang.getColumnCount(); i++) {
            tblBarang.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        // Sorter
        TableRowSorter<BarangTableModel> sorter = new TableRowSorter<>(tableModel);
        tblBarang.setRowSorter(sorter);

        // Lebar kolom
        int[] widths = {40, 180, 90, 55, 80, 120, 65, 85};
        for (int i = 0; i < widths.length; i++) {
            tblBarang.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(tblBarang);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        add(scrollPane, BorderLayout.CENTER);

        // ── BOTTOM: Tombol Aksi + Status Bar ──────────────────────────────
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 247, 250));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 16, 12, 16));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(new Color(245, 247, 250));

        btnTambah    = createButton("➕ Tambah",    new Color(41, 128, 185),  Color.WHITE);
        btnEdit      = createButton("✏ Edit",       new Color(243, 156, 18),  Color.WHITE);
        btnHapus     = createButton("🗑 Hapus",     new Color(231, 76, 60),   Color.WHITE);
        btnTransaksi = createButton("🔄 Transaksi", new Color(39, 174, 96),   Color.WHITE);
        btnRefresh   = createButton("↺ Refresh",    new Color(149, 165, 166), Color.WHITE);

        btnPanel.add(btnTambah);
        btnPanel.add(btnEdit);
        btnPanel.add(btnHapus);
        btnPanel.add(Box.createHorizontalStrut(10));
        btnPanel.add(btnTransaksi);
        btnPanel.add(btnRefresh);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setForeground(new Color(127, 140, 141));

        // Legend
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        legendPanel.setBackground(new Color(245, 247, 250));
        JLabel lblKritis = new JLabel("⬛ Stok Kritis");
        lblKritis.setOpaque(true); lblKritis.setBackground(new Color(255, 200, 200));
        lblKritis.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblKritis.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        legendPanel.add(lblKritis);

        bottomPanel.add(btnPanel, BorderLayout.WEST);
        bottomPanel.add(legendPanel, BorderLayout.EAST);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusRow.setBackground(new Color(245, 247, 250));
        statusRow.add(lblStatus);

        JPanel southWrap = new JPanel(new BorderLayout());
        southWrap.setBackground(new Color(245, 247, 250));
        southWrap.add(bottomPanel, BorderLayout.NORTH);
        southWrap.add(statusRow,   BorderLayout.SOUTH);
        add(southWrap, BorderLayout.SOUTH);

        // ── Event Listeners ───────────────────────────────────────────────
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { doSearch(); }
            public void removeUpdate(DocumentEvent e)  { doSearch(); }
            public void changedUpdate(DocumentEvent e) { doSearch(); }
        });

        cmbKategori.addActionListener(e -> doSearch());

        btnTambah.addActionListener(e -> onTambah());
        btnEdit.addActionListener(e -> onEdit());
        btnHapus.addActionListener(e -> onHapus());
        btnTransaksi.addActionListener(e -> onTransaksi());
        btnRefresh.addActionListener(e -> { refreshTable(); setStatus("Data di-refresh."); });

        tblBarang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) onEdit();
            }
        });
    }

    // ── Aksi ──────────────────────────────────────────────────────────────

    private void onTambah() {
        BarangDialog dlg = new BarangDialog(getParentFrame(), null);
        dlg.setVisible(true);
        Barang result = dlg.getResult();
        if (result != null) {
            barangDAO.tambahBarang(result);
            refreshKategoriCombo();
            refreshTable();
            setStatus("Barang \"" + result.getNama() + "\" berhasil ditambahkan.");
        }
    }

    private void onEdit() {
        Barang selected = getSelectedBarang();
        if (selected == null) { showInfo("Pilih barang yang ingin diedit."); return; }
        BarangDialog dlg = new BarangDialog(getParentFrame(), selected);
        dlg.setVisible(true);
        Barang result = dlg.getResult();
        if (result != null) {
            barangDAO.updateBarang(result);
            refreshKategoriCombo();
            refreshTable();
            setStatus("Barang \"" + result.getNama() + "\" berhasil diupdate.");
        }
    }

    private void onHapus() {
        Barang selected = getSelectedBarang();
        if (selected == null) { showInfo("Pilih barang yang ingin dihapus."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus barang \"" + selected.getNama() + "\"?\nTindakan ini tidak bisa dibatalkan.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            barangDAO.hapusBarang(selected.getId());
            refreshKategoriCombo();
            refreshTable();
            setStatus("Barang \"" + selected.getNama() + "\" dihapus.");
        }
    }

    private void onTransaksi() {
        Barang selected = getSelectedBarang();
        if (selected == null) { showInfo("Pilih barang untuk melakukan transaksi."); return; }

        TransaksiDialog dlg = new TransaksiDialog(getParentFrame(), selected);
        dlg.setVisible(true);

        if (dlg.isConfirmed()) {
            Transaksi.JenisTransaksi jenis = dlg.getJenis();
            int jumlah = dlg.getJumlah();

            if (jenis == Transaksi.JenisTransaksi.MASUK) {
                selected.tambahStok(jumlah);
            } else {
                if (!selected.kurangiStok(jumlah)) {
                    JOptionPane.showMessageDialog(this, "Stok tidak cukup!", "Gagal",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            barangDAO.updateBarang(selected);

            Transaksi t = new Transaksi(0, selected.getId(), selected.getNama(),
                    jenis, jumlah, dlg.getKeterangan());
            transaksiDAO.tambahTransaksi(t);

            refreshTable();

            String jenisStr = jenis == Transaksi.JenisTransaksi.MASUK ? "masuk" : "keluar";
            setStatus("Stok " + jenisStr + " " + jumlah + " " + selected.getSatuan()
                    + " untuk \"" + selected.getNama() + "\" berhasil dicatat.");

            // Alert kritis
            if (selected.isStokKritis()) {
                JOptionPane.showMessageDialog(this,
                        "⚠  PERINGATAN STOK KRITIS!\n\n"
                        + "Barang: " + selected.getNama() + "\n"
                        + "Stok saat ini: " + selected.getStok() + " " + selected.getSatuan() + "\n"
                        + "Stok minimum: " + selected.getStokMinimum() + " " + selected.getSatuan()
                        + "\n\nSegera lakukan pengadaan barang!",
                        "⚠ Stok Kritis", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────

    private void doSearch() {
        String keyword = txtCari.getText();
        String kategori = (String) cmbKategori.getSelectedItem();
        List<Barang> hasil = barangDAO.cariDanFilter(keyword, kategori);
        tableModel.setData(hasil);
        long kritis = hasil.stream().filter(Barang::isStokKritis).count();
        lblStatus.setText("Menampilkan " + hasil.size() + " barang"
                + (kritis > 0 ? "  |  ⚠ " + kritis + " stok kritis" : ""));
    }

    public void refreshTable() {
        List<Barang> data = barangDAO.cariDanFilter(
                txtCari.getText(),
                (String) cmbKategori.getSelectedItem());
        tableModel.setData(data);
        long kritis = barangDAO.getStokKritis().size();
        lblStatus.setText("Total " + barangDAO.getAllBarang().size() + " barang"
                + (kritis > 0 ? "  |  ⚠ " + kritis + " stok kritis" : ""));
    }

    private void refreshKategoriCombo() {
        String selected = (String) cmbKategori.getSelectedItem();
        cmbKategori.removeAllItems();
        barangDAO.getKategoriList().forEach(cmbKategori::addItem);
        if (selected != null) cmbKategori.setSelectedItem(selected);
    }

    private Barang getSelectedBarang() {
        int viewRow = tblBarang.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = tblBarang.convertRowIndexToModel(viewRow);
        return tableModel.getBarangAt(modelRow);
    }

    private Frame getParentFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    private void setStatus(String msg) { lblStatus.setText(msg); }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 32));
        return btn;
    }
}
