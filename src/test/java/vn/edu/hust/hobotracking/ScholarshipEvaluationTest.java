package vn.edu.hust.hobotracking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.hust.hobotracking.config.RegulationsConfig;
import vn.edu.hust.hobotracking.model.Activity;
import vn.edu.hust.hobotracking.model.AppData;
import vn.edu.hust.hobotracking.model.Course;
import vn.edu.hust.hobotracking.model.ScholarshipResult;
import vn.edu.hust.hobotracking.model.Semester;
import vn.edu.hust.hobotracking.service.ProbabilityEstimator;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test kiểm tra logic học bổng và rèn luyện:
 * 1. Cơ chế lấy điểm rèn luyện (Thấp hơn của 2 kỳ, trung bình cộng, kỳ này).
 * 2. Đối chiếu ngưỡng học bổng KKHT loại A, B, C.
 * 3. Ước lượng xác suất qua ProbabilityEstimator.
 * 4. Tự sinh lời kết luận và gợi ý hành động.
 */
public class ScholarshipEvaluationTest {

    private ProbabilityEstimator estimator;

    @BeforeEach
    public void setUp() {
        estimator = new ProbabilityEstimator();
    }

    @Test
    @DisplayName("Test chiến lược lấy ĐRL từ 2 kỳ")
    public void testResolveEffectiveTrainingPoint() {
        int cur = 89;
        int prev = 85;

        // Thấp hơn của 2 kỳ (Mặc định)
        int minTp = estimator.resolveEffectiveTrainingPoint(cur, prev, RegulationsConfig.TrainingPointStrategy.LOWER_OF_TWO_SEMESTERS);
        assertEquals(85, minTp);

        // Trung bình cộng 2 kỳ: (89 + 85) / 2 = 87
        int avgTp = estimator.resolveEffectiveTrainingPoint(cur, prev, RegulationsConfig.TrainingPointStrategy.AVERAGE_OF_TWO_SEMESTERS);
        assertEquals(87, avgTp);

        // Chỉ lấy kỳ này
        int curTp = estimator.resolveEffectiveTrainingPoint(cur, prev, RegulationsConfig.TrainingPointStrategy.CURRENT_SEMESTER_ONLY);
        assertEquals(89, curTp);
    }

    @Test
    @DisplayName("Test xác suất đạt học bổng khi không đủ ngưỡng (phải trả về 0%)")
    public void testEstimateProbability_BelowThreshold() {
        // Ngưỡng Loại A: GPA >= 3.6, ĐRL >= 90
        // Sinh viên có GPA = 3.6 nhưng ĐRL = 89 -> Không đủ ngưỡng ĐRL -> 0%
        double prob = estimator.estimateProbability(3.60, 89, 3.60, 90, 3.75, 92);
        assertEquals(0.0, prob, 0.001);

        // Sinh viên có ĐRL = 95 nhưng GPA = 3.55 -> Không đủ ngưỡng GPA -> 0%
        double prob2 = estimator.estimateProbability(3.55, 95, 3.60, 90, 3.75, 92);
        assertEquals(0.0, prob2, 0.001);
    }

    @Test
    @DisplayName("Test xác suất đạt học bổng khi vượt ngưỡng")
    public void testEstimateProbability_AboveThreshold() {
        // Ngưỡng Loại B: GPA >= 3.2, ĐRL >= 80
        // Sinh viên có GPA = 3.6, ĐRL = 89 -> Vượt ngưỡng đáng kể -> Xác suất cao (>= 70%)
        double prob = estimator.estimateProbability(3.60, 89, 3.20, 80, 3.40, 85);
        assertTrue(prob >= 70.0, "Xác suất phải >= 70% khi vượt ngưỡng điểm chuẩn ngành");
    }

    @Test
    @DisplayName("Test đánh giá tổng thể KKHT (Loại A, B, C) và tự sinh kết luận")
    public void testEvaluateKkht() {
        Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 89, 90);
        // Sinh viên có GPA = 3.60, ĐRL = 89
        ScholarshipResult res = estimator.evaluateKkht(3.60, 89, 89,
            RegulationsConfig.TrainingPointStrategy.LOWER_OF_TWO_SEMESTERS, sem);

        // Loại A: GPA đủ (3.6 >= 3.6), ĐRL thiếu 1đ (89 < 90)
        assertTrue(res.isEligibleA_Gpa());
        assertFalse(res.isEligibleA_Tp());
        assertEquals(1, res.getMissingA_Tp());
        assertEquals(0.0, res.getProbA(), 0.001);

        // Loại B: Đủ cả 2 tiêu chí (3.6 >= 3.2, 89 >= 80)
        assertTrue(res.isEligibleB_Gpa());
        assertTrue(res.isEligibleB_Tp());
        assertTrue(res.getProbB() > 50.0);

        // Loại C: Đủ cả 2 tiêu chí
        assertTrue(res.isEligibleC_Gpa());
        assertTrue(res.isEligibleC_Tp());
        assertTrue(res.getProbC() > 70.0);

        // Kiểm tra lời kết luận tự sinh chứa thông tin còn thiếu
        assertNotNull(res.getConclusionText());
        assertTrue(res.getConclusionText().contains("thiếu 1 điểm"), "Lời kết luận phải báo rõ thiếu 1 điểm rèn luyện");

