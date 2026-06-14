/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.dao;


import com.mycompany.smartproject.model.*;
import com.mycompany.smartproject.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BarangDAO {
     private static BarangDAO instance;

    private BarangDAO() {}

    public static BarangDAO getInstance() {
        if (instance == null) instance = new BarangDAO();
        return instance;
    }

    // ── Mapping ResultSet → Barang ────────────────────────────────────────
    private Barang map(ResultSet rs) throws SQLException {
        int    id      = rs.getInt("id");
        String nama    = rs.getString("nama");
        int    stok    = rs.getInt("stok");
        int    stokMin = rs.getInt("stok_minimum");
        double harga   = rs.getDouble("harga");
        String satuan  = rs.getString("satuan");
        String kat     = rs.getString("kategori");

        switch (kat) {
            case "Elektronik":
                return new BarangElektronik(id, nama, stok, stokMin, harga, satuan,
                        rs.getString("merek"), rs.getString("spesifikasi"));
            case "ATK":
                return new BarangATK(id, nama, stok, stokMin, harga, satuan,
                        rs.getString("jenis_atk"));
            default:
                return new BarangUmum(id, nama, stok, stokMin, harga, satuan,
                        rs.getString("deskripsi"));
        }
    }

    public List<Barang> getAllBarang() {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM barang ORDER BY id";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Barang getById(int id) {
        String sql = "SELECT * FROM barang WHERE id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void tambahBarang(Barang b) {
        String sql = "INSERT INTO barang (nama, kategori, stok, stok_minimum, harga, satuan, " +
                     "merek, spesifikasi, jenis_atk, deskripsi) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillPs(ps, b);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) b.setId(keys.getInt(1));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean updateBarang(Barang b) {
        String sql = "UPDATE barang SET nama=?, kategori=?, stok=?, stok_minimum=?, harga=?, " +
                     "satuan=?, merek=?, spesifikasi=?, jenis_atk=?, deskripsi=? WHERE id=?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            fillPs(ps, b);
            ps.setInt(11, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean hapusBarang(int id) {
        String sql = "DELETE FROM barang WHERE id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Helper isi PreparedStatement (10 kolom)
    private void fillPs(PreparedStatement ps, Barang b) throws SQLException {
        ps.setString(1, b.getNama());
        ps.setString(2, b.getKategori());
        ps.setInt(3,    b.getStok());
        ps.setInt(4,    b.getStokMinimum());
        ps.setDouble(5, b.getHarga());
        ps.setString(6, b.getSatuan());

        if (b instanceof BarangElektronik) {
            ps.setString(7, ((BarangElektronik) b).getMerek());
            ps.setString(8, ((BarangElektronik) b).getSpesifikasi());
            ps.setNull(9,   Types.VARCHAR);
            ps.setNull(10,  Types.VARCHAR);
        } else if (b instanceof BarangATK) {
            ps.setNull(7,   Types.VARCHAR);
            ps.setNull(8,   Types.VARCHAR);
            ps.setString(9, ((BarangATK) b).getJenis());
            ps.setNull(10,  Types.VARCHAR);
        } else {
            ps.setNull(7,   Types.VARCHAR);
            ps.setNull(8,   Types.VARCHAR);
            ps.setNull(9,   Types.VARCHAR);
            ps.setString(10,((BarangUmum) b).getDeskripsi());
        }
    }

    // ── Search & Filter ───────────────────────────────────────────────────
    public List<Barang> cariDanFilter(String keyword, String kategori) {
        List<Barang> hasil = getAllBarang();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.toLowerCase().trim();
            hasil = hasil.stream()
                    .filter(b -> b.getNama().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
        }
        if (kategori != null && !kategori.equals("Semua")) {
            hasil = hasil.stream()
                    .filter(b -> b.getKategori().equals(kategori))
                    .collect(Collectors.toList());
        }
        return hasil;
    }

    public List<Barang> getStokKritis() {
        return getAllBarang().stream().filter(Barang::isStokKritis).collect(Collectors.toList());
    }

    public List<String> getKategoriList() {
        List<String> kat = getAllBarang().stream()
                .map(Barang::getKategori).distinct().sorted().collect(Collectors.toList());
        kat.add(0, "Semua");
        return kat;
    }
}
