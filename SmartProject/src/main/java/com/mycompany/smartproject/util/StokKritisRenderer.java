/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.util;

/**
 *
 * @author Andreas
 */
import com.mycompany.smartproject.model.Barang;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Custom Cell Renderer: baris stok kritis = merah, aman = hijau muda
 */
public class StokKritisRenderer extends DefaultTableCellRenderer {

    private static final Color WARNA_KRITIS    = new Color(255, 200, 200); // merah muda
    private static final Color WARNA_AMAN      = new Color(240, 255, 240); // hijau muda
    private static final Color WARNA_TEKS_KRITIS = new Color(180, 0, 0);
    private final BarangTableModel model;

    public StokKritisRenderer(BarangTableModel model) {
        this.model = model;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        Component c = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        int modelRow = table.convertRowIndexToModel(row);
        Barang b = model.getBarangAt(modelRow);

        if (!isSelected) {
            if (b != null && b.isStokKritis()) {
                c.setBackground(WARNA_KRITIS);
                c.setForeground(WARNA_TEKS_KRITIS);
                if (column == 7) { // kolom Status
                    setFont(getFont().deriveFont(Font.BOLD));
                }
            } else {
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 252));
                c.setForeground(Color.BLACK);
                setFont(getFont().deriveFont(Font.PLAIN));
            }
        }
        return c;
    }
}

