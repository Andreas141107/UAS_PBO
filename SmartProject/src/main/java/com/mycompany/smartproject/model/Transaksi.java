/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.model;

/**
 *
 * @author Andreas
 */
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class Transaksi {
      public enum JenisTransaksi { MASUK, KELUAR }

    private int id;
    private int barangId;
    private String namaBarang;
    private JenisTransaksi jenis;
    private int jumlah;
    private String keterangan;
    private int userId;
    private LocalDateTime waktu;

    public Transaksi(int id, int barangId, String namaBarang,
                     JenisTransaksi jenis, int jumlah, String keterangan, int userId) {
        this.id = id;
        this.barangId = barangId;
        this.namaBarang = namaBarang;
        this.jenis = jenis;
        this.jumlah = jumlah;
        this.keterangan = keterangan;
        this.userId = userId;
        this.waktu = LocalDateTime.now();
    }

    // Constructor lama (backward-compat, userId=0)
    public Transaksi(int id, int barangId, String namaBarang,
                     JenisTransaksi jenis, int jumlah, String keterangan) {
        this(id, barangId, namaBarang, jenis, jumlah, keterangan, 0);
    }

    public int getId()             { return id; }
    public void setId(int id)      { this.id = id; }
    public int getBarangId()       { return barangId; }
    public String getNamaBarang()  { return namaBarang; }
    public JenisTransaksi getJenis(){ return jenis; }
    public int getJumlah()         { return jumlah; }
    public String getKeterangan()  { return keterangan; }
    public int getUserId()         { return userId; }
    public LocalDateTime getWaktu(){ return waktu; }
    public void setWaktu(LocalDateTime w){ this.waktu = w; }

    public String getWaktuFormatted() {
        return waktu.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getJenisString() {
        return jenis == JenisTransaksi.MASUK ? "MASUK" : "KELUAR";
    }
}