        // Kiểm tra gợi ý hành động
        assertNotNull(res.getActionSuggestion());
        assertTrue(res.getActionSuggestion().contains("Gợi ý hành động"));
    }

    private String conclusionFor(double gpa, int tp) {
        return estimator.evaluateKkht(gpa, tp, tp,
            RegulationsConfig.TrainingPointStrategy.LOWER_OF_TWO_SEMESTERS, null).getConclusionText();
    }

    @Test
    @DisplayName("Kết luận phải nêu loại cao nhất mà sinh viên có khả năng đạt")
    public void testConclusionReportsHighestLevel() {
        assertTrue(conclusionFor(4.0, 100).startsWith("Chúc mừng! Khả năng đạt học bổng Loại A"));
        // Vừa chạm sàn loại A (50%): nói loại B là chắc hơn
        assertTrue(conclusionFor(3.60, 90).contains("loại B tới"));
        assertTrue(conclusionFor(3.60, 90).contains("loại A chỉ khoảng 50%"));
        // Đủ chắc loại B nhưng chưa đủ loại A
        assertTrue(conclusionFor(3.50, 88).startsWith("Khả năng đạt học bổng Loại B"));
        // Vừa chạm sàn loại B (50%): nói loại C là chắc hơn
        assertTrue(conclusionFor(3.20, 80).contains("loại C tới"));
        assertTrue(conclusionFor(3.20, 80).contains("loại B chỉ khoảng 50%"));
        // Vừa chạm sàn loại C
        assertTrue(conclusionFor(2.50, 70).startsWith("Bạn đang có cơ hội đạt học bổng Loại C"));
        assertTrue(conclusionFor(2.00, 60).startsWith("Hiện tại bạn chưa đủ điều kiện"));
    }

    @Test
    @DisplayName("Học kỳ mới lấy ĐRL kỳ trước từ học kỳ liền trước, không phụ thuộc thứ tự danh sách")
    public void testNewSemesterInheritsPreviousTrainingPoint() {
        AppData data = new AppData();
        assertEquals(0, data.createSemester("2026.1").getTrainingPointPrevious()); // chưa có kỳ nào

        data.getSemesters().add(new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90));
        data.getSemesters().add(new Semester("2024.2", "Kỳ 2024.2", 75, 82, 90));
        data.setCurrentSemesterId("2024.2"); // đang xem kỳ cũ vẫn phải lấy đúng kỳ 2025.2

        Semester added = data.createSemester("2026.1");
        assertEquals("Kỳ 2026.1", added.getName());
        assertEquals(89, added.getTrainingPointPrevious());
        assertEquals(75, data.createSemester("2025.1").getTrainingPointPrevious()); // thêm kỳ ở giữa
        assertEquals(0, data.createSemester("2023.1").getTrainingPointPrevious());  // thêm kỳ cũ nhất

        // Nhập ĐRL kỳ này xong là có xác suất học bổng, không còn bị kẹt ở 0%
        added.setTrainingPointCurrent(88);
        ScholarshipResult res = estimator.evaluateKkht(3.50, added.getTrainingPointCurrent(),
            added.getTrainingPointPrevious(), data.getTrainingPointStrategy(), added);
        assertEquals(88, res.getCurrentTrainingPoint());
        assertTrue(res.getProbB() >= 70.0);
    }

    @Test
    @DisplayName("Hiệu chỉnh điểm chuẩn ngành ảnh hưởng tới xác suất KKHT và gợi ý lấy đúng hoạt động dự định")
    public void testCustomBenchmarkAndDynamicActionSuggestion() {
        Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 89, 90);
        sem.getActivities().add(new Activity("a1", "Hiến máu nhân đạo", 5, 4, "C4_HM", "2026-05-01", false, 2, ""));

        ScholarshipResult defaultRes = estimator.evaluateKkht(3.50, 89, 89,
            RegulationsConfig.TrainingPointStrategy.LOWER_OF_TWO_SEMESTERS, sem, 3.40, 85);
        ScholarshipResult stricterRes = estimator.evaluateKkht(3.50, 89, 89,
            RegulationsConfig.TrainingPointStrategy.LOWER_OF_TWO_SEMESTERS, sem, 3.70, 92);

        assertTrue(stricterRes.getProbB() < defaultRes.getProbB(), "Điểm chuẩn cao hơn phải làm giảm xác suất đạt Loại B");

        ScholarshipResult missingTpA = estimator.evaluateKkht(3.65, 89, 89,
            RegulationsConfig.TrainingPointStrategy.LOWER_OF_TWO_SEMESTERS, sem);
        assertTrue(missingTpA.getActionSuggestion().contains("Hiến máu nhân đạo"));
    }

    @Test
    @DisplayName("Tìm học kỳ liền trước có môn học không lấy nhầm kỳ cũ nhất")
    public void testFindPreviousSemesterWithCourses() {
        AppData data = new AppData();
        Semester s1 = new Semester("2024.2", "Kỳ 2024.2", 80, 80, 90);
        s1.getCourses().add(new Course("MI1111", "Giải tích I", 4, 30, 70, 8.0, 8.0, true));
        Semester s2 = new Semester("2025.1", "Kỳ 2025.1", 85, 80, 90);
        s2.getCourses().add(new Course("MI1121", "Giải tích II", 3, 30, 70, 8.5, 8.5, true));
        Semester s3 = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);

        data.getSemesters().add(s1);
        data.getSemesters().add(s2);
        data.getSemesters().add(s3);

        Semester prev = data.findPreviousSemesterWithCourses("2025.2");
        assertNotNull(prev);
        assertEquals("2025.1", prev.getId());
    }
}
