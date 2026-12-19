package vn.edu.hust.hobotracking.service;

import vn.edu.hust.hobotracking.config.RegulationsConfig;
import vn.edu.hust.hobotracking.model.Activity;
import vn.edu.hust.hobotracking.model.ScholarshipResult;
import vn.edu.hust.hobotracking.model.Semester;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * HÀM RIÊNG ƯỚC LƯỢNG XÁC SUẤT ĐẠT HỌC BỔNG VÀ ĐỐI CHIẾU TIÊU CHUẨN LOẠI A/B/C
 * 
 * Quy tắc:
 * 1. Nếu không đủ ngưỡng quy chế: Xác suất = 0%, chỉ rõ còn thiếu bao nhiêu điểm GPA và ĐRL.
 * 2. Nếu đủ ngưỡng: Tính theo mức vượt ngưỡng so với điểm sàn ngành giả định của các kỳ trước.
 * 3. Cho phép hiệu chỉnh bằng điểm chuẩn ngành các kỳ trước.
 * 4. Tự sinh lời kết luận và gợi ý hành động cụ thể từ các tiêu chí rèn luyện còn thiếu.
 */
public class ProbabilityEstimator {

    /**
     * Lấy điểm rèn luyện dùng để xét học bổng theo chiến lược cấu hình
     */
    public int resolveEffectiveTrainingPoint(int currentTp, int previousTp,
                                             RegulationsConfig.TrainingPointStrategy strategy) {
        if (strategy == null) {
            strategy = RegulationsConfig.DEFAULT_TP_STRATEGY;
        }
        switch (strategy) {
            case CURRENT_SEMESTER_ONLY:
                return currentTp;
            case AVERAGE_OF_TWO_SEMESTERS:
                return (int) Math.round((currentTp + previousTp) / 2.0);
            case LOWER_OF_TWO_SEMESTERS:
            default:
                return Math.min(currentTp, previousTp);
        }
    }

    /**
     * Ước lượng xác suất đạt học bổng theo ngưỡng quy chế và điểm chuẩn quá khứ
     * 
     * @param studentGpa GPA hiện tại của sinh viên
     * @param studentTp ĐRL hiệu dụng của sinh viên
     * @param minGpa Ngưỡng GPA quy chế tối thiểu
     * @param minTp Ngưỡng ĐRL quy chế tối thiểu
     * @param benchmarkGpa Điểm chuẩn GPA ngành kỳ trước (tùy chọn/giả định)
     * @param benchmarkTp Điểm chuẩn ĐRL ngành kỳ trước (tùy chọn/giả định)
     * @return Xác suất % [0 - 100]
     */
    public double estimateProbability(double studentGpa, int studentTp,
                                      double minGpa, int minTp,
                                      Double benchmarkGpa, Integer benchmarkTp) {
        // 1. Không đủ ngưỡng tối thiểu -> 0%
        if (studentGpa < minGpa || studentTp < minTp) {
            return 0.0;
        }

        double benchGpa = (benchmarkGpa != null && benchmarkGpa >= minGpa) ? benchmarkGpa : (minGpa + 0.15);
        int benchTp = (benchmarkTp != null && benchmarkTp >= minTp) ? benchmarkTp : (minTp + 3);

        // Đã đạt ngưỡng sàn, bắt đầu từ xác suất cơ bản 50%
        double gpaFactor;
        if (studentGpa >= benchGpa) {
            // Vượt điểm chuẩn ngành
            double gpaMargin = studentGpa - benchGpa;
            gpaFactor = 0.85 + Math.min(0.15, gpaMargin * 0.5); // lên đến 1.0 (100%)
        } else {
            // Nằm giữa ngưỡng sàn và điểm chuẩn ngành
            double range = benchGpa - minGpa;
            double progress = (range > 0) ? (studentGpa - minGpa) / range : 0.5;
            gpaFactor = 0.50 + progress * 0.35; // từ 50% -> 85%
        }

        double tpFactor;
        if (studentTp >= benchTp) {
            int tpMargin = studentTp - benchTp;
            tpFactor = 0.85 + Math.min(0.15, tpMargin * 0.03);
        } else {
            int range = benchTp - minTp;
            double progress = (range > 0) ? (double) (studentTp - minTp) / range : 0.5;
            tpFactor = 0.50 + progress * 0.35;
        }

        // Kết hợp 65% GPA và 35% ĐRL (do học bổng HUST xét GPA làm tiêu chí chính)
        double totalProb = (gpaFactor * 0.65 + tpFactor * 0.35) * 100.0;
        return CalculationService.round(Math.max(10.0, Math.min(99.0, totalProb)), 0);
    }

    /**
     * Đánh giá chi tiết học bổng KKHT (Loại A, B, C) cho sinh viên
     */
    public ScholarshipResult evaluateKkht(double studentGpa, int currentTp, int prevTp,
                                          RegulationsConfig.TrainingPointStrategy strategy,
                                          Semester currentSemester) {
        return evaluateKkht(studentGpa, currentTp, prevTp, strategy, currentSemester, null, null);
    }

