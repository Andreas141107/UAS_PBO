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
 * Subclass Elektronik - mewarisi Barang (Inheritance)
 */
public class BarangElektronik extends Barang {
    private String merek;
    private String spesifikasi;

    public BarangElektronik(int id, String nama, int stok, int stokMinimum,
                             double harga, String satuan, String merek, String spesifikasi) {
        super(id, nama, stok, stokMinimum, harga, satuan);
        this.merek = merek;
        this.spesifikasi = spesifikasi;
    }

    @Override
    public String getKategori() {
        return "Elektronik";
    }

    public String getMerek() { return merek; }
    public void setMerek(String merek) { this.merek = merek; }

    public String getSpesifikasi() { return spesifikasi; }
    public void setSpesifikasi(String spesifikasi) { this.spesifikasi = spesifikasi; }
}

