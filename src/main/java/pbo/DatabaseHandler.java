package pbo;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

import pbo.MahasiswaModel;

public class DatabaseHandler {
    private static final String DB_DIR = "src/database";
    private static final String DB_URL = "jdbc:sqlite:" + DB_DIR + "/mahasiswa.db";

    public static Connection getConnection() throws SQLException {
        // Pastikan folder src/database ada
        File dir = new File(DB_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return DriverManager.getConnection(DB_URL);
    }

    public static void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS mahasiswa (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nim TEXT NOT NULL UNIQUE, " +
                "nama TEXT NOT NULL, " +
                "jurusan TEXT NOT NULL, " +
                "email TEXT NOT NULL, " +
                "foto_path TEXT" +
                ");";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Tabel mahasiswa berhasil dipastikan ada.");
        } catch (SQLException e) {
            System.err.println("Gagal membuat tabel: " + e.getMessage());
        }
    }

    public static LinkedList<MahasiswaModel> getAllMahasiswa() {
        LinkedList<MahasiswaModel> list = new LinkedList<MahasiswaModel>();
        String sql = "SELECT * FROM mahasiswa";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new MahasiswaModel(
                        rs.getInt("id"),
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("jurusan"),
                        rs.getString("email"),
                        rs.getString("foto_path")));
            }
        } catch (SQLException e) {
            System.err.println("Gagal memuat data: " + e.getMessage());
        }
        return list;
    }

    public static int insertMahasiswa(String nim, String nama, String jurusan, String email, String fotoPath) {
        String sql = "INSERT INTO mahasiswa(nim, nama, jurusan, email, foto_path) VALUES(?,?,?,?,?)";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, nim);
            pstmt.setString(2, nama);
            pstmt.setString(3, jurusan);
            pstmt.setString(4, email);
            pstmt.setString(5, fotoPath);
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal menambah data: " + e.getMessage());
            throw new RuntimeException(e);
        }
        return -1;
    }

    public static void updateMahasiswa(int id, String nim, String nama, String jurusan, String email, String fotoPath) {
        String sql = "UPDATE mahasiswa SET nim = ?, nama = ?, jurusan = ?, email = ?, foto_path = ? WHERE id = ?";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nim);
            pstmt.setString(2, nama);
            pstmt.setString(3, jurusan);
            pstmt.setString(4, email);
            pstmt.setString(5, fotoPath);
            pstmt.setInt(6, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal mengubah data: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public static void deleteMahasiswa(int id) {
        String sql = "DELETE FROM mahasiswa WHERE id = ?";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal menghapus data: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
