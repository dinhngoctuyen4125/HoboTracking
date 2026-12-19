package vn.edu.hust.hobotracking.model;

/**
 * Model Hoạt động ngoại khóa / rèn luyện
 */
public class Activity {
    private String id;
    private String name;              // Ví dụ: Hội thảo tăng cường kĩ năng mềm - SESIKO JOBFAIR
    private int points;               // Điểm cộng (ví dụ: +3, +4, +6)
    private int criteriaGroupId;      // Nhóm tiêu chí (1 đến 5)
    private String criterionSubCode;  // Mã tiêu chí cụ thể (để kiểm tra trùng lặp tiêu chí)
    private String date;              // Ngày diễn ra (YYYY-MM-DD hoặc T4/2026)
    private boolean participated;     // true: Đã tham gia (cộng điểm), false: Dự định (chưa cộng điểm)
    private int estimatedHours;       // Thời gian ước tính (giờ) - dùng để gợi ý hoạt động ít tốn thời gian, nhiều điểm
    private String description;
    private Integer creditedPoints;   // Số điểm thực sự đã cộng vào ĐRL (null: dữ liệu cũ chưa ghi nhận)

    public Activity() {
    }

    public Activity(String id, String name, int points, int criteriaGroupId, String criterionSubCode,
                    String date, boolean participated, int estimatedHours, String description) {
        this.id = id;
        this.name = name;
        this.points = points;
        this.criteriaGroupId = criteriaGroupId;
        this.criterionSubCode = criterionSubCode;
        this.date = date;
        this.participated = participated;
        this.estimatedHours = estimatedHours;
        this.description = description;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public int getCriteriaGroupId() { return criteriaGroupId; }
    public void setCriteriaGroupId(int criteriaGroupId) { this.criteriaGroupId = criteriaGroupId; }

    public String getCriterionSubCode() { return criterionSubCode; }
    public void setCriterionSubCode(String criterionSubCode) { this.criterionSubCode = criterionSubCode; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public boolean isParticipated() { return participated; }
    public void setParticipated(boolean participated) { this.participated = participated; }

    public int getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(int estimatedHours) { this.estimatedHours = estimatedHours; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    /**
     * Số điểm hoạt động này thực sự đã cộng vào ĐRL; là phần được trừ lại khi hủy tham gia hoặc xóa.
     * Dữ liệu cũ không lưu giá trị này thì coi như đã cộng đủ điểm.
     */
    public int getCreditedPoints() {
        if (!participated) return 0;
        return creditedPoints != null ? creditedPoints : points;
    }
    public void setCreditedPoints(Integer creditedPoints) { this.creditedPoints = creditedPoints; }

    /**
     * Hiệu suất điểm trên thời gian (points / hour) để thuật toán gợi ý ưu tiên
     */
    public double getEfficiency() {
        if (estimatedHours <= 0) return points * 2.0;
        return (double) points / estimatedHours;
    }
}
