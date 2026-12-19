package vn.edu.hust.hobotracking.service;

import vn.edu.hust.hobotracking.config.RegulationsConfig;
import vn.edu.hust.hobotracking.model.*;

import java.sql.*;
import java.util.*;

/**
 * DAO / Repository đọc và ghi toàn bộ dữ liệu AppData xuống cơ sở dữ liệu SQLite.
 * Hỗ trợ transaction để đảm bảo toàn vẹn dữ liệu giữa các bảng.
 */
public class SqliteStorageService {

    private final DatabaseManager dbManager;

    public SqliteStorageService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Kiểm tra xem database đã có dữ liệu học kỳ chưa
     */
    public boolean hasData() {
        String sql = "SELECT COUNT(*) FROM semesters";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra dữ liệu SQLite: " + e.getMessage());
        }
        return false;
    }

    /**
     * Nạp toàn bộ AppData từ các bảng quan hệ SQLite
     */
    public AppData loadAppData() {
        AppData appData = new AppData();

        try (Connection conn = dbManager.getConnection()) {
            // 1. Đọc cấu hình chung
            loadSettings(conn, appData);

            // 2. Đọc danh sách học kỳ
            Map<String, Semester> semesterMap = new LinkedHashMap<>();
            String semSql = "SELECT id, name, training_point_current, training_point_previous, target_training_point FROM semesters ORDER BY sort_order ASC, id ASC";
            try (PreparedStatement ps = conn.prepareStatement(semSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Semester sem = new Semester(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getInt("training_point_current"),
                        rs.getInt("training_point_previous"),
                        rs.getInt("target_training_point")
                    );
                    semesterMap.put(sem.getId(), sem);
                    appData.getSemesters().add(sem);
                }
            }

            // 3. Đọc môn học và map theo course_id để gắn chapters/homeworks
            Map<Integer, Course> courseById = new HashMap<>();
            String courseSql = "SELECT id, semester_id, code, name, credits, midterm_weight, final_weight, midterm_grade, final_grade, expected_final_grade, count_in_gpa FROM courses ORDER BY id ASC";
            try (PreparedStatement ps = conn.prepareStatement(courseSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int courseId = rs.getInt("id");
                    String semId = rs.getString("semester_id");
                    Course c = new Course(
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getInt("credits"),
                        rs.getDouble("midterm_weight"),
                        rs.getDouble("final_weight"),
                        getNullableDouble(rs, "midterm_grade"),
                        getNullableDouble(rs, "final_grade"),
                        rs.getInt("count_in_gpa") == 1
                    );
                    c.setExpectedFinalGrade(getNullableDouble(rs, "expected_final_grade"));
                    courseById.put(courseId, c);
                    Semester sem = semesterMap.get(semId);
                    if (sem != null) {
                        sem.getCourses().add(c);
                    }
                }
            }

            // 4. Đọc chương học
            String chapSql = "SELECT id, course_id, name, understanding_level FROM chapters ORDER BY rowid ASC";
            try (PreparedStatement ps = conn.prepareStatement(chapSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course c = courseById.get(rs.getInt("course_id"));
                    if (c != null) {
                        c.getChapters().add(new Chapter(
                            rs.getString("id"),
                            rs.getString("name"),
                            rs.getDouble("understanding_level")
                        ));
                    }
                }
            }

            // 5. Đọc bài tập về nhà
            String hwSql = "SELECT id, course_id, title, due_date, completed, note FROM homeworks ORDER BY rowid ASC";
            try (PreparedStatement ps = conn.prepareStatement(hwSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course c = courseById.get(rs.getInt("course_id"));
                    if (c != null) {
                        Homework hw = new Homework(
                            rs.getString("id"),
                            rs.getString("title"),
                            rs.getString("due_date"),
                            rs.getInt("completed") == 1
                        );
                        hw.setNote(rs.getString("note"));
                        c.getHomeworks().add(hw);
                    }
                }
            }

            // 6. Đọc hoạt động ngoại khóa
            String actSql = "SELECT id, semester_id, name, points, criteria_group_id, criterion_sub_code, date, participated, estimated_hours, description, credited_points FROM activities ORDER BY rowid ASC";
            try (PreparedStatement ps = conn.prepareStatement(actSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Semester sem = semesterMap.get(rs.getString("semester_id"));
                    if (sem != null) {
                        Activity act = new Activity(
                            rs.getString("id"),
                            rs.getString("name"),
                            rs.getInt("points"),
                            rs.getInt("criteria_group_id"),
                            rs.getString("criterion_sub_code"),
                            rs.getString("date"),
                            rs.getInt("participated") == 1,
                            rs.getInt("estimated_hours"),
                            rs.getString("description")
                        );
                        act.setCreditedPoints(getNullableInt(rs, "credited_points"));
                        sem.getActivities().add(act);
                    }
                }
            }

            // 7. Đọc thông báo
            String notifSql = "SELECT semester_id, message FROM notifications ORDER BY id ASC";
            try (PreparedStatement ps = conn.prepareStatement(notifSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Semester sem = semesterMap.get(rs.getString("semester_id"));
                    if (sem != null) {
                        sem.getNotifications().add(rs.getString("message"));
                    }
                }
            }

            // 8. Đọc học bổng và checklist giấy tờ
            Map<String, Scholarship> schMap = new LinkedHashMap<>();
            String schSql = "SELECT id, name, deadline, min_gpa, min_training_point, description, is_auto_kkht, estimated_probability, historical_cutoff_gpa, historical_cutoff_tp FROM scholarships ORDER BY rowid ASC";
            try (PreparedStatement ps = conn.prepareStatement(schSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Scholarship sch = new Scholarship(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("deadline"),
                        rs.getDouble("min_gpa"),
                        rs.getInt("min_training_point"),
                        rs.getString("description"),
                        rs.getInt("is_auto_kkht") == 1
                    );
                    sch.setEstimatedProbability(rs.getDouble("estimated_probability"));
                    sch.setHistoricalCutoffGpa(getNullableDouble(rs, "historical_cutoff_gpa"));
                    sch.setHistoricalCutoffTp(getNullableInt(rs, "historical_cutoff_tp"));
                    schMap.put(sch.getId(), sch);
                    appData.getScholarships().add(sch);
                }
            }

            String docSql = "SELECT id, scholarship_id, title, checked FROM scholarship_documents ORDER BY rowid ASC";
            try (PreparedStatement ps = conn.prepareStatement(docSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Scholarship sch = schMap.get(rs.getString("scholarship_id"));
                    if (sch != null) {
                        sch.getDocuments().add(new ScholarshipDocument(
                            rs.getString("id"),
                            rs.getString("title"),
                            rs.getInt("checked") == 1
                        ));
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi đọc dữ liệu từ SQLite: " + e.getMessage());
        }

        return appData;
    }

    /**
     * Lưu toàn bộ AppData xuống SQLite trong một Transaction an toàn
     */
    public boolean saveAppData(AppData data) {
        if (data == null) return false;

        try (Connection conn = dbManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                clearAllTables(conn);

                // 1. Lưu settings
                saveSetting(conn, "current_semester_id", data.getCurrentSemesterId());
                saveSetting(conn, "training_point_strategy", data.getTrainingPointStrategy().name());

                // 2. Lưu học kỳ và các bảng con
                String insertSem = "INSERT INTO semesters (id, name, training_point_current, training_point_previous, target_training_point, sort_order) VALUES (?, ?, ?, ?, ?, ?)";
                String insertCourse = "INSERT INTO courses (semester_id, code, name, credits, midterm_weight, final_weight, midterm_grade, final_grade, expected_final_grade, count_in_gpa) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                String insertChapter = "INSERT INTO chapters (id, course_id, name, understanding_level) VALUES (?, ?, ?, ?)";
                String insertHw = "INSERT INTO homeworks (id, course_id, title, due_date, completed, note) VALUES (?, ?, ?, ?, ?, ?)";
                String insertAct = "INSERT INTO activities (id, semester_id, name, points, criteria_group_id, criterion_sub_code, date, participated, estimated_hours, description, credited_points) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                String insertNotif = "INSERT INTO notifications (semester_id, message) VALUES (?, ?)";

                try (PreparedStatement psSem = conn.prepareStatement(insertSem);
                     PreparedStatement psCourse = conn.prepareStatement(insertCourse, Statement.RETURN_GENERATED_KEYS);
                     PreparedStatement psChap = conn.prepareStatement(insertChapter);
                     PreparedStatement psHw = conn.prepareStatement(insertHw);
                     PreparedStatement psAct = conn.prepareStatement(insertAct);
                     PreparedStatement psNotif = conn.prepareStatement(insertNotif)) {

                    List<Semester> semesters = data.getSemesters() != null ? data.getSemesters() : List.of();
                    for (int i = 0; i < semesters.size(); i++) {
                        Semester sem = semesters.get(i);
                        psSem.setString(1, sem.getId());
                        psSem.setString(2, sem.getName());
                        psSem.setInt(3, sem.getTrainingPointCurrent());
                        psSem.setInt(4, sem.getTrainingPointPrevious());
                        psSem.setInt(5, sem.getTargetTrainingPoint());
                        psSem.setInt(6, i);
                        psSem.executeUpdate();

                        if (sem.getCourses() != null) {
                            for (Course c : sem.getCourses()) {
                                psCourse.setString(1, sem.getId());
                                psCourse.setString(2, c.getCode());
                                psCourse.setString(3, c.getName());
                                psCourse.setInt(4, c.getCredits());
                                psCourse.setDouble(5, c.getMidtermWeight());
                                psCourse.setDouble(6, c.getFinalWeight());
                                setNullableDouble(psCourse, 7, c.getMidtermGrade());
                                setNullableDouble(psCourse, 8, c.getFinalGrade());
                                setNullableDouble(psCourse, 9, c.getExpectedFinalGrade());
                                psCourse.setInt(10, c.isCountInGpa() ? 1 : 0);
                                psCourse.executeUpdate();

                                int courseId;
                                try (ResultSet keys = psCourse.getGeneratedKeys()) {
                                    courseId = keys.next() ? keys.getInt(1) : -1;
                                }

                                if (courseId > 0 && c.getChapters() != null) {
                                    for (Chapter ch : c.getChapters()) {
                                        String chapId = ensureId(ch.getId(), "ch");
                                        ch.setId(chapId);
                                        psChap.setString(1, chapId);
                                        psChap.setInt(2, courseId);
                                        psChap.setString(3, ch.getName());
                                        psChap.setDouble(4, ch.getUnderstandingLevel());
                                        psChap.executeUpdate();
                                    }
                                }

                                if (courseId > 0 && c.getHomeworks() != null) {
                                    for (Homework hw : c.getHomeworks()) {
                                        String hwId = ensureId(hw.getId(), "hw");
                                        hw.setId(hwId);
                                        psHw.setString(1, hwId);
                                        psHw.setInt(2, courseId);
                                        psHw.setString(3, hw.getTitle());
                                        psHw.setString(4, hw.getDueDate());
                                        psHw.setInt(5, hw.isCompleted() ? 1 : 0);
                                        psHw.setString(6, hw.getNote());
                                        psHw.executeUpdate();
                                    }
                                }
                            }
                        }

                        if (sem.getActivities() != null) {
                            for (Activity act : sem.getActivities()) {
                                String actId = ensureId(act.getId(), "act");
                                act.setId(actId);
                                psAct.setString(1, actId);
                                psAct.setString(2, sem.getId());
                                psAct.setString(3, act.getName());
                                psAct.setInt(4, act.getPoints());
                                psAct.setInt(5, act.getCriteriaGroupId());
                                psAct.setString(6, act.getCriterionSubCode());
                                psAct.setString(7, act.getDate());
                                psAct.setInt(8, act.isParticipated() ? 1 : 0);
                                psAct.setInt(9, act.getEstimatedHours());
                                psAct.setString(10, act.getDescription());
                                setNullableInt(psAct, 11, act.isParticipated() ? act.getCreditedPoints() : null);
                                psAct.executeUpdate();
                            }
                        }

                        if (sem.getNotifications() != null) {
                            for (String msg : sem.getNotifications()) {
                                psNotif.setString(1, sem.getId());
                                psNotif.setString(2, msg);
                                psNotif.executeUpdate();
                            }
                        }
                    }
                }

                // 3. Lưu học bổng và checklist giấy tờ
                String insertSch = "INSERT INTO scholarships (id, name, deadline, min_gpa, min_training_point, description, is_auto_kkht, estimated_probability, historical_cutoff_gpa, historical_cutoff_tp) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                String insertDoc = "INSERT INTO scholarship_documents (id, scholarship_id, title, checked) VALUES (?, ?, ?, ?)";

                try (PreparedStatement psSch = conn.prepareStatement(insertSch);
                     PreparedStatement psDoc = conn.prepareStatement(insertDoc)) {
                    if (data.getScholarships() != null) {
                        for (Scholarship sch : data.getScholarships()) {
                            String schId = ensureId(sch.getId(), "sch");
                            sch.setId(schId);
                            psSch.setString(1, schId);
                            psSch.setString(2, sch.getName());
                            psSch.setString(3, sch.getDeadline());
                            psSch.setDouble(4, sch.getMinGpa());
                            psSch.setInt(5, sch.getMinTrainingPoint());
                            psSch.setString(6, sch.getDescription());
                            psSch.setInt(7, sch.isAutoKkht() ? 1 : 0);
                            psSch.setDouble(8, sch.getEstimatedProbability());
                            setNullableDouble(psSch, 9, sch.getHistoricalCutoffGpa());
                            setNullableInt(psSch, 10, sch.getHistoricalCutoffTp());
                            psSch.executeUpdate();

                            if (sch.getDocuments() != null) {
                                for (ScholarshipDocument doc : sch.getDocuments()) {
                                    String docId = ensureId(doc.getId(), "doc");
                                    doc.setId(docId);
                                    psDoc.setString(1, docId);
                                    psDoc.setString(2, schId);
                                    psDoc.setString(3, doc.getTitle());
                                    psDoc.setInt(4, doc.isChecked() ? 1 : 0);
                                    psDoc.executeUpdate();
                                }
                            }
                        }
                    }
                }

                conn.commit();
                return true;
            } catch (Exception ex) {
                conn.rollback();
                System.err.println("Lỗi lưu transaction SQLite: " + ex.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối SQLite khi lưu: " + e.getMessage());
            return false;
        }
    }

    private void loadSettings(Connection conn, AppData appData) throws SQLException {
        String sql = "SELECT key, value FROM app_settings";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String key = rs.getString("key");
                String val = rs.getString("value");
                if ("current_semester_id".equals(key) && val != null) {
                    appData.setCurrentSemesterId(val);
                } else if ("training_point_strategy".equals(key) && val != null) {
                    try {
                        appData.setTrainingPointStrategy(RegulationsConfig.TrainingPointStrategy.valueOf(val));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }
    }

    private void saveSetting(Connection conn, String key, String value) throws SQLException {
        String sql = "INSERT OR REPLACE INTO app_settings (key, value) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        }
    }

    private void clearAllTables(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM scholarship_documents");
            stmt.execute("DELETE FROM scholarships");
            stmt.execute("DELETE FROM notifications");
            stmt.execute("DELETE FROM activities");
            stmt.execute("DELETE FROM homeworks");
            stmt.execute("DELETE FROM chapters");
            stmt.execute("DELETE FROM courses");
            stmt.execute("DELETE FROM semesters");
            stmt.execute("DELETE FROM app_settings");
        }
    }

    private String ensureId(String id, String prefix) {
        if (id != null && !id.isBlank()) return id;
        return prefix + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private Double getNullableDouble(ResultSet rs, String col) throws SQLException {
        double val = rs.getDouble(col);
        return rs.wasNull() ? null : val;
    }

    private Integer getNullableInt(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
    }

    private void setNullableDouble(PreparedStatement ps, int idx, Double val) throws SQLException {
        if (val == null) ps.setNull(idx, Types.REAL);
        else ps.setDouble(idx, val);
    }

    private void setNullableInt(PreparedStatement ps, int idx, Integer val) throws SQLException {
        if (val == null) ps.setNull(idx, Types.INTEGER);
        else ps.setInt(idx, val);
    }
}
