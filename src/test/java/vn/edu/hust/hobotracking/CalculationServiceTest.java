package vn.edu.hust.hobotracking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import vn.edu.hust.hobotracking.config.RegulationsConfig;
import vn.edu.hust.hobotracking.model.Activity;
import vn.edu.hust.hobotracking.model.Course;
import vn.edu.hust.hobotracking.model.Semester;
import vn.edu.hust.hobotracking.service.CalculationService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test kiểm tra toàn bộ logic tính toán:
 * 1. Điểm học phần thang 10 theo các trọng số (30-70, 40-60, 50-50).
 * 2. Quy đổi thang chữ & thang 4.0.
 * 3. Tính GPA kỳ & CPA tích lũy với cờ tính vào GPA.
 * 4. Điểm cuối kỳ cần đạt theo mục tiêu.
 * 5. Chế độ dự báo What-if.
 * 6. Kiểm tra ràng buộc nhập liệu (0-10, tín chỉ > 0, tổng trọng số 100%).
 */
public class CalculationServiceTest {

    private CalculationService service;

    @BeforeEach
    public void setUp() {
        service = new CalculationService();
    }

    @Test
    @DisplayName("Test tính điểm học phần thang 10 theo trọng số 30-70")
    public void testCalculateCourseScore10_30_70() {
        // Giải tích II: ĐQT 10.0 (30%), ĐCK 6.0 (70%) => 10*0.3 + 6*0.7 = 3.0 + 4.2 = 7.20
        double score = service.calculateCourseScore10(10.0, 30.0, 6.0, 70.0);
        assertEquals(7.20, score, 0.001);
    }

    @Test
    @DisplayName("Test tính điểm học phần thang 10 theo trọng số 40-60")
    public void testCalculateCourseScore10_40_60() {
        // Hóa hữu cơ: ĐQT 9.5 (40%), ĐCK 9.0 (60%) => 9.5*0.4 + 9.0*0.6 = 3.8 + 5.4 = 9.20
        double score = service.calculateCourseScore10(9.5, 40.0, 9.0, 60.0);
        assertEquals(9.20, score, 0.001);
    }

    @Test
    @DisplayName("Test tính điểm học phần thang 10 theo trọng số 50-50")
    public void testCalculateCourseScore10_50_50() {
        // TN Hóa hữu cơ: ĐQT 9.0 (50%), ĐCK 9.0 (50%) => 9.0
        double score = service.calculateCourseScore10(9.0, 50.0, 9.0, 50.0);
        assertEquals(9.00, score, 0.001);
    }

    @Test
    @DisplayName("Test quy đổi điểm thang 10 sang thang chữ và thang 4.0")
    public void testGradeConversions() {
        // A+ (9.5 - 10.0) -> 4.0
        assertEquals("A+", service.convertToLetterGrade(9.6));
        assertEquals(4.0, service.convertToGrade4(9.6));

        // A (8.5 - 9.4) -> 4.0
        assertEquals("A", service.convertToLetterGrade(9.2));
        assertEquals(4.0, service.convertToGrade4(9.2));

        // B+ (8.0 - 8.4) -> 3.5
        assertEquals("B+", service.convertToLetterGrade(8.2));
        assertEquals(3.5, service.convertToGrade4(8.2));

        // B (7.0 - 7.9) -> 3.0
        assertEquals("B", service.convertToLetterGrade(7.2));
        assertEquals(3.0, service.convertToGrade4(7.2));

        // C+ (6.5 - 6.9) -> 2.5
        assertEquals("C+", service.convertToLetterGrade(6.7));
        assertEquals(2.5, service.convertToGrade4(6.7));

        // C (5.5 - 6.4) -> 2.0
        assertEquals("C", service.convertToLetterGrade(5.8));
        assertEquals(2.0, service.convertToGrade4(5.8));

        // D+ (5.0 - 5.4) -> 1.5
        assertEquals("D+", service.convertToLetterGrade(5.2));
        assertEquals(1.5, service.convertToGrade4(5.2));

        // D (4.0 - 4.9) -> 1.0
        assertEquals("D", service.convertToLetterGrade(4.5));
        assertEquals(1.0, service.convertToGrade4(4.5));

        // F (< 4.0) -> 0.0
        assertEquals("F", service.convertToLetterGrade(3.5));
        assertEquals(0.0, service.convertToGrade4(3.5));
    }

    @Test
    @DisplayName("Test tính GPA học kỳ chính xác theo các môn và tín chỉ")
    public void testCalculateSemesterGpa() {
        Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);

        // Môn 1: 3 tín chỉ, ĐHP 7.2 (B = 3.0) -> 3 * 3.0 = 9.0
        Course c1 = new Course("MI1121", "Giải tích II", 3, 30.0, 70.0, 10.0, 6.0, true);
        // Môn 2: 3 tín chỉ, ĐHP 9.2 (A = 4.0) -> 3 * 4.0 = 12.0
        Course c2 = new Course("CH2011", "Hoá hữu cơ", 3, 40.0, 60.0, 9.5, 9.0, true);
        // Môn 3: 1 tín chỉ, không tính GPA (countInGpa = false)
        Course c3 = new Course("QP101", "Giáo dục quốc phòng", 1, 50.0, 50.0, 9.0, 9.0, false);

