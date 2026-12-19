package vn.edu.hust.hobotracking.model;

/**
 * Model Học bổng
 */
public class Scholarship {
    private String id;
    private String name;                   // Tên học bổng
    private String deadline;               // Hạn nộp, ví dụ: "T4/2026", "2026-04-30"
    private double minGpa;                 // Điều kiện GPA tối thiểu
    private int minTrainingPoint;          // Điều kiện ĐRL tối thiểu
    private String description;            // Mô tả
    private boolean isAutoKkht;            // Có phải học bổng KKHT xét tự động không
    private double estimatedProbability;   // Khả năng đạt (%)
    private Double historicalCutoffGpa;    // Ngưỡng điểm chuẩn ngành kỳ trước (tùy chọn)
    private Integer historicalCutoffTp;    // Ngưỡng ĐRL ngành kỳ trước (tùy chọn)
    private java.util.List<ScholarshipDocument> documents = new java.util.ArrayList<>();

    public java.util.List<ScholarshipDocument> getDocuments() {
        if (documents == null) documents = new java.util.ArrayList<>();
        return documents;
    }
    public void setDocuments(java.util.List<ScholarshipDocument> documents) { this.documents = documents; }

    public Scholarship() {
    }

    public Scholarship(String id, String name, String deadline, double minGpa, int minTrainingPoint,
                       String description, boolean isAutoKkht) {
        this.id = id;
        this.name = name;
        this.deadline = deadline;
        this.minGpa = minGpa;
        this.minTrainingPoint = minTrainingPoint;
        this.description = description;
        this.isAutoKkht = isAutoKkht;
        this.estimatedProbability = 0.0;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public double getMinGpa() { return minGpa; }
    public void setMinGpa(double minGpa) { this.minGpa = minGpa; }

    public int getMinTrainingPoint() { return minTrainingPoint; }
    public void setMinTrainingPoint(int minTrainingPoint) { this.minTrainingPoint = minTrainingPoint; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isAutoKkht() { return isAutoKkht; }
    public void setAutoKkht(boolean autoKkht) { isAutoKkht = autoKkht; }

    public double getEstimatedProbability() { return estimatedProbability; }
    public void setEstimatedProbability(double estimatedProbability) {
        this.estimatedProbability = Math.max(0.0, Math.min(100.0, estimatedProbability));
    }

    public Double getHistoricalCutoffGpa() { return historicalCutoffGpa; }
    public void setHistoricalCutoffGpa(Double historicalCutoffGpa) { this.historicalCutoffGpa = historicalCutoffGpa; }

    public Integer getHistoricalCutoffTp() { return historicalCutoffTp; }
    public void setHistoricalCutoffTp(Integer historicalCutoffTp) { this.historicalCutoffTp = historicalCutoffTp; }
}
