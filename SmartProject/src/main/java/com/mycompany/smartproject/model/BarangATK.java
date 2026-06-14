/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.model;

/**
 *
 * @author Andreas
 */
/**
 * Subclass ATK (Alat Tulis Kantor) - mewarisi Barang (Inheritance)
 */
public class BarangATK extends Barang {
    private String jenis;

    public BarangATK(int id, String nama, int stok, int stokMinimum,
                     double harga, String satuan, String jenis) {
        super(id, nama, stok, stokMinimum, harga, satuan);
        this.jenis = jenis;
    }

    @Override
    public String getKategori() {
        return "ATK";
    }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }
}
