/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.gui;

import com.mycompany.smartproject.dao.TransaksiDAO;
import com.mycompany.smartproject.model.Transaksi;
import com.mycompany.smartproject.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
public class LaporanTransaksiDialog extends JDialog implements Printable {
     private JComboBox<String> cmbJenis;
    private JSpinner spnDariTgl, spnSampaiTgl;
    private JTable tblLaporan;
    private DefaultTableModel tableModel;
    private JLabel lblTotal, lblTotalMasuk, lblTotalKeluar;
    private List<Transaksi> dataTampil;

    private final TransaksiDAO transaksiDAO = TransaksiDAO.getInstance();

    public LaporanTransaksiDialog(Frame parent) {
        super(parent, "📋 Cetak Laporan Transaksi", true);
        initComponents();
        loadData();
        setSize(820, 620);
        setLocationRelativeTo(parent);
        setResizable(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(new Color(245, 247, 250));

        // ── Header ──────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(39, 174, 96));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblJudul = new JLabel("📋  Laporan Transaksi Stok");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblJudul.setForeground(Color.WHITE);
        header.add(lblJudul, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // ── Filter Bar ──────────────────────────────────────────────────
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 230, 240)));

        filterPanel.add(bold("Jenis:"));
        cmbJenis = new JComboBox<>(new String[]{"SEMUA", "MASUK", "KELUAR"});
        cmbJenis.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterPanel.add(cmbJenis);

        filterPanel.add(Box.createHorizontalStrut(10));
        filterPanel.add(bold("Dari:"));

        SpinnerDateModel mDari = new SpinnerDateModel();
        spnDariTgl = new JSpinner(mDari);
        JSpinner.DateEditor edDari = new JSpinner.DateEditor(spnDariTgl, "dd/MM/yyyy");
        spnDariTgl.setEditor(edDari);
        spnDariTgl.setPreferredSize(new Dimension(120, 28));
        // Default: awal bulan ini
        LocalDate awalBulan = LocalDate.now().withDayOfMonth(1);
        spnDariTgl.setValue(java.sql.Date.valueOf(awalBulan));
        filterPanel.add(spnDariTgl);

        filterPanel.add(bold("s/d:"));
        SpinnerDateModel mSampai = new SpinnerDateModel();
        spnSampaiTgl = new JSpinner(mSampai);
        JSpinner.DateEditor edSampai = new JSpinner.DateEditor(spnSampaiTgl, "dd/MM/yyyy");
        spnSampaiTgl.setEditor(edSampai);
        spnSampaiTgl.setPreferredSize(new Dimension(120, 28));
        spnSampaiTgl.setValue(java.sql.Date.valueOf(LocalDate.now()));
        filterPanel.add(spnSampaiTgl);

        JButton btnTampilkan = createBtn("🔍 Tampilkan", new Color(41, 128, 185), Color.WHITE);
        btnTampilkan.addActionListener(e -> loadData());
        filterPanel.add(btnTampilkan);

        JButton btnCetak = createBtn("🖨 Cetak / PDF", new Color(231, 76, 60), Color.WHITE);
        btnCetak.addActionListener(e -> cetakLaporan());
        filterPanel.add(btnCetak);

        add(filterPanel, BorderLayout.BEFORE_FIRST_LINE);

        // Gabungkan filter ke NORTH group
        JPanel northGroup = new JPanel(new BorderLayout());
        northGroup.add(header, BorderLayout.NORTH);
        northGroup.add(filterPanel, BorderLayout.SOUTH);
        add(northGroup, BorderLayout.NORTH);

