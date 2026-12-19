package vn.edu.hust.hobotracking.service;

import vn.edu.hust.hobotracking.config.RegulationsConfig;
import vn.edu.hust.hobotracking.model.Activity;
import vn.edu.hust.hobotracking.model.Course;
import vn.edu.hust.hobotracking.model.Semester;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service xử lý toàn bộ logic tính toán điểm học phần, quy đổi điểm, tính GPA kỳ, CPA tích lũy
 * và tính điểm cuối kỳ cần đạt theo mục tiêu.
 */
public class CalculationService {

    /**
     * Tính điểm học phần thang 10:
     * ĐHP = ĐQT * trọng số QT + ĐCK * trọng số CK (tổng trọng số = 100%)
     */
    public double calculateCourseScore10(double midtermGrade, double midtermWeight,
                                         double finalGrade, double finalWeight) {
        validateScore(midtermGrade, "Điểm quá trình");
        validateScore(finalGrade, "Điểm cuối kỳ");
        validateWeights(midtermWeight, finalWeight);

        double score = (midtermGrade * midtermWeight + finalGrade * finalWeight) / 100.0;
        return round(score, 2);
    }

    /**
     * Quy đổi điểm học phần thang 10 sang điểm chữ (A+, A, B+, B, C+, C, D+, D, F)
     */
    public String convertToLetterGrade(double score10) {
        double clamped = Math.max(0.0, Math.min(10.0, round(score10, 1)));
        for (RegulationsConfig.GradeConversionRule rule : RegulationsConfig.GRADE_CONVERSION_TABLE) {
            if (clamped >= rule.getMinScore() && clamped <= rule.getMaxScore()) {
                return rule.getLetterGrade();
            }
        }
        return score10 < 4.0 ? "F" : "A+";
    }

    /**
     * Quy đổi điểm học phần thang 10 sang thang 4.0
     */
    public double convertToGrade4(double score10) {
        double clamped = Math.max(0.0, Math.min(10.0, round(score10, 1)));
        for (RegulationsConfig.GradeConversionRule rule : RegulationsConfig.GRADE_CONVERSION_TABLE) {
            if (clamped >= rule.getMinScore() && clamped <= rule.getMaxScore()) {
                return rule.getGpa4();
            }
        }
        return 0.0;
    }

    /**
     * Tính điểm thang 4 cho một môn học cụ thể (dùng điểm thật hoặc điểm dự kiến)
     */
    public double getCourseGrade4(Course course) {
        Double effectiveFinal = course.getEffectiveFinalGrade();
        if (effectiveFinal == null || course.getMidtermGrade() == null) {
            return 0.0;
        }
        double score10 = calculateCourseScore10(
            course.getMidtermGrade(), course.getMidtermWeight(),
            effectiveFinal, course.getFinalWeight()
        );
        return convertToGrade4(score10);
    }

    /**
     * Tính điểm thang 10 cho một môn học cụ thể
     */
    public Double getCourseScore10(Course course) {
        Double effectiveFinal = course.getEffectiveFinalGrade();
        if (effectiveFinal == null || course.getMidtermGrade() == null) {
            return null;
        }
        return calculateCourseScore10(
            course.getMidtermGrade(), course.getMidtermWeight(),
            effectiveFinal, course.getFinalWeight()
        );
    }

    /**
     * Tính GPA của một học kỳ (chỉ tính môn có cờ "tính vào GPA")
     */
    public double calculateSemesterGpa(Semester semester) {
        if (semester == null || semester.getCourses() == null || semester.getCourses().isEmpty()) {
            return 0.0;
        }

        double totalGradePoints = 0.0;
        int totalCredits = 0;

        for (Course course : semester.getCourses()) {
            if (course.isCountInGpa()) {
                Double effectiveFinal = course.getEffectiveFinalGrade();
                if (course.getMidtermGrade() != null && effectiveFinal != null) {
                    double gpa4 = getCourseGrade4(course);
                    totalGradePoints += gpa4 * course.getCredits();
                    totalCredits += course.getCredits();
                }
            }
        }

        if (totalCredits == 0) return 0.0;
        return round(totalGradePoints / totalCredits, 2);
    }

