package vn.edu.hust.hobotracking.model;

/**
 * Model Chương học và mức độ hiểu bài (0 - 100%)
 */
public class Chapter {
    private String id;
    private String name; // Ví dụ: "Chương I: Đạo hàm riêng", "Chương II: Phép chiếu"
    private double understandingLevel; // 0.0 - 100.0%

    public Chapter() {
    }

    public Chapter(String id, String name, double understandingLevel) {
        this.id = id;
        this.name = name;
        this.understandingLevel = Math.max(0.0, Math.min(100.0, understandingLevel));
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getUnderstandingLevel() { return understandingLevel; }
    public void setUnderstandingLevel(double understandingLevel) {
        this.understandingLevel = Math.max(0.0, Math.min(100.0, understandingLevel));
    }
}
