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
import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Custom TableModel untuk menampilkan data barang di JTable
 */
public class BarangTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {
        "ID", "Nama Barang", "Kategori", "Stok", "Min. Stok", "Harga", "Satuan", "Status"
    };

    private List<Barang> data;
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(
            new Locale("id", "ID"));

    public BarangTableModel(List<Barang> data) {
        this.data = data;
    }

    public void setData(List<Barang> data) {
        this.data = data;
        fireTableDataChanged();
    }

    public Barang getBarangAt(int row) {
        if (row >= 0 && row < data.size()) return data.get(row);
        return null;
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int col) { return COLUMNS[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        Barang b = data.get(row);
        switch (col) {
            case 0: return b.getId();
            case 1: return b.getNama();
            case 2: return b.getKategori();
            case 3: return b.getStok();
            case 4: return b.getStokMinimum();
            case 5: return CURRENCY.format(b.getHarga());
            case 6: return b.getSatuan();
            case 7: return b.isStokKritis() ? "⚠ KRITIS" : "✓ Aman";
            default: return "";
        }
    }

    @Override
    public Class<?> getColumnClass(int col) {
        if (col == 0 || col == 3 || col == 4) return Integer.class;
        return String.class;
    }
}