    /**
     * Đánh giá chi tiết học bổng KKHT (Loại A, B, C) có hỗ trợ hiệu chỉnh điểm chuẩn ngành kỳ trước.
     * Điểm chuẩn tùy chỉnh được hiệu chỉnh theo độ lệch so với mốc tham chiếu mặc định (Loại B: 3.40 / 85đ).
     */
    public ScholarshipResult evaluateKkht(double studentGpa, int currentTp, int prevTp,
                                          RegulationsConfig.TrainingPointStrategy strategy,
                                          Semester currentSemester,
                                          Double customBenchmarkGpa, Integer customBenchmarkTp) {
        ScholarshipResult res = new ScholarshipResult();
        int effectiveTp = resolveEffectiveTrainingPoint(currentTp, prevTp, strategy);

        res.setCurrentGpa(studentGpa);
        res.setCurrentTrainingPoint(effectiveTp);

        // Ngưỡng quy chế
        RegulationsConfig.ScholarshipThreshold ruleA = RegulationsConfig.SCHOLARSHIP_TYPE_A;
        RegulationsConfig.ScholarshipThreshold ruleB = RegulationsConfig.SCHOLARSHIP_TYPE_B;
        RegulationsConfig.ScholarshipThreshold ruleC = RegulationsConfig.SCHOLARSHIP_TYPE_C;

        double gpaDelta = customBenchmarkGpa != null ? (customBenchmarkGpa - ruleB.getBenchmarkGpaAssumption()) : 0.0;
        int tpDelta = customBenchmarkTp != null ? (customBenchmarkTp - ruleB.getBenchmarkTrainingPointAssumption()) : 0;

        double benchGpaA = clamp(ruleA.getBenchmarkGpaAssumption() + gpaDelta, ruleA.getMinGpa(), 4.0);
        int benchTpA = clampInt(ruleA.getBenchmarkTrainingPointAssumption() + tpDelta, ruleA.getMinTrainingPoint(), RegulationsConfig.MAX_TRAINING_POINTS);

        double benchGpaB = clamp(ruleB.getBenchmarkGpaAssumption() + gpaDelta, ruleB.getMinGpa(), 4.0);
        int benchTpB = clampInt(ruleB.getBenchmarkTrainingPointAssumption() + tpDelta, ruleB.getMinTrainingPoint(), RegulationsConfig.MAX_TRAINING_POINTS);

        double benchGpaC = clamp(ruleC.getBenchmarkGpaAssumption() + gpaDelta, ruleC.getMinGpa(), 4.0);
        int benchTpC = clampInt(ruleC.getBenchmarkTrainingPointAssumption() + tpDelta, ruleC.getMinTrainingPoint(), RegulationsConfig.MAX_TRAINING_POINTS);

        // Đối chiếu Loại A
        res.setEligibleA_Gpa(studentGpa >= ruleA.getMinGpa());
        res.setEligibleA_Tp(effectiveTp >= ruleA.getMinTrainingPoint());
        res.setMissingA_Gpa(Math.max(0.0, CalculationService.round(ruleA.getMinGpa() - studentGpa, 2)));
        res.setMissingA_Tp(Math.max(0, ruleA.getMinTrainingPoint() - effectiveTp));
        res.setProbA(estimateProbability(studentGpa, effectiveTp, ruleA.getMinGpa(), ruleA.getMinTrainingPoint(),
                                          benchGpaA, benchTpA));

        // Đối chiếu Loại B
        res.setEligibleB_Gpa(studentGpa >= ruleB.getMinGpa());
        res.setEligibleB_Tp(effectiveTp >= ruleB.getMinTrainingPoint());
        res.setMissingB_Gpa(Math.max(0.0, CalculationService.round(ruleB.getMinGpa() - studentGpa, 2)));
        res.setMissingB_Tp(Math.max(0, ruleB.getMinTrainingPoint() - effectiveTp));
        res.setProbB(estimateProbability(studentGpa, effectiveTp, ruleB.getMinGpa(), ruleB.getMinTrainingPoint(),
                                          benchGpaB, benchTpB));

        // Đối chiếu Loại C
        res.setEligibleC_Gpa(studentGpa >= ruleC.getMinGpa());
        res.setEligibleC_Tp(effectiveTp >= ruleC.getMinTrainingPoint());
        res.setMissingC_Gpa(Math.max(0.0, CalculationService.round(ruleC.getMinGpa() - studentGpa, 2)));
        res.setMissingC_Tp(Math.max(0, ruleC.getMinTrainingPoint() - effectiveTp));
        res.setProbC(estimateProbability(studentGpa, effectiveTp, ruleC.getMinGpa(), ruleC.getMinTrainingPoint(),
                                          benchGpaC, benchTpC));

        // Xác định loại khả dĩ nhất
        if (res.getProbA() >= 50.0) {
            res.setMostLikelyLevel("A");
        } else if (res.getProbB() >= 50.0) {
            res.setMostLikelyLevel("B");
        } else if (res.getProbC() >= 50.0) {
            res.setMostLikelyLevel("C");
        } else {
            res.setMostLikelyLevel("Chưa đạt");
        }

        // Tự sinh lời kết luận (Conclusion): xét từ loại cao nhất xuống, vì đạt loại A thì cũng đủ B và C
        StringBuilder conclusion = new StringBuilder();
        if (res.getProbA() >= 70.0) {
            conclusion.append(String.format("Chúc mừng! Khả năng đạt học bổng Loại A của bạn rất cao (~%.0f%%). ", res.getProbA()));
        } else if (res.getProbA() > 0) {
            conclusion.append(String.format("GPA của bạn có khả năng đạt loại B tới %.0f%%, ", res.getProbB()));
            conclusion.append(String.format("tuy nhiên cơ hội đạt loại A chỉ khoảng %.0f%%. ", res.getProbA()));
        } else if (res.getProbB() >= 70.0) {
            conclusion.append(String.format("Khả năng đạt học bổng Loại B của bạn cao (~%.0f%%). ", res.getProbB()));
        } else if (res.getProbB() > 0) {
            conclusion.append(String.format("GPA của bạn có khả năng đạt loại C tới %.0f%%, ", res.getProbC()));
            conclusion.append(String.format("tuy nhiên cơ hội đạt loại B chỉ khoảng %.0f%%. ", res.getProbB()));
        } else if (res.getProbC() > 0) {
            conclusion.append(String.format("Bạn đang có cơ hội đạt học bổng Loại C (~%.0f%%). ", res.getProbC()));
        } else {
            conclusion.append("Hiện tại bạn chưa đủ điều kiện tối thiểu để xét học bổng KKHT. ");
        }

        // Bổ sung thông tin còn thiếu
        if (!res.isEligibleA_Tp() && res.isEligibleA_Gpa()) {
            conclusion.append(String.format("Điểm rèn luyện còn thiếu %d điểm để đủ loại A. ", res.getMissingA_Tp()));
        } else if (!res.isEligibleB_Tp() && res.isEligibleB_Gpa()) {
            conclusion.append(String.format("Điểm rèn luyện còn thiếu %d điểm để đủ loại B. ", res.getMissingB_Tp()));
        } else if (!res.isEligibleC_Gpa()) {
            conclusion.append(String.format("GPA còn thiếu %.2f điểm để chạm ngưỡng Loại C. ", res.getMissingC_Gpa()));
        }

        res.setConclusionText(conclusion.toString().trim());

        // Gợi ý hành động lấy từ các hoạt động rèn luyện còn thiếu (Chức năng 3)
        res.setActionSuggestion(generateActionSuggestion(res, currentSemester));

        return res;
    }

