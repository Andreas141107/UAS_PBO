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
 * Kelas dasar (parent) untuk semua jenis barang - konsep Inheritance (PBO)
 */
public abstract class Barang {
    private int id;
    private String nama;
    private int stok;
    private int stokMinimum;
    private double harga;
    private String satuan;

    public Barang(int id, String nama, int stok, int stokMinimum, double harga, String satuan) {
        this.id = id;
        this.nama = nama;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.harga = harga;
        this.satuan = satuan;
    }

    // Abstract method - harus diimplementasikan subclass
    public abstract String getKategori();

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public int getStokMinimum() { return stokMinimum; }
    public void setStokMinimum(int stokMinimum) { this.stokMinimum = stokMinimum; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    /**
     * Cek apakah stok di bawah minimum (Threshold Alert)
     */
    public boolean isStokKritis() {
        return stok <= stokMinimum;
    }

    /**
     * Tambah stok (Stok Masuk)
     */
    public void tambahStok(int jumlah) {
        if (jumlah > 0) {
            this.stok += jumlah;
        }
    }

    /**
     * Kurangi stok (Stok Keluar)
     */
    public boolean kurangiStok(int jumlah) {
        if (jumlah > 0 && this.stok >= jumlah) {
            this.stok -= jumlah;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return nama + " [" + getKategori() + "] Stok: " + stok;
    }
}

