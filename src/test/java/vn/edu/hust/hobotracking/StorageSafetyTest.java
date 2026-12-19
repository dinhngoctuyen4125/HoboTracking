package vn.edu.hust.hobotracking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import vn.edu.hust.hobotracking.config.RegulationsConfig.TrainingPointStrategy;
import vn.edu.hust.hobotracking.model.Activity;
import vn.edu.hust.hobotracking.model.AppData;
import vn.edu.hust.hobotracking.model.Semester;
import vn.edu.hust.hobotracking.service.StorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test bảo vệ dữ liệu người dùng: nhập JSON, lưu thất bại, nâng cấp database cũ
 */
public class StorageSafetyTest {

    @TempDir
    Path tempDir;

    private Path dbFile;
    private StorageService storage;

    @BeforeEach
    public void setUp() {
        dbFile = tempDir.resolve("hobo.db");
        storage = new StorageService(dbFile);
        AppData data = new AppData();
        data.setCurrentSemesterId("MINE");
        data.getSemesters().add(new Semester("MINE", "Kỳ của tôi", 77, 70, 90));
        assertTrue(storage.saveData(data));
    }

    private Path jsonFile(String content) throws IOException {
        return Files.writeString(tempDir.resolve("import.json"), content);
    }

    private void assertUserDataIntact() {
        AppData data = storage.loadData();
        assertEquals(1, data.getSemesters().size());
        assertEquals("MINE", data.getSemesters().get(0).getId());
        assertEquals(77, data.getSemesters().get(0).getTrainingPointCurrent());
    }

    @ParameterizedTest
    @DisplayName("Nhập file JSON không hợp lệ phải báo lỗi và giữ nguyên dữ liệu")
    @ValueSource(strings = {
        "",
        "{\"foo\": 1}",
        "{\"semesters\": null}",
        "{\"semesters\": []}",
        "{\"semesters\": [null]}",
        "{\"semesters\": [{\"name\": \"Thiếu mã\"}]}",
        "[1, 2, 3]",
        "không phải json",
        // Trùng mã học kỳ
        "{\"semesters\": [{\"id\": \"A\", \"name\": \"A\"}, {\"id\": \"A\", \"name\": \"A\"}]}",
        // Qua được bước kiểm tra nhưng SQLite từ chối vì trùng khóa chính của hoạt động
        "{\"semesters\": [{\"id\": \"A\", \"name\": \"A\", \"activities\": ["
            + "{\"id\": \"x\", \"name\": \"1\"}, {\"id\": \"x\", \"name\": \"2\"}]}]}"
    })
    public void testImportInvalidJsonKeepsData(String content) throws IOException {
        Path file = jsonFile(content);
        assertThrows(IOException.class, () -> storage.importFromJson(file));
        assertUserDataIntact();
    }

    @Test
    @DisplayName("Xuất JSON rồi nhập lại phải khôi phục đúng dữ liệu")
    public void testExportThenImport() throws IOException {
        Path backup = tempDir.resolve("backup.json");
        assertTrue(storage.exportToJson(backup));

        AppData other = new AppData();
        other.getSemesters().add(new Semester("OTHER", "Kỳ khác", 1, 1, 90));
        assertTrue(storage.saveData(other));

        storage.importFromJson(backup);
        assertUserDataIntact();
    }

    @ParameterizedTest
    @DisplayName("Cơ chế lấy ĐRL đọc được từ file sao lưu của cả bản PWA lẫn bản desktop")
    @CsvSource({
        "LOWER_OF_TWO, LOWER_OF_TWO_SEMESTERS",
        "AVERAGE, AVERAGE_OF_TWO_SEMESTERS",
        "CURRENT, CURRENT_SEMESTER_ONLY",
        "AVERAGE_OF_TWO_SEMESTERS, AVERAGE_OF_TWO_SEMESTERS"
    })
    public void testImportTrainingPointStrategy(String inFile, TrainingPointStrategy expected) throws IOException {
        Path file = jsonFile("{\"trainingPointStrategy\": \"" + inFile + "\","
            + " \"semesters\": [{\"id\": \"A\", \"name\": \"A\"}]}");
        assertEquals(expected, storage.importFromJson(file).getTrainingPointStrategy());

        Path backup = tempDir.resolve("backup.json");
        assertTrue(storage.exportToJson(backup));
        assertTrue(Files.readString(backup).contains("\"" + expected.name() + "\""));
    }

    @Test
    @DisplayName("Trùng mã học kỳ: phát hiện được trước khi thêm, và lưu thất bại không làm hỏng dữ liệu cũ")
    public void testDuplicateSemester() {
        AppData data = storage.loadData();
        assertTrue(data.hasSemester("MINE"));
        assertTrue(data.hasSemester("mine"));
        assertFalse(data.hasSemester("2026.1"));

        data.getSemesters().add(new Semester("MINE", "Trùng mã", 0, 0, 90));
        assertFalse(storage.saveData(data));
        assertUserDataIntact();
    }

    @Test
    @DisplayName("Số điểm thực cộng của hoạt động được giữ lại sau khi lưu và đọc lại")
    public void testCreditedPointsRoundTrip() {
        AppData data = storage.loadData();
        Semester sem = data.getSemesters().get(0);
        Activity uncredited = new Activity("a1", "Trùng tiêu chí", 6, 5, "C5", "2026-04-10", false, 2, "");
        sem.getActivities().add(uncredited);
        sem.joinActivity(uncredited, false);
        assertTrue(storage.saveData(data));

        Semester loaded = storage.loadData().getSemesters().get(0);
        assertEquals(0, loaded.getActivities().get(0).getCreditedPoints());
        loaded.leaveActivity(loaded.getActivities().get(0));
        assertEquals(77, loaded.getTrainingPointCurrent());
    }

    @Test
    @DisplayName("Database tạo từ phiên bản cũ (chưa có cột credited_points) vẫn mở được và giữ nguyên dữ liệu")
    public void testUpgradeOldDatabase() throws Exception {
        AppData data = storage.loadData();
        data.getSemesters().get(0).getActivities().add(
            new Activity("a1", "Hội thảo", 3, 5, "C5", "2026-04-10", true, 2, ""));
        assertTrue(storage.saveData(data));
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
             Statement stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE activities DROP COLUMN credited_points");
        }

        storage = new StorageService(dbFile);
        assertUserDataIntact();
        AppData upgraded = storage.loadData();
        assertEquals(3, upgraded.getSemesters().get(0).getActivities().get(0).getCreditedPoints());
        assertTrue(storage.saveData(upgraded));
    }
}