    /**
     * Tính CPA tích lũy qua tất cả các học kỳ
     */
    public double calculateCumulativeCpa(List<Semester> semesters) {
        if (semesters == null || semesters.isEmpty()) return 0.0;

        double totalGradePoints = 0.0;
        int totalCredits = 0;

        for (Semester sem : semesters) {
            if (sem.getCourses() != null) {
                for (Course course : sem.getCourses()) {
                    if (course.isCountInGpa()) {
                        Double effectiveFinal = course.getEffectiveFinalGrade();
                        if (course.getMidtermGrade() != null && effectiveFinal != null) {
                            double gpa4 = getCourseGrade4(course);
                            totalGradePoints += gpa4 * course.getCredits();
                            totalCredits += course.getCredits();
                        }
                    }
                }
            }
        }

        if (totalCredits == 0) return 0.0;
        return round(totalGradePoints / totalCredits, 2);
    }

    /**
     * Tính tổng số tín chỉ tích lũy (các môn có điểm và có cờ tính GPA)
     */
    public int calculateCumulativeCredits(List<Semester> semesters) {
        if (semesters == null) return 0;
        int totalCredits = 0;
        for (Semester sem : semesters) {
            if (sem.getCourses() != null) {
                for (Course course : sem.getCourses()) {
                    if (course.isCountInGpa() && course.getMidtermGrade() != null && course.getEffectiveFinalGrade() != null) {
                        totalCredits += course.getCredits();
                    }
                }
            }
        }
        return totalCredits;
    }

    /**
     * Thống kê phân bố điểm chữ (A+, A, B+, B, C+, C, D+, D, F) trong một học kỳ
     */
    public Map<String, Integer> calculateGradeDistribution(Semester semester) {
        Map<String, Integer> dist = new java.util.LinkedHashMap<>();
        for (RegulationsConfig.GradeConversionRule rule : RegulationsConfig.GRADE_CONVERSION_TABLE) {
            dist.put(rule.getLetterGrade(), 0);
        }
        if (semester == null || semester.getCourses() == null) return dist;
        for (Course c : semester.getCourses()) {
            Double s10 = getCourseScore10(c);
            if (s10 != null) {
                String letter = convertToLetterGrade(s10);
                dist.put(letter, dist.getOrDefault(letter, 0) + 1);
            }
        }
        return dist;
    }

