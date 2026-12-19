package vn.edu.hust.hobotracking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.edu.hust.hobotracking.model.*;
import vn.edu.hust.hobotracking.service.StorageService;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test kiểm tra lưu trữ và truy vấn dữ liệu trên SQLite Database
 */
public class DatabaseStorageTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Test khởi tạo SQLite, lưu AppData và đọc lại toàn vẹn dữ liệu quan hệ")
    public void testSqliteRoundTrip() {
        Path dbFile = tempDir.resolve("test_hobo.db");
        StorageService storage = new StorageService(dbFile);

        AppData data = new AppData();
        data.setCurrentSemesterId("2025.2");

        Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
        Course course = new Course("MI1121", "Giải tích II", 3, 30.0, 70.0, 10.0, 6.0, true);
        course.getChapters().add(new Chapter("c1", "Chương 1", 80.0));
        course.getHomeworks().add(new Homework("hw1", "Bài tập 1", "2026-10-30", true));
        sem.getCourses().add(course);
        sem.getActivities().add(new Activity("act1", "Hội thảo", 3, 5, "C5_1", "2026-04-10", true, 2, "Mô tả"));
        sem.getNotifications().add("Thông báo mẫu");
        data.getSemesters().add(sem);

        Scholarship sch = new Scholarship("sch1", "KKHT", "2026-06-30", 2.5, 70, "Mô tả", true);
        sch.getDocuments().add(new ScholarshipDocument("d1", "Bảng điểm", true));
        data.getScholarships().add(sch);

        assertTrue(storage.saveData(data));

        AppData loaded = storage.loadData();
        assertNotNull(loaded);
        assertEquals("2025.2", loaded.getCurrentSemesterId());
        assertEquals(1, loaded.getSemesters().size());

        Semester loadedSem = loaded.getSemesters().get(0);
        assertEquals(1, loadedSem.getCourses().size());
        assertEquals("MI1121", loadedSem.getCourses().get(0).getCode());
        assertEquals(1, loadedSem.getCourses().get(0).getChapters().size());
        assertEquals(1, loadedSem.getCourses().get(0).getHomeworks().size());
        assertTrue(loadedSem.getCourses().get(0).getHomeworks().get(0).isCompleted());
        assertEquals(1, loadedSem.getActivities().size());
        assertEquals(1, loadedSem.getNotifications().size());

        assertEquals(1, loaded.getScholarships().size());
        assertEquals(1, loaded.getScholarships().get(0).getDocuments().size());
        assertTrue(loaded.getScholarships().get(0).getDocuments().get(0).isChecked());
    }
}
