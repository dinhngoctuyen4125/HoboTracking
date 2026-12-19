package vn.edu.hust.hobotracking;

import vn.edu.hust.hobotracking.config.RegulationsConfig;
import vn.edu.hust.hobotracking.model.Course;
import vn.edu.hust.hobotracking.model.ScholarshipResult;
import vn.edu.hust.hobotracking.model.Semester;
import vn.edu.hust.hobotracking.service.CalculationService;
import vn.edu.hust.hobotracking.service.ProbabilityEstimator;

import java.util.List;
import java.util.Map;

/**
 * Trình chạy kiểm thử độc lập (Không cần Maven / JUnit bên ngoài)
 * Chạy toàn diện cả 4 chức năng: Tính điểm, GPA, Điểm CK cần đạt, Đối chiếu học bổng, Xác suất & Kết luận.
 */
public class StandaloneTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("   BỘ KIỂM THỬ TỰ ĐỘNG TOÀN DIỆN - HOBO TRACKING (HUST)");
        System.out.println("==================================================================");

        CalculationService calcService = new CalculationService();
        ProbabilityEstimator probEstimator = new ProbabilityEstimator();

        // ------------------ NHÓM 1: TÍNH ĐIỂM & GPA ------------------
        test("1. Tính điểm học phần 30-70 (Wireframe 1: Giải tích II 10.0 & 6.0)", () -> {
            double s = calcService.calculateCourseScore10(10.0, 30.0, 6.0, 70.0);
            assertEq(7.20, s, 0.01);
        });

        test("2. Tính điểm học phần 40-60 (Wireframe 1: Hóa hữu cơ 9.5 & 9.0)", () -> {
            double s = calcService.calculateCourseScore10(9.5, 40.0, 9.0, 60.0);
            assertEq(9.20, s, 0.01);
        });

        test("3. Quy đổi thang chữ & thang 4.0 chuẩn quy chế", () -> {
            assertEq("A+", calcService.convertToLetterGrade(9.6));
            assertEq(4.0, calcService.convertToGrade4(9.6), 0.001);
            assertEq("B", calcService.convertToLetterGrade(7.2));
            assertEq(3.0, calcService.convertToGrade4(7.2), 0.001);
            assertEq("F", calcService.convertToLetterGrade(3.5));
            assertEq(0.0, calcService.convertToGrade4(3.5), 0.001);
        });

        test("4. Tính GPA kỳ (loại trừ môn không tính GPA)", () -> {
            Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
            Course c1 = new Course("MI1121", "Giải tích II", 3, 30.0, 70.0, 10.0, 6.0, true);
            Course c2 = new Course("CH2011", "Hoá hữu cơ", 3, 40.0, 60.0, 9.5, 9.0, true);
            Course c3 = new Course("QP101", "GDQP", 1, 50.0, 50.0, 9.0, 9.0, false);
            sem.getCourses().addAll(List.of(c1, c2, c3));

            double gpa = calcService.calculateSemesterGpa(sem);
            assertEq(3.50, gpa, 0.01);
        });

        test("5. Tính điểm cuối kỳ cần đạt & cảnh báo không khả thi (>10đ)", () -> {
            Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
            Course c1 = new Course("MI1121", "Giải tích II", 3, 30.0, 70.0, 10.0, 6.0, true);
            Course c2 = new Course("ME2016E", "Vẽ kỹ thuật", 3, 50.0, 50.0, 8.0, null, true);
            sem.getCourses().addAll(List.of(c1, c2));

            Map<String, Double> req = calcService.calculateRequiredFinalExamGrades(sem, 3.50);
            assertEq(9.0, req.get("ME2016E"), 0.1);

            Map<String, Double> impossible = calcService.calculateRequiredFinalExamGrades(sem, 4.0);
            assertEq(-1.0, impossible.get("ME2016E"), 0.001);
        });

        test("6. Chế độ dự báo What-if: Giả định điểm CK", () -> {
            Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
            Course c1 = new Course("MI1121", "Giải tích II", 3, 30.0, 70.0, 10.0, 6.0, true);
            Course c2 = new Course("ME2016E", "Vẽ kỹ thuật", 3, 50.0, 50.0, 9.0, null, true);
            sem.getCourses().addAll(List.of(c1, c2));

            double simGpa = calcService.simulateGpaWithHypotheticalFinalGrade(sem, 9.0);
            assertEq(3.50, simGpa, 0.01);
        });

        test("6b. THAY ĐỔI 2 (Prototype v2): Thử Kịch bản xấu - Mô phỏng rủi ro tụt điểm", () -> {
            Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 85, 90);
            Course c1 = new Course("MI1121", "Giải tích II", 3, 30.0, 70.0, 10.0, 6.0, true);
            Course c2 = new Course("ME2016E", "Vẽ kỹ thuật", 3, 50.0, 50.0, 9.0, 8.0, true);
            sem.getCourses().addAll(List.of(c1, c2));

            CalculationService.WorstCaseSimulationResult worst = calcService.simulateWorstCase(sem, "ME2016E", "D");
            if (worst == null || worst.getDroppedGpa() >= 3.0) {
                throw new AssertionError("Kịch bản xấu phải tính ra GPA bị tụt mạnh khi bị điểm D!");
            }
        });

        test("7. Kiểm tra ràng buộc nhập liệu (0-10, tín chỉ > 0, tổng trọng số 100%)", () -> {
            boolean caughtScore = false;
            try { CalculationService.validateScore(10.5, "Điểm"); } catch (IllegalArgumentException e) { caughtScore = true; }
            boolean caughtCredits = false;
            try { CalculationService.validateCredits(0); } catch (IllegalArgumentException e) { caughtCredits = true; }
            boolean caughtWeights = false;
            try { CalculationService.validateWeights(30.0, 60.0); } catch (IllegalArgumentException e) { caughtWeights = true; }

            if (!caughtScore || !caughtCredits || !caughtWeights) {
                throw new AssertionError("Ràng buộc kiểm tra không hoạt động đúng!");
            }
        });

        // ------------------ NHÓM 2: HỌC BỔNG & ĐIỂM RÈN LUYỆN ------------------
        test("8. Chiến lược lấy ĐRL từ 2 kỳ (Thấp hơn của 2 kỳ, trung bình cộng, kỳ này)", () -> {
            int minVal = probEstimator.resolveEffectiveTrainingPoint(89, 85, RegulationsConfig.TrainingPointStrategy.LOWER_OF_TWO_SEMESTERS);
            assertEq(85, minVal);

            int avgVal = probEstimator.resolveEffectiveTrainingPoint(89, 85, RegulationsConfig.TrainingPointStrategy.AVERAGE_OF_TWO_SEMESTERS);
            assertEq(87, avgVal);

            int curVal = probEstimator.resolveEffectiveTrainingPoint(89, 85, RegulationsConfig.TrainingPointStrategy.CURRENT_SEMESTER_ONLY);
            assertEq(89, curVal);
        });

        test("9. Ước lượng xác suất học bổng (ProbabilityEstimator) - Không đủ ngưỡng = 0%", () -> {
            // Loại A: Cần GPA >= 3.6 và ĐRL >= 90. Hiện tại GPA 3.6 nhưng ĐRL 89 -> Thiếu ĐRL -> 0%
            double prob = probEstimator.estimateProbability(3.60, 89, 3.60, 90, 3.75, 92);
            assertEq(0.0, prob, 0.001);
        });

        test("10. Ước lượng xác suất học bổng khi vượt ngưỡng - Cơ hội cao (> 70%)", () -> {
            // Loại B: Cần GPA >= 3.2 và ĐRL >= 80. Hiện tại GPA 3.6, ĐRL 89 -> Đạt và vượt -> > 70%
            double prob = probEstimator.estimateProbability(3.60, 89, 3.20, 80, 3.40, 85);
            if (prob < 70.0) throw new AssertionError("Xác suất phải >= 70% khi vượt ngưỡng điểm chuẩn");
        });

        test("11. Đánh giá KKHT chi tiết, đối chiếu tick/chéo và tự sinh lời kết luận", () -> {
            Semester sem = new Semester("2025.2", "Kỳ 2025.2", 89, 89, 90);
            ScholarshipResult res = probEstimator.evaluateKkht(3.60, 89, 89,
                RegulationsConfig.TrainingPointStrategy.LOWER_OF_TWO_SEMESTERS, sem);

            // Kiểm tra dấu tick / chéo
            if (!res.isEligibleA_Gpa() || res.isEligibleA_Tp()) {
                throw new AssertionError("Loại A phải đủ GPA và thiếu ĐRL!");
            }
            if (!res.isEligibleB_Gpa() || !res.isEligibleB_Tp()) {
                throw new AssertionError("Loại B phải đủ cả GPA và ĐRL!");
            }

            // Kiểm tra lời kết luận tự sinh
            if (!res.getConclusionText().contains("thiếu 1 điểm")) {
                throw new AssertionError("Lời kết luận phải báo rõ thiếu 1 điểm rèn luyện!");
            }
        });

        System.out.println("==================================================================");
        System.out.printf(" TỔNG KẾT: %d passed, %d failed\n", passed, failed);
        System.out.println("==================================================================");
        if (failed == 0) {
            System.out.println(">>> CHÚC MỪNG! TOÀN BỘ 11/11 BÀI KIỂM THỬ ĐÃ PASS 100%! <<<");
        }
    }

    private static void test(String name, Runnable testFn) {
        try {
            testFn.run();
            System.out.println("  [PASS] " + name);
            passed++;
        } catch (Throwable t) {
            System.err.println("  [FAIL] " + name + ": " + t.getMessage());
            failed++;
        }
    }

    private static void assertEq(double expected, double actual, double delta) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError(String.format("Kỳ vọng %.3f nhưng thực tế nhận %.3f", expected, actual));
        }
    }

    private static void assertEq(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(String.format("Kỳ vọng '%s' nhưng thực tế nhận '%s'", expected, actual));
        }
    }
}
