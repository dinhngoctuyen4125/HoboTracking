package vn.edu.hust.hobotracking.config;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * LỚP CẤU HÌNH QUY CHẾ DUY NHẤT CỦA ỨNG DỤNG "HOBO TRACKING"
 * 
 * Toàn bộ hằng số quy chế, thang điểm, ngưỡng học bổng KKHT loại A/B/C và các nhóm điểm rèn luyện
 * được tập trung tại file này để dễ dàng chỉnh sửa, cấu hình và bảo trì.
 * Các giá trị mặc định được ghi chú rõ ràng là "(giả định)" theo yêu cầu đề bài.
 */
public final class RegulationsConfig {

    private RegulationsConfig() {
        // Ngăn chặn khởi tạo lớp tiện ích tĩnh
    }

    // =========================================================================
    // 1. THANG ĐIỂM VÀ QUY ĐỔI ĐIỂM HỌC PHẦN (THANG 10 -> ĐIỂM CHỮ -> THANG 4)
    // =========================================================================
    public static class GradeConversionRule {
        private final String letterGrade;
        private final double minScore; // cận dưới (bao gồm)
        private final double maxScore; // cận trên (bao gồm)
        private final double gpa4;      // điểm thang 4 tương ứng

        public GradeConversionRule(String letterGrade, double minScore, double maxScore, double gpa4) {
            this.letterGrade = letterGrade;
            this.minScore = minScore;
            this.maxScore = maxScore;
            this.gpa4 = gpa4;
        }

        public String getLetterGrade() { return letterGrade; }
        public double getMinScore() { return minScore; }
        public double getMaxScore() { return maxScore; }
        public double getGpa4() { return gpa4; }
    }

    /**
     * Bảng quy đổi điểm mặc định theo quy chế HUST:
     * A+ (9.5 - 10.0) = 4.0
     * A  (8.5 - 9.4)  = 4.0
     * B+ (8.0 - 8.4)  = 3.5
     * B  (7.0 - 7.9)  = 3.0
     * C+ (6.5 - 6.9)  = 2.5
     * C  (5.5 - 6.4)  = 2.0
     * D+ (5.0 - 5.4)  = 1.5
     * D  (4.0 - 4.9)  = 1.0
     * F  (< 4.0)      = 0.0
     */
    public static final List<GradeConversionRule> GRADE_CONVERSION_TABLE = List.of(
        new GradeConversionRule("A+", 9.5, 10.0, 4.0),
        new GradeConversionRule("A",  8.5, 9.49, 4.0),
        new GradeConversionRule("B+", 8.0, 8.49, 3.5),
        new GradeConversionRule("B",  7.0, 7.99, 3.0),
        new GradeConversionRule("C+", 6.5, 6.99, 2.5),
        new GradeConversionRule("C",  5.5, 6.49, 2.0),
        new GradeConversionRule("D+", 5.0, 5.49, 1.5),
        new GradeConversionRule("D",  4.0, 4.99, 1.0),
        new GradeConversionRule("F",  0.0, 3.99, 0.0)
    );

    // =========================================================================
    // 2. NGƯỠNG ĐIỀU KIỆN HỌC BỔNG KHUYẾN KHÍCH HỌC TẬP (KKHT)
    // Toàn bộ các giá trị này là (giả định)
    // =========================================================================
    public static class ScholarshipThreshold {
        private final String level; // "A", "B", "C"
        private final String displayName; // "Loại A (Xuất sắc)", "Loại B (Giỏi)", "Loại C (Khá)"
        private final double minGpa;
        private final int minTrainingPoint;
        private final double benchmarkGpaAssumption; // Ngưỡng điểm ngành giả định các kỳ trước
        private final int benchmarkTrainingPointAssumption;

        public ScholarshipThreshold(String level, String displayName, double minGpa, int minTrainingPoint,
                                    double benchmarkGpaAssumption, int benchmarkTrainingPointAssumption) {
            this.level = level;
            this.displayName = displayName;
            this.minGpa = minGpa;
            this.minTrainingPoint = minTrainingPoint;
            this.benchmarkGpaAssumption = benchmarkGpaAssumption;
            this.benchmarkTrainingPointAssumption = benchmarkTrainingPointAssumption;
        }

        public String getLevel() { return level; }
        public String getDisplayName() { return displayName; }
        public double getMinGpa() { return minGpa; }
        public int getMinTrainingPoint() { return minTrainingPoint; }
        public double getBenchmarkGpaAssumption() { return benchmarkGpaAssumption; }
        public int getBenchmarkTrainingPointAssumption() { return benchmarkTrainingPointAssumption; }
    }

