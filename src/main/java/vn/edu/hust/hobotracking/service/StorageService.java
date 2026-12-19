package vn.edu.hust.hobotracking.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import vn.edu.hust.hobotracking.model.AppData;
import vn.edu.hust.hobotracking.model.Semester;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Service lưu trữ dữ liệu offline chính của ứng dụng.
 * Sử dụng SQLite database cục bộ (~/.hobo_tracking/hobo_tracking.db),
 * tự động migrate từ file JSON cũ (nếu có) hoặc nạp dữ liệu mẫu từ assets/sample_data.json,
 * đồng thời hỗ trợ Export/Import JSON để sao lưu.
 */
public class StorageService {

    private static final String LEGACY_JSON_FILE = "hobo_data.json";
    private static final String SAMPLE_DATA_RESOURCE = "/assets/sample_data.json";
    private final Gson gson;
    private final Path legacyJsonPath;
    private final DatabaseManager dbManager;
    private final SqliteStorageService sqliteService;

    public StorageService() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        Path homeDir = Paths.get(System.getProperty("user.home"), ".hobo_tracking");
        this.legacyJsonPath = homeDir.resolve(LEGACY_JSON_FILE);
        this.dbManager = new DatabaseManager();
        this.sqliteService = new SqliteStorageService(dbManager);
    }

    public StorageService(Path customDbPath) {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.legacyJsonPath = customDbPath.getParent() != null
            ? customDbPath.getParent().resolve(LEGACY_JSON_FILE)
            : Paths.get(LEGACY_JSON_FILE);
        this.dbManager = new DatabaseManager(customDbPath);
        this.sqliteService = new SqliteStorageService(dbManager);
    }

    /**
     * Nạp dữ liệu ứng dụng từ SQLite.
     * Nếu SQLite chưa có dữ liệu:
     * 1. Thử migrate từ file hobo_data.json cũ (nếu có)
     * 2. Nếu chưa có thì nạp dữ liệu mẫu từ assets/sample_data.json vào SQLite
     */
    public AppData loadData() {
        if (sqliteService.hasData()) {
            return sqliteService.loadAppData();
        }

        // Thử migrate dữ liệu JSON cũ sang SQLite
        if (Files.exists(legacyJsonPath)) {
            try (Reader reader = Files.newBufferedReader(legacyJsonPath, StandardCharsets.UTF_8)) {
                AppData legacy = gson.fromJson(reader, AppData.class);
                if (legacy != null && legacy.getSemesters() != null && !legacy.getSemesters().isEmpty()) {
                    sqliteService.saveAppData(legacy);
                    return sqliteService.loadAppData();
                }
            } catch (Exception e) {
                System.err.println("Không thể migrate JSON cũ: " + e.getMessage());
            }
        }

        // Nạp dữ liệu mẫu từ tài nguyên bundled vào SQLite
        AppData sampleData = loadSampleDataFromResource();
        if (sampleData != null) {
            sqliteService.saveAppData(sampleData);
            return sqliteService.loadAppData();
        }

        AppData emptyData = new AppData();
        sqliteService.saveAppData(emptyData);
        return emptyData;
    }

    /**
     * Lưu toàn bộ dữ liệu xuống SQLite
     */
    public boolean saveData(AppData data) {
        return sqliteService.saveAppData(data);
    }

    /**
     * Khôi phục dữ liệu mẫu mặc định vào SQLite
     */
    public AppData resetToSampleData() throws IOException {
        AppData sampleData = loadSampleDataFromResource();
        if (sampleData == null) {
            throw new IOException("Không đọc được dữ liệu mẫu. Dữ liệu hiện tại được giữ nguyên.");
        }
        if (!sqliteService.saveAppData(sampleData)) {
            throw new IOException("Không ghi được dữ liệu mẫu vào SQLite. Dữ liệu hiện tại được giữ nguyên.");
        }
        return sqliteService.loadAppData();
    }

    /**
     * Xuất toàn bộ dữ liệu SQLite ra file JSON sao lưu
     */
    public boolean exportToJson(Path targetFile) {
        try {
            AppData data = loadData();
            if (targetFile.getParent() != null) {
                Files.createDirectories(targetFile.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
                gson.toJson(data, writer);
            }
            return true;
        } catch (IOException e) {
            System.err.println("Lỗi xuất JSON: " + e.getMessage());
            return false;
        }
    }

    /**
     * Nhập dữ liệu từ file JSON sao lưu và ghi đè vào SQLite.
     * Nếu file không hợp lệ hoặc không ghi được thì ném IOException và giữ nguyên dữ liệu hiện tại.
     */
    public AppData importFromJson(Path sourceFile) throws IOException {
        try (Reader reader = Files.newBufferedReader(sourceFile, StandardCharsets.UTF_8)) {
            AppData imported = gson.fromJson(reader, AppData.class);
            validateImportedData(imported);
            if (!sqliteService.saveAppData(imported)) {
                throw new IOException("Không ghi được dữ liệu từ file JSON vào SQLite. Dữ liệu hiện tại được giữ nguyên.");
            }
            return sqliteService.loadAppData();
        } catch (JsonParseException e) {
            throw new IOException("File JSON không đúng định dạng dữ liệu của Hobo Tracking.", e);
        }
    }

    /**
     * AppData luôn tự tạo danh sách rỗng, nên một file JSON không liên quan vẫn parse được
     * thành AppData không có học kỳ nào. Phải chặn ở đây, nếu không dữ liệu hiện tại sẽ bị xóa sạch.
     */
    private void validateImportedData(AppData imported) throws IOException {
        if (imported == null || imported.getSemesters() == null || imported.getSemesters().isEmpty()) {
            throw new IOException("File JSON không chứa học kỳ nào của Hobo Tracking.");
        }
        Set<String> ids = new HashSet<>();
        for (Semester sem : imported.getSemesters()) {
            if (sem == null || sem.getId() == null || sem.getId().isBlank()) {
                throw new IOException("File JSON có học kỳ bị thiếu mã.");
            }
            if (!ids.add(sem.getId().toLowerCase(Locale.ROOT))) {
                throw new IOException("File JSON có mã học kỳ bị trùng: " + sem.getId());
            }
        }
    }

    /**
     * Nạp file sample_data.json từ classpath / assets
     */
    public AppData loadSampleDataFromResource() {
        try (InputStream is = getClass().getResourceAsStream(SAMPLE_DATA_RESOURCE)) {
            if (is != null) {
                try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                    return gson.fromJson(reader, AppData.class);
                }
            }
        } catch (Exception e) {
            System.err.println("Không thể đọc sample_data.json từ resource: " + e.getMessage());
        }

        Path fallbackPath = Paths.get("src", "main", "resources", "assets", "sample_data.json");
        if (Files.exists(fallbackPath)) {
            try (Reader reader = Files.newBufferedReader(fallbackPath, StandardCharsets.UTF_8)) {
                return gson.fromJson(reader, AppData.class);
            } catch (Exception e) {
                System.err.println("Không thể đọc fallback file: " + e.getMessage());
            }
        }

        return null;
    }

    public Path getStoragePath() {
        return dbManager.getDbPath();
    }
}
