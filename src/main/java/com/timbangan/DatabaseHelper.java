package com.timbangan.db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {
    // Sesuaikan konfigurasi koneksi
    private static final String URL = "jdbc:mysql://localhost:3306/timbangan_db?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASS = "";

    // Load driver sekali di awal (penting untuk beberapa JDK)
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver MySQL berhasil dimuat.");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL tidak ditemukan! Pastikan mysql-connector-java.jar ada di classpath.");
            e.printStackTrace();
        }
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Simpan data timbangan
    public static boolean saveTimbangan(String namaBarang, double berat) {
        String sql = "INSERT INTO timbangan (nama_barang, berat, tanggal) VALUES (?, ?, NOW())";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaBarang);
            ps.setDouble(2, berat);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menyimpan data timbangan:");
            e.printStackTrace();
            return false;
        }
    }

    // Ambil data timbangan berdasarkan barang & rentang tanggal
    public static List<String> loadData(String namaBarang, String startDate, String endDate) {
        List<String> result = new ArrayList<>();
        String sql = "SELECT nama_barang, berat, tanggal FROM timbangan " +
                     "WHERE nama_barang = ? AND tanggal BETWEEN ? AND ? ORDER BY tanggal ASC";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaBarang);
            ps.setString(2, startDate);
            ps.setString(3, endDate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String row = rs.getString("tanggal") + " | "
                               + rs.getString("nama_barang") + " | "
                               + rs.getDouble("berat");
                    result.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil data timbangan:");
            e.printStackTrace();
        }
        return result;
    }

    // ✅ Tambahan untuk load daftar nama barang
    public static List<String> loadNamaBarang() {
        List<String> items = new ArrayList<>();
        String sql = "SELECT nama_barang FROM items"; // sesuaikan nama tabel & kolom di DB kamu

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                items.add(rs.getString("nama_barang"));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil daftar nama barang:");
            e.printStackTrace();
        }

        return items;
    }
}