        sem.getCourses().addAll(List.of(c1, c2, c3));

        // Tổng tín chỉ tính GPA = 3 + 3 = 6
        // Tổng điểm = 9.0 + 12.0 = 21.0 => GPA = 21.0 / 6 = 3.50
        double gpa = service.calculateSemesterGpa(sem);
        assertEquals(3.50, gpa, 0.001);
    }

    @Test
    @DisplayName("Test tính CPA tích lũy nhiều kỳ")
    public void testCalculateCumulativeCpa() {
        Semester s1 = new Semester("2024.1", "Kỳ 2024.1", 80, 80, 90);
        Course c1 = new Course("MI1111", "Giải tích I", 4, 30.0, 70.0, 8.5, 8.5, true); // ĐHP 8.5 (A=4.0), 4*4=16
        s1.getCourses().add(c1);

        Semester s2 = new Semester("2024.2", "Kỳ 2024.2", 85, 80, 90);
        Course c2 = new Course("MI1121", "Giải tích II", 4, 30.0, 70.0, 7.0, 7.0, true); // ĐHP 7.0 (B=3.0), 4*3=12
        s2.getCourses().add(c2);

        // Tổng tín chỉ = 8, tổng điểm = 28 => CPA = 28 / 8 = 3.50
        double cpa = service.calculateCumulativeCpa(List.of(s1, s2));
        assertEquals(3.50, cpa, 0.001);
    }

    @Test
    @DisplayName("Test tính điểm cuối kỳ cần đạt và cảnh báo không khả thi")
    public void testCalculateRequiredFinalExamGrades() {
        Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);

        // Môn đã có điểm: 3 tín chỉ, ĐHP 7.2 (B = 3.0), 3*3 = 9
        Course c1 = new Course("MI1121", "Giải tích II", 3, 30.0, 70.0, 10.0, 6.0, true);

        // Môn chưa có điểm CK: 3 tín chỉ, ĐQT 8.0, trọng số 50-50
        Course c2 = new Course("ME2016E", "Vẽ kỹ thuật", 3, 50.0, 50.0, 8.0, null, true);

        sem.getCourses().addAll(List.of(c1, c2));

        // Mục tiêu GPA = 3.50. Tổng tín chỉ = 6. Cần 3.5 * 6 = 21 điểm.
        // Môn 1 có 9 điểm => Môn 2 cần 12 điểm / 3 = 4.0 thang 4 (tức là loại A >= 8.5 thang 10).
        // Với ĐQT = 8.0, trọng số 50-50: ĐHP >= 8.5 => 8.0*0.5 + ĐCK*0.5 >= 8.5 => 4.0 + 0.5*ĐCK >= 8.5 => ĐCK >= 9.0.
        Map<String, Double> required = service.calculateRequiredFinalExamGrades(sem, 3.50);
        assertNotNull(required.get("ME2016E"));
        assertEquals(9.0, required.get("ME2016E"), 0.1);

        // Test mục tiêu không thể đạt: GPA 4.0 (cần c1 có 4.0 nhưng c1 chỉ có 3.0 nên môn c2 dù được 10 điểm cũng không bù nổi)
        Map<String, Double> impossible = service.calculateRequiredFinalExamGrades(sem, 4.0);
        assertEquals(-1.0, impossible.get("ME2016E")); // Báo rõ không thể đạt
    }

    @Test
    @DisplayName("Test chế độ dự báo What-if: Nếu được X điểm cuối kỳ thì GPA bằng bao nhiêu")
    public void testSimulateWhatIf() {
        Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
        Course c1 = new Course("MI1121", "Giải tích II", 3, 30.0, 70.0, 10.0, 6.0, true); // Đã có ĐCK = 6.0
        Course c2 = new Course("ME2016E", "Vẽ kỹ thuật", 3, 50.0, 50.0, 9.0, null, true); // Chưa có ĐCK

        sem.getCourses().addAll(List.of(c1, c2));

        // Giả sử môn chưa thi được 9.0 điểm cuối kỳ:
        // c2 có ĐHP = 9.0*0.5 + 9.0*0.5 = 9.0 (A = 4.0 thang 4)
        // c1 có ĐHP = 10*0.3 + 6*0.7 = 7.2 (B = 3.0 thang 4)
        // GPA = (3*3.0 + 3*4.0) / 6 = 3.50
        double simGpa = service.simulateGpaWithHypotheticalFinalGrade(sem, 9.0);
        assertEquals(3.50, simGpa, 0.001);
    }

    @Test
    @DisplayName("Test kiểm tra ràng buộc nhập liệu (Validation)")
    public void testValidationRules() {
        // Điểm < 0 hoặc > 10 phải throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> CalculationService.validateScore(-1.0, "Điểm"));
        assertThrows(IllegalArgumentException.class, () -> CalculationService.validateScore(10.5, "Điểm"));

        // Tín chỉ <= 0 phải throw
        assertThrows(IllegalArgumentException.class, () -> CalculationService.validateCredits(0));

        // Tổng trọng số != 100% hoặc trọng số âm phải throw
        assertThrows(IllegalArgumentException.class, () -> CalculationService.validateWeights(40.0, 50.0));
        assertThrows(IllegalArgumentException.class, () -> CalculationService.validateWeights(-20.0, 120.0));

        // GPA phải trong [0.0 - 4.0], ĐRL phải trong [0 - 100]
        assertThrows(IllegalArgumentException.class, () -> CalculationService.validateGpa(4.5, "GPA"));
        assertThrows(IllegalArgumentException.class, () -> CalculationService.validateGpa(-0.1, "GPA"));
        assertThrows(IllegalArgumentException.class, () -> CalculationService.validateTrainingPoint(101, "ĐRL"));
        assertThrows(IllegalArgumentException.class, () -> CalculationService.validateTrainingPoint(-5, "ĐRL"));
    }

    @Test
    @DisplayName("Tính điểm CK cần đạt không bị sai lệch bởi môn chưa có ĐQT và không chia cho 0")
    public void testRequiredFinalIgnoresMissingMidtermAndZeroFinalWeight() {
        Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
        Course graded = new Course("MI1121", "Giải tích II", 3, 30.0, 70.0, 10.0, 6.0, true); // B = 3.0
        Course pending = new Course("ME2016E", "Vẽ kỹ thuật", 3, 50.0, 50.0, 8.0, null, true);
        Course clonedNoMidterm = new Course("PH1026", "Vật lý II", 3, 30.0, 70.0, null, null, true);
        sem.getCourses().addAll(List.of(graded, pending, clonedNoMidterm));

        // Môn chưa có ĐQT phải được bỏ qua, nên ME2016E vẫn chỉ cần 9.0 (không bị tính gánh thêm 3 TC)
        Map<String, Double> required = service.calculateRequiredFinalExamGrades(sem, 3.50);
        assertEquals(9.0, required.get("ME2016E"), 0.1);
        assertFalse(required.containsKey("PH1026"));

        // Môn có trọng số CK = 0 không được gây chia cho 0
        Semester zeroFinalSem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
        zeroFinalSem.getCourses().add(new Course("PE101", "Thực hành", 2, 100.0, 0.0, 9.0, null, true));
        Map<String, Double> zeroFinalReq = service.calculateRequiredFinalExamGrades(zeroFinalSem, 3.60);
        assertEquals(0.0, zeroFinalReq.get("PE101"), 0.001);
    }

    @Test
    @DisplayName("Kịch bản xấu không tính môn chưa có điểm là F và báo đúng khi vẫn giữ được Loại A")
    public void testSimulateWorstCaseAccuracy() {
        Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
        Course c1 = new Course("IT1110", "Tin học", 4, 30.0, 70.0, 9.5, 9.5, true); // A = 4.0
        Course c2 = new Course("CH2012", "TN Hóa", 1, 50.0, 50.0, 9.0, 9.0, true);  // A = 4.0
        Course ungraded = new Course("ME2016E", "Vẽ kỹ thuật", 3, 50.0, 50.0, null, null, true);
        sem.getCourses().addAll(List.of(c1, c2, ungraded));

        // Nếu CH2012 (1 TC) bị C (2.0): (4*4.0 + 1*2.0) / 5 = 18/5 = 3.60 -> vẫn đủ ngưỡng Loại A
        CalculationService.WorstCaseSimulationResult res = service.simulateWorstCase(sem, "CH2012", "C");
        assertNotNull(res);
        assertEquals(3.60, res.getDroppedGpa(), 0.001);
        assertTrue(res.getLostScholarship().contains("Vẫn đủ ngưỡng học bổng Loại A"));
    }

    @Test
    @DisplayName("Phân bổ điểm 5 nhóm ĐRL không cộng trùng hoạt động và tổng khớp đúng điểm hiện tại")
    public void testCriteriaGroupScoresNoDoubleCounting() {
        Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
        Activity a1 = new Activity("a1", "Hội thảo", 3, 5, "C5_1", "2026-04-10", true, 2, "");
        a1.setCreditedPoints(3);
        Activity dup = new Activity("a2", "Trùng tiêu chí", 6, 5, "C5_1", "2026-04-11", true, 2, "");
        dup.setCreditedPoints(0);
        sem.getActivities().addAll(List.of(a1, dup));

        Map<Integer, Integer> scores = service.calculateCriteriaGroupScores(sem);
        int sum = scores.values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(89, sum);
        for (RegulationsConfig.CriteriaGroupConfig cfg : RegulationsConfig.CRITERIA_GROUPS) {
            int val = scores.get(cfg.getId());
            assertTrue(val >= 0 && val <= cfg.getMaxScore());
        }
    }
}