    /**
     * Tính điểm cuối kỳ tối thiểu cần đạt cho từng môn chưa có điểm để đạt GPA mục tiêu
     * Trả về Map<Mã môn học, Điểm CK tối thiểu cần đạt (hoặc -1 nếu không thể đạt)>
     */
    public Map<String, Double> calculateRequiredFinalExamGrades(Semester semester, double targetGpa) {
        Map<String, Double> result = new HashMap<>();
        if (semester == null || semester.getCourses() == null) return result;

        List<Course> unGradedCourses = new ArrayList<>();

        int totalCredits = 0;
        double currentPoints = 0.0;

        for (Course c : semester.getCourses()) {
            if (c.isCountInGpa() && c.getMidtermGrade() != null) {
                totalCredits += c.getCredits();
                if (c.getFinalGrade() != null) {
                    currentPoints += getCourseGrade4(c) * c.getCredits();
                } else {
                    unGradedCourses.add(c);
                }
            }
        }

        if (totalCredits == 0 || unGradedCourses.isEmpty()) {
            return result;
        }

        // Điểm quy đổi còn thiếu: requiredPoints = targetGpa * totalCredits - currentPoints
        double requiredPoints = targetGpa * totalCredits - currentPoints;
        int unGradedCredits = unGradedCourses.stream().mapToInt(Course::getCredits).sum();

        if (unGradedCredits == 0) return result;

        // Điểm thang 4 trung bình cần đạt cho các môn chưa thi
        double requiredGpa4Average = requiredPoints / unGradedCredits;

        for (Course c : unGradedCourses) {
            // Tìm điểm thang 10 học phần tối thiểu để đạt requiredGpa4Average
            double minScore10 = findMinScore10ForGpa4(requiredGpa4Average);
            if (minScore10 > 10.0) {
                result.put(c.getCode(), -1.0);
                continue;
            }
            if (c.getFinalWeight() <= 0.0) {
                double midOnlyScore = (c.getMidtermGrade() * c.getMidtermWeight()) / 100.0;
                result.put(c.getCode(), midOnlyScore >= minScore10 ? 0.0 : -1.0);
                continue;
            }
            // ĐHP = ĐQT * wQT + ĐCK * wCK -> ĐCK = (ĐHP * 100 - ĐQT * wQT) / wCK
            double requiredFinal = (minScore10 * 100.0 - c.getMidtermGrade() * c.getMidtermWeight()) / c.getFinalWeight();
            requiredFinal = round(requiredFinal, 1);

            if (requiredFinal > 10.0) {
                result.put(c.getCode(), -1.0); // Không khả thi (> 10.0)
            } else {
                result.put(c.getCode(), Math.max(0.0, requiredFinal));
            }
        }

        return result;
    }

    /**
     * THAY ĐỔI 2 (Prototype v2): Thử Kịch bản xấu - Mô phỏng rủi ro
     */
    public WorstCaseSimulationResult simulateWorstCase(Semester semester, String targetCourseCode, String lowGradeType) {
        if (semester == null || semester.getCourses() == null) return null;

        double assignedGpa4 = 2.0; // Điểm C
        if ("D".equalsIgnoreCase(lowGradeType)) assignedGpa4 = 1.0;
        else if ("F".equalsIgnoreCase(lowGradeType)) assignedGpa4 = 0.0;

        double totalGradePoints = 0.0;
        int totalCredits = 0;
        String courseName = targetCourseCode;

        for (Course c : semester.getCourses()) {
            if (!c.isCountInGpa()) continue;
            if (c.getCode().equalsIgnoreCase(targetCourseCode)) {
                courseName = c.getName();
                totalCredits += c.getCredits();
                totalGradePoints += assignedGpa4 * c.getCredits();
            } else if (c.getMidtermGrade() != null && c.getEffectiveFinalGrade() != null) {
                totalCredits += c.getCredits();
                totalGradePoints += getCourseGrade4(c) * c.getCredits();
            }
        }

        if (totalCredits == 0) return null;
        double droppedGpa = round(totalGradePoints / totalCredits, 2);

        String lostScholarship;
        if (droppedGpa < 2.50) lostScholarship = "Mất TOÀN BỘ học bổng (GPA < 2.50)";
        else if (droppedGpa < 3.20) lostScholarship = "Mất học bổng Loại B, tụt xuống Loại C";
        else if (droppedGpa < 3.60) lostScholarship = "Mất học bổng Loại A, tụt xuống Loại B";
        else lostScholarship = "Vẫn đủ ngưỡng học bổng Loại A (GPA >= 3.60)";

        return new WorstCaseSimulationResult(courseName, droppedGpa, lostScholarship);
    }

    public static class WorstCaseSimulationResult {
        private final String courseName;
        private final double droppedGpa;
        private final String lostScholarship;

        public WorstCaseSimulationResult(String courseName, double droppedGpa, String lostScholarship) {
            this.courseName = courseName;
            this.droppedGpa = droppedGpa;
            this.lostScholarship = lostScholarship;
        }

        public String getCourseName() { return courseName; }
        public double getDroppedGpa() { return droppedGpa; }
        public String getLostScholarship() { return lostScholarship; }
    }

