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
 * Subclass Barang Umum - mewarisi Barang (Inheritance)
 */
public class BarangUmum extends Barang {
    private String deskripsi;

    public BarangUmum(int id, String nama, int stok, int stokMinimum,
                      double harga, String satuan, String deskripsi) {
        super(id, nama, stok, stokMinimum, harga, satuan);
        this.deskripsi = deskripsi;
    }

    @Override
    public String getKategori() {
        return "Umum";
    }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
}