    // Ngưỡng xét tối thiểu mặc định (giả định)
    public static final ScholarshipThreshold SCHOLARSHIP_TYPE_A = new ScholarshipThreshold(
        "A", "Loại A (Xuất sắc - giả định)", 3.60, 90, 3.75, 92
    );

    public static final ScholarshipThreshold SCHOLARSHIP_TYPE_B = new ScholarshipThreshold(
        "B", "Loại B (Giỏi - giả định)", 3.20, 80, 3.40, 85
    );

    public static final ScholarshipThreshold SCHOLARSHIP_TYPE_C = new ScholarshipThreshold(
        "C", "Loại C (Khá - giả định)", 2.50, 70, 2.80, 75
    );

    public static final List<ScholarshipThreshold> SCHOLARSHIP_THRESHOLDS = List.of(
        SCHOLARSHIP_TYPE_A,
        SCHOLARSHIP_TYPE_B,
        SCHOLARSHIP_TYPE_C
    );

    // =========================================================================
    // 3. CƠ CHẾ LẤY ĐIỂM RÈN LUYỆN XÉT HỌC BỔNG KKHT
    // Mặc định: Lấy giá trị thấp hơn của 2 kỳ (kỳ này và kỳ trước)
    // =========================================================================
    // "alternate" là tên tương ứng trong file sao lưu của bản PWA (pwa/js/config.js)
    public enum TrainingPointStrategy {
        @SerializedName(value = "LOWER_OF_TWO_SEMESTERS", alternate = "LOWER_OF_TWO")
        LOWER_OF_TWO_SEMESTERS("Thấp hơn của 2 kỳ (Mặc định - giả định)"),
        @SerializedName(value = "AVERAGE_OF_TWO_SEMESTERS", alternate = "AVERAGE")
        AVERAGE_OF_TWO_SEMESTERS("Trung bình cộng 2 kỳ (giả định)"),
        @SerializedName(value = "CURRENT_SEMESTER_ONLY", alternate = "CURRENT")
        CURRENT_SEMESTER_ONLY("Chỉ lấy kỳ này (giả định)");

        private final String description;
        TrainingPointStrategy(String description) { this.description = description; }
        public String getDescription() { return description; }
    }

    public static final TrainingPointStrategy DEFAULT_TP_STRATEGY = TrainingPointStrategy.LOWER_OF_TWO_SEMESTERS;

    // =========================================================================
    // 4. 5 NHÓM ĐIỂM RÈN LUYỆN VÀ ĐIỂM TỐI ĐA (TỔNG = 100 ĐIỂM)
    // Toàn bộ tên nhóm và điểm tối đa là (giả định)
    // =========================================================================
    public static class CriteriaGroupConfig {
        private final int id;
        private final String name;
        private final int maxScore;
        private final String description;

        public CriteriaGroupConfig(int id, String name, int maxScore, String description) {
            this.id = id;
            this.name = name;
            this.maxScore = maxScore;
            this.description = description;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public int getMaxScore() { return maxScore; }
        public String getDescription() { return description; }
    }

    public static final List<CriteriaGroupConfig> CRITERIA_GROUPS = List.of(
        new CriteriaGroupConfig(1, "Điểm học tập", 20, "Ý thức học tập, nghiên cứu khoa học và thi cử (giả định tối đa 20đ)"),
        new CriteriaGroupConfig(2, "Tổ chức kỷ luật", 25, "Ý thức chấp hành nội quy, quy chế trường lớp (giả định tối đa 25đ)"),
        new CriteriaGroupConfig(3, "HĐ Chính trị - XH", 20, "Tham gia hoạt động chính trị - xã hội, Đoàn - Hội (giả định tối đa 20đ)"),
        new CriteriaGroupConfig(4, "Ý thức công dân", 20, "Phẩm chất công dân và quan hệ cộng đồng (giả định tối đa 20đ)"),
        new CriteriaGroupConfig(5, "Văn hóa - thể thao", 15, "Hoạt động văn nghệ, thể thao và kỹ năng mềm (giả định tối đa 15đ)")
    );

    // =========================================================================
    // 5. CÁC HẰNG SỐ RÀNG BUỘC NHẬP LIỆU
    // =========================================================================
    public static final double MIN_GRADE = 0.0;
    public static final double MAX_GRADE = 10.0;
    public static final int MIN_CREDITS = 1;
    public static final int MAX_CREDITS = 24;
    public static final double TOTAL_WEIGHT_PERCENT = 100.0;
    public static final int MAX_TRAINING_POINTS = 100;
}