    /**
     * Chế độ What-if: "Nếu được X điểm cuối kỳ thì GPA kỳ bằng bao nhiêu"
     */
    public double simulateGpaWithHypotheticalFinalGrade(Semester semester, double hypotheticalFinalGrade) {
        if (semester == null || semester.getCourses() == null) return 0.0;

        double totalGradePoints = 0.0;
        int totalCredits = 0;

        for (Course course : semester.getCourses()) {
            if (course.isCountInGpa() && course.getMidtermGrade() != null) {
                double finalToUse = course.getFinalGrade() != null ? course.getFinalGrade() : hypotheticalFinalGrade;
                double score10 = calculateCourseScore10(
                    course.getMidtermGrade(), course.getMidtermWeight(),
                    finalToUse, course.getFinalWeight()
                );
                double gpa4 = convertToGrade4(score10);
                totalGradePoints += gpa4 * course.getCredits();
                totalCredits += course.getCredits();
            }
        }

        if (totalCredits == 0) return 0.0;
        return round(totalGradePoints / totalCredits, 2);
    }

    /**
     * Tìm điểm học phần thang 10 nhỏ nhất để có điểm thang 4 tương ứng
     */
    private double findMinScore10ForGpa4(double targetGpa4) {
        if (targetGpa4 > 4.0) return 10.1; // Bất khả thi
        if (targetGpa4 > 3.5) return 8.5;  // A
        if (targetGpa4 > 3.0) return 8.0;  // B+
        if (targetGpa4 > 2.5) return 7.0;  // B
        if (targetGpa4 > 2.0) return 6.5;  // C+
        if (targetGpa4 > 1.5) return 5.5;  // C
        if (targetGpa4 > 1.0) return 5.0;  // D+
        if (targetGpa4 > 0.0) return 4.0;  // D
        return 0.0;
    }

    /**
     * Phân bổ điểm rèn luyện kỳ hiện tại vào 5 nhóm tiêu chí mà không cộng trùng điểm hoạt động.
     * Tổng điểm 5 nhóm luôn bằng đúng trainingPointCurrent (tối đa 100) và không nhóm nào vượt trần.
     */
    public Map<Integer, Integer> calculateCriteriaGroupScores(Semester semester) {
        Map<Integer, Integer> scores = new LinkedHashMap<>();
        for (RegulationsConfig.CriteriaGroupConfig cfg : RegulationsConfig.CRITERIA_GROUPS) {
            scores.put(cfg.getId(), 0);
        }
        if (semester == null) return scores;

        int totalTp = Math.max(0, Math.min(RegulationsConfig.MAX_TRAINING_POINTS, semester.getTrainingPointCurrent()));
        if (totalTp == 0) return scores;

        Map<Integer, Integer> activityCreditedByGroup = new HashMap<>();
        int totalActivityCredited = 0;
        if (semester.getActivities() != null) {
            for (Activity act : semester.getActivities()) {
                if (act.isParticipated()) {
                    int credited = Math.max(0, act.getCreditedPoints());
                    if (credited > 0 && scores.containsKey(act.getCriteriaGroupId())) {
                        activityCreditedByGroup.merge(act.getCriteriaGroupId(), credited, Integer::sum);
                        totalActivityCredited += credited;
                    }
                }
            }
        }

        int allocated = 0;
        if (totalActivityCredited <= totalTp) {
            for (RegulationsConfig.CriteriaGroupConfig cfg : RegulationsConfig.CRITERIA_GROUPS) {
                int actPts = Math.min(cfg.getMaxScore(), activityCreditedByGroup.getOrDefault(cfg.getId(), 0));
                scores.put(cfg.getId(), actPts);
                allocated += actPts;
            }
        }

        int remaining = totalTp - allocated;
        int totalRoom = 0;
        for (RegulationsConfig.CriteriaGroupConfig cfg : RegulationsConfig.CRITERIA_GROUPS) {
            totalRoom += cfg.getMaxScore() - scores.get(cfg.getId());
        }
        if (remaining <= 0 || totalRoom <= 0) return scores;

        // Phân bổ phần điểm nền theo tỷ lệ phần trần còn lại (largest remainder) để tổng khớp tuyệt đối
        Map<Integer, Double> remainders = new HashMap<>();
        int distributed = 0;
        for (RegulationsConfig.CriteriaGroupConfig cfg : RegulationsConfig.CRITERIA_GROUPS) {
            int room = cfg.getMaxScore() - scores.get(cfg.getId());
            if (room <= 0) {
                remainders.put(cfg.getId(), -1.0);
                continue;
            }
            double exact = (double) remaining * room / totalRoom;
            int floor = Math.min(room, (int) Math.floor(exact));
            scores.put(cfg.getId(), scores.get(cfg.getId()) + floor);
            distributed += floor;
            remainders.put(cfg.getId(), exact - floor);
        }

        int leftover = remaining - distributed;
        if (leftover > 0) {
            List<RegulationsConfig.CriteriaGroupConfig> sorted = new ArrayList<>(RegulationsConfig.CRITERIA_GROUPS);
            sorted.sort(Comparator.comparingDouble(
                (RegulationsConfig.CriteriaGroupConfig cfg) -> remainders.getOrDefault(cfg.getId(), -1.0)
            ).reversed());
            for (RegulationsConfig.CriteriaGroupConfig cfg : sorted) {
                if (leftover <= 0) break;
                int cur = scores.get(cfg.getId());
                if (cur < cfg.getMaxScore()) {
                    scores.put(cfg.getId(), cur + 1);
                    leftover--;
                }
            }
        }

        return scores;
    }