        // ── Tabel ───────────────────────────────────────────────────────
        String[] cols = {"No", "Waktu", "Nama Barang", "Jenis", "Jumlah", "Keterangan"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLaporan = new JTable(tableModel);
        tblLaporan.setRowHeight(26);
        tblLaporan.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblLaporan.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblLaporan.getTableHeader().setBackground(new Color(39, 174, 96));
        tblLaporan.getTableHeader().setForeground(Color.WHITE);
        tblLaporan.setShowGrid(true);
        tblLaporan.setGridColor(new Color(220, 230, 240));
        tblLaporan.setFillsViewportHeight(true);

        // Renderer warna MASUK/KELUAR
        tblLaporan.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    String val = v != null ? v.toString() : "";
                    if ("MASUK".equals(val)) {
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

        // Alternating rows renderer
        DefaultTableCellRenderer altRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 252));
                return c;
            }
        };
        for (int i : new int[]{0, 1, 2, 4, 5}) {
            tblLaporan.getColumnModel().getColumn(i).setCellRenderer(altRenderer);
        }

        int[] widths = {40, 130, 180, 80, 60, 210};
        for (int i = 0; i < widths.length; i++)
            tblLaporan.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(tblLaporan);
        scroll.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));
        add(scroll, BorderLayout.CENTER);

        // ── Summary Bar ─────────────────────────────────────────────────
        JPanel sumPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        sumPanel.setBackground(new Color(236, 240, 241));
        sumPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 210, 220)));

        lblTotal      = sumLabel("Total: 0 transaksi");
        lblTotalMasuk = sumLabel("↑ Masuk: 0");
        lblTotalKeluar= sumLabel("↓ Keluar: 0");

        lblTotalMasuk.setForeground(new Color(30, 130, 76));
        lblTotalKeluar.setForeground(new Color(169, 50, 38));

        sumPanel.add(lblTotal);
        sumPanel.add(new JLabel("|"));
        sumPanel.add(lblTotalMasuk);
        sumPanel.add(new JLabel("|"));
        sumPanel.add(lblTotalKeluar);

        JButton btnTutup = createBtn("✖ Tutup", new Color(149, 165, 166), Color.WHITE);
        btnTutup.addActionListener(e -> dispose());

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(new Color(236, 240, 241));
        southPanel.add(sumPanel, BorderLayout.WEST);

        JPanel btnClose = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        btnClose.setBackground(new Color(236, 240, 241));
        btnClose.add(btnTutup);
        southPanel.add(btnClose, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);
    }

    private void loadData() {
        String jenis = (String) cmbJenis.getSelectedItem();
        java.util.Date d1 = (java.util.Date) spnDariTgl.getValue();
        java.util.Date d2 = (java.util.Date) spnSampaiTgl.getValue();

        LocalDateTime dari   = d1.toInstant().atZone(java.time.ZoneId.systemDefault())
                .toLocalDate().atStartOfDay();
        LocalDateTime sampai = d2.toInstant().atZone(java.time.ZoneId.systemDefault())
                .toLocalDate().atTime(23, 59, 59);

        dataTampil = transaksiDAO.getFiltered("SEMUA".equals(jenis) ? null : jenis, dari, sampai);

        tableModel.setRowCount(0);
        int no = 1;
        long totalMasuk = 0, totalKeluar = 0;
        for (Transaksi t : dataTampil) {
            tableModel.addRow(new Object[]{
                no++,
                t.getWaktuFormatted(),
                t.getNamaBarang(),
                t.getJenisString(),
                t.getJumlah(),
                t.getKeterangan()
            });
            if (t.getJenis() == Transaksi.JenisTransaksi.MASUK) totalMasuk += t.getJumlah();
            else totalKeluar += t.getJumlah();
        }

        lblTotal.setText("Total: " + dataTampil.size() + " transaksi");
        lblTotalMasuk.setText("↑ Masuk: " + totalMasuk);
        lblTotalKeluar.setText("↓ Keluar: " + totalKeluar);
    }

    // ── Cetak / Print ────────────────────────────────────────────────────

    private void cetakLaporan() {
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf  = job.defaultPage();
        pf.setOrientation(PageFormat.LANDSCAPE);
        job.setPrintable(this, pf);
        job.setJobName("Laporan Transaksi Inventori");

        if (job.printDialog()) {
            try { job.print(); }
            catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal mencetak: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        if (dataTampil == null || dataTampil.isEmpty()) return NO_SUCH_PAGE;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(pf.getImageableX(), pf.getImageableY());

        int pageW = (int) pf.getImageableWidth();
        int lineH = 18;
        int headerH = 90;
        int footerH = 30;
        int availH = (int) pf.getImageableHeight() - headerH - footerH;
        int rowsPerPage = availH / lineH;

        int totalPages = (int) Math.ceil((double) dataTampil.size() / rowsPerPage);
        if (pageIndex >= totalPages) return NO_SUCH_PAGE;

        // ── Kop / Header ─────────────────────────────────────────────
        g2.setColor(new Color(39, 174, 96));
        g2.fillRect(0, 0, pageW, 48);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        drawCenter(g2, "LAPORAN TRANSAKSI STOK — SMART INVENTORY MANAGEMENT", 30, pageW);

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        // Filter info
        java.util.Date d1 = (java.util.Date) spnDariTgl.getValue();
        java.util.Date d2 = (java.util.Date) spnSampaiTgl.getValue();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate dari   = d1.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate sampai = d2.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        g2.drawString("Periode  : " + dari.format(dtf) + "  s/d  " + sampai.format(dtf), 0, 62);
        g2.drawString("Jenis    : " + cmbJenis.getSelectedItem(), 0, 74);
        g2.drawString("Dicetak  : " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                + "   Oleh: " + Session.getInstance().getUser().getNamaLengkap(), 0, 86);

        // Garis pemisah
        g2.setColor(new Color(39, 174, 96));
        g2.drawLine(0, 88, pageW, 88);
        g2.setColor(Color.BLACK);

        // ── Kolom Header Tabel ───────────────────────────────────────
        int y = headerH + lineH;
        int[] colX  = {0,  30, 115, 295, 365, 415};
        int[] colW  = {28, 82, 178,  68,  48, pageW - 415};
        String[] headers = {"No", "Waktu", "Nama Barang", "Jenis", "Jml", "Keterangan"};

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.setColor(new Color(240, 248, 255));
        g2.fillRect(0, y - lineH + 2, pageW, lineH);
        g2.setColor(new Color(30, 100, 60));
        for (int i = 0; i < headers.length; i++)
            g2.drawString(headers[i], colX[i], y);

        g2.setColor(new Color(200, 220, 200));
        g2.drawLine(0, y + 3, pageW, y + 3);

        // ── Baris Data ───────────────────────────────────────────────
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        int startRow = pageIndex * rowsPerPage;
        int endRow   = Math.min(startRow + rowsPerPage, dataTampil.size());

        for (int i = startRow; i < endRow; i++) {
            Transaksi t = dataTampil.get(i);
            y += lineH;

            // Zebra stripe
            if ((i - startRow) % 2 == 0) {
                g2.setColor(new Color(245, 255, 248));
                g2.fillRect(0, y - lineH + 5, pageW, lineH);
            }

            g2.setColor(Color.BLACK);
            g2.drawString(String.valueOf(i + 1),   colX[0], y);
            g2.drawString(t.getWaktuFormatted(),    colX[1], y);

            // Truncate nama barang jika terlalu panjang
            String nm = t.getNamaBarang();
            if (nm.length() > 28) nm = nm.substring(0, 26) + "..";
            g2.drawString(nm,                       colX[2], y);

            // Warna jenis
            if (t.getJenis() == Transaksi.JenisTransaksi.MASUK) {
                g2.setColor(new Color(30, 130, 76));
            } else {
                g2.setColor(new Color(169, 50, 38));
            }
            g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g2.drawString(t.getJenisString(), colX[3], y);
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));

            g2.drawString(String.valueOf(t.getJumlah()), colX[4], y);

            String ket = t.getKeterangan() != null ? t.getKeterangan() : "-";
            if (ket.length() > 30) ket = ket.substring(0, 28) + "..";
            g2.drawString(ket, colX[5], y);
        }

        // ── Footer ───────────────────────────────────────────────────
        int footerY = (int) pf.getImageableHeight() - 15;
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 9));
        g2.setColor(new Color(130, 130, 130));
        g2.drawString("Halaman " + (pageIndex + 1) + " dari " + totalPages, 0, footerY);
        drawCenter(g2, "Smart Inventory Management — Sistem Inventori Gudang Digital", footerY, pageW);

        return PAGE_EXISTS;
    }

    private void drawCenter(Graphics2D g2, String text, int y, int pageW) {
        FontMetrics fm = g2.getFontMetrics();
        int x = (pageW - fm.stringWidth(text)) / 2;
        g2.drawString(text, Math.max(x, 0), y);
    }

    // ── Helpers ──────────────────────────────────────────────────────────
    private JLabel bold(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return l;
    }

    private JLabel sumLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return l;
    }

    private JButton createBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