    /**
     * Tự động sinh gợi ý hành động thực tế từ Chức năng 3 (Điểm rèn luyện)
     */
    private String generateActionSuggestion(ScholarshipResult res, Semester semester) {
        String topActivityHint = buildSuggestedActivityHint(semester);
        if (res.getMissingA_Tp() > 0 && res.isEligibleA_Gpa()) {
            return String.format("Gợi ý hành động: Điểm rèn luyện còn thiếu %d điểm để đạt Loại A. %s",
                res.getMissingA_Tp(), topActivityHint);
        }
        if (res.getMissingB_Tp() > 0 && res.isEligibleB_Gpa()) {
            return String.format("Gợi ý hành động: Bổ sung ngay %d điểm rèn luyện để mở khóa học bổng Loại B. %s",
                res.getMissingB_Tp(), topActivityHint);
        }
        if (res.getMissingA_Gpa() > 0 && res.getMissingA_Gpa() <= 0.3) {
            return String.format("Gợi ý hành động: GPA chỉ cách Loại A %.2f điểm. Dùng tính năng 'Điểm cuối kỳ cần đạt' ở màn GPA để đặt mục tiêu cho các môn chưa thi.",
                res.getMissingA_Gpa());
        }
        return "Gợi ý hành động: Tiếp tục duy trì phong độ và hoàn thành đầy đủ bài tập về nhà đúng hạn để giữ vững GPA.";
    }

    private String buildSuggestedActivityHint(Semester semester) {
        if (semester != null && semester.getActivities() != null) {
            List<Activity> planned = new ArrayList<>();
            for (Activity act : semester.getActivities()) {
                if (!act.isParticipated()) {
                    planned.add(act);
                }
            }
            if (!planned.isEmpty()) {
                planned.sort(Comparator.comparingDouble(Activity::getEfficiency).reversed());
                Activity best = planned.get(0);
                return String.format("Ưu tiên tham gia \"%s\" (+%dđ) ở mục Điểm rèn luyện.",
                    best.getName(), best.getPoints());
            }
        }
        return "Hãy tham gia thêm hoạt động ngoại khóa phù hợp ở mục Điểm rèn luyện để cộng thêm điểm.";
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