    // =========================================================================
    // VALIDATION HELPERS
    // =========================================================================
    public static void validateScore(double score, String fieldName) {
        if (Double.isNaN(score) || score < RegulationsConfig.MIN_GRADE || score > RegulationsConfig.MAX_GRADE) {
            throw new IllegalArgumentException(fieldName + " phải nằm trong thang [0.0 - 10.0] (giá trị: " + score + ")");
        }
    }

    public static void validateGpa(double gpa, String fieldName) {
        if (Double.isNaN(gpa) || gpa < 0.0 || gpa > 4.0) {
            throw new IllegalArgumentException(fieldName + " phải nằm trong thang [0.0 - 4.0] (giá trị: " + gpa + ")");
        }
    }

    public static void validateTrainingPoint(int tp, String fieldName) {
        if (tp < 0 || tp > RegulationsConfig.MAX_TRAINING_POINTS) {
            throw new IllegalArgumentException(fieldName + " phải nằm trong khoảng [0 - "
                + RegulationsConfig.MAX_TRAINING_POINTS + "] (giá trị: " + tp + ")");
        }
    }

    public static void validateCredits(int credits) {
        if (credits < RegulationsConfig.MIN_CREDITS || credits > RegulationsConfig.MAX_CREDITS) {
            throw new IllegalArgumentException("Số tín chỉ phải nằm trong khoảng ["
                + RegulationsConfig.MIN_CREDITS + " - " + RegulationsConfig.MAX_CREDITS + "] (giá trị: " + credits + ")");
        }
    }

    public static void validateWeights(double w1, double w2) {
        if (Double.isNaN(w1) || Double.isNaN(w2) || w1 < 0.0 || w2 < 0.0) {
            throw new IllegalArgumentException("Trọng số quá trình và cuối kỳ không được âm.");
        }
        if (Math.abs((w1 + w2) - RegulationsConfig.TOTAL_WEIGHT_PERCENT) > 0.001) {
            throw new IllegalArgumentException("Tổng trọng số quá trình và cuối kỳ phải bằng 100% (hiện tại: " + (w1 + w2) + "%)");
        }
    }

    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
}
