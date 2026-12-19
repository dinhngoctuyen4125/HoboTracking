package vn.edu.hust.hobotracking.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Quản lý kết nối và khởi tạo lược đồ (Schema) cơ sở dữ liệu SQLite cục bộ.
 * File DB mặc định nằm tại: ~/.hobo_tracking/hobo_tracking.db
 */
public class DatabaseManager {

    private static final String DEFAULT_DB_NAME = "hobo_tracking.db";
    private final Path dbPath;
    private final String jdbcUrl;

    public DatabaseManager() {
        Path homeDir = Paths.get(System.getProperty("user.home"), ".hobo_tracking");
        this.dbPath = homeDir.resolve(DEFAULT_DB_NAME);
        this.jdbcUrl = "jdbc:sqlite:" + dbPath.toAbsolutePath();
        initializeSchema();
    }

    public DatabaseManager(Path customDbPath) {
        this.dbPath = customDbPath;
        this.jdbcUrl = "jdbc:sqlite:" + dbPath.toAbsolutePath();
        initializeSchema();
    }

    public Path getDbPath() {
        return dbPath;
    }

    /**
     * Mở kết nối tới SQLite và bật ràng buộc khóa ngoại (FOREIGN KEY)
     */
    public Connection getConnection() throws SQLException {
        try {
            if (dbPath.getParent() != null) {
                Files.createDirectories(dbPath.getParent());
            }
        } catch (Exception e) {
            throw new SQLException("Không thể tạo thư mục lưu database: " + e.getMessage(), e);
        }
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    /**
     * Tạo toàn bộ bảng quan hệ nếu chưa tồn tại
     */
    public final void initializeSchema() {
        String[] ddlStatements = new String[]{
            """
            CREATE TABLE IF NOT EXISTS app_settings (
                key TEXT PRIMARY KEY,
                value TEXT
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS semesters (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                training_point_current INTEGER NOT NULL DEFAULT 0,
                training_point_previous INTEGER NOT NULL DEFAULT 0,
                target_training_point INTEGER NOT NULL DEFAULT 90,
                sort_order INTEGER NOT NULL DEFAULT 0
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS courses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                semester_id TEXT NOT NULL,
                code TEXT NOT NULL,
                name TEXT NOT NULL,
                credits INTEGER NOT NULL,
                midterm_weight REAL NOT NULL,
                final_weight REAL NOT NULL,
                midterm_grade REAL,
                final_grade REAL,
                expected_final_grade REAL,
                count_in_gpa INTEGER NOT NULL DEFAULT 1,
                FOREIGN KEY (semester_id) REFERENCES semesters(id) ON DELETE CASCADE
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS chapters (
                id TEXT PRIMARY KEY,
                course_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                understanding_level REAL NOT NULL DEFAULT 0,
                FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS homeworks (
                id TEXT PRIMARY KEY,
                course_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                due_date TEXT,
                completed INTEGER NOT NULL DEFAULT 0,
                note TEXT,
                FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS activities (
                id TEXT PRIMARY KEY,
                semester_id TEXT NOT NULL,
                name TEXT NOT NULL,
                points INTEGER NOT NULL,
                criteria_group_id INTEGER NOT NULL,
                criterion_sub_code TEXT,
                date TEXT,
                participated INTEGER NOT NULL DEFAULT 0,
                estimated_hours INTEGER NOT NULL DEFAULT 2,
                description TEXT,
                credited_points INTEGER,
                FOREIGN KEY (semester_id) REFERENCES semesters(id) ON DELETE CASCADE
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS notifications (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                semester_id TEXT NOT NULL,
                message TEXT NOT NULL,
                FOREIGN KEY (semester_id) REFERENCES semesters(id) ON DELETE CASCADE
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS scholarships (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                deadline TEXT,
                min_gpa REAL NOT NULL,
                min_training_point INTEGER NOT NULL,
                description TEXT,
                is_auto_kkht INTEGER NOT NULL DEFAULT 0,
                estimated_probability REAL NOT NULL DEFAULT 0,
                historical_cutoff_gpa REAL,
                historical_cutoff_tp INTEGER
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS scholarship_documents (
                id TEXT PRIMARY KEY,
                scholarship_id TEXT NOT NULL,
                title TEXT NOT NULL,
                checked INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (scholarship_id) REFERENCES scholarships(id) ON DELETE CASCADE
            );
            """
        };

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            for (String sql : ddlStatements) {
                stmt.execute(sql);
            }
            addColumnIfMissing(conn, "activities", "credited_points", "INTEGER");
        } catch (SQLException e) {
            System.err.println("Lỗi khởi tạo schema SQLite: " + e.getMessage());
        }
    }

    /**
     * Nâng cấp database tạo từ phiên bản cũ: CREATE TABLE IF NOT EXISTS không tự thêm cột mới
     */
    private void addColumnIfMissing(Connection conn, String table, String column, String type) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + table + ")")) {
                while (rs.next()) {
                    if (column.equalsIgnoreCase(rs.getString("name"))) return;
                }
            }
            stmt.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
        }
    }
}
