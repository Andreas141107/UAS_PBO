/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smartproject.dao;

import com.mycompany.smartproject.model.Transaksi;
import com.mycompany.smartproject.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
public class TransaksiDAO {
    private static TransaksiDAO instance;

    private TransaksiDAO() {}

    public static TransaksiDAO getInstance() {
        if (instance == null) instance = new TransaksiDAO();
        return instance;
    }

    public void tambahTransaksi(Transaksi t) {
        String sql = "INSERT INTO transaksi (barang_id, nama_barang, jenis, jumlah, keterangan, user_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    t.getBarangId());
            ps.setString(2, t.getNamaBarang());
            ps.setString(3, t.getJenis().name());
            ps.setInt(4,    t.getJumlah());
            ps.setString(5, t.getKeterangan());
            ps.setObject(6, t.getUserId() > 0 ? t.getUserId() : null);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) t.setId(keys.getInt(1));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Transaksi> getAllTransaksi() {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi ORDER BY waktu DESC";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Ambil transaksi dengan filter tanggal & jenis untuk laporan
     */
    public List<Transaksi> getFiltered(String jenis, LocalDateTime dari, LocalDateTime sampai) {
        StringBuilder sb = new StringBuilder("SELECT * FROM transaksi WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (jenis != null && !jenis.equals("SEMUA")) {
            sb.append(" AND jenis = ?");
            params.add(jenis);
        }
        if (dari != null) {
            sb.append(" AND waktu >= ?");
            params.add(Timestamp.valueOf(dari));
        }
        if (sampai != null) {
            sb.append(" AND waktu <= ?");
            params.add(Timestamp.valueOf(sampai));
        }
        sb.append(" ORDER BY waktu DESC");

        List<Transaksi> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Transaksi map(ResultSet rs) throws SQLException {
        Transaksi t = new Transaksi(
            rs.getInt("id"),
            rs.getInt("barang_id"),
            rs.getString("nama_barang"),
            Transaksi.JenisTransaksi.valueOf(rs.getString("jenis")),
            rs.getInt("jumlah"),
            rs.getString("keterangan"),
            rs.getInt("user_id")
        );
        t.setWaktu(rs.getTimestamp("waktu").toLocalDateTime());
        return t;
    }
}
