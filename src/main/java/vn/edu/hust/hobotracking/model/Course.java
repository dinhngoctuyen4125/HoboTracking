package vn.edu.hust.hobotracking.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model Môn học (dùng chung cho Công cụ tính GPA và Theo dõi tiến độ)
 */
public class Course {
    private String code;         // Ví dụ: MI1121, ME2016E
    private String name;         // Ví dụ: Giải tích II, Vẽ kỹ thuật
    private int credits;         // Số tín chỉ: 2, 3, 4,...
    private double midtermWeight;// Trọng số quá trình, e.g. 30, 40, 50 (tổng 100)
    private double finalWeight;  // Trọng số cuối kỳ, e.g. 70, 60, 50 (tổng 100)
    private Double midtermGrade; // Điểm quá trình (0.0 - 10.0)
    private Double finalGrade;   // Điểm cuối kỳ thực tế (null nếu chưa có)
    private Double expectedFinalGrade; // Điểm cuối kỳ dự kiến nếu chưa thi
    private boolean countInGpa;  // Cờ tính vào GPA (mặc định: true)

    private List<Chapter> chapters = new ArrayList<>();
    private List<Homework> homeworks = new ArrayList<>();

    public Course() {
        this.countInGpa = true;
    }

    public Course(String code, String name, int credits, double midtermWeight, double finalWeight,
                  Double midtermGrade, Double finalGrade, boolean countInGpa) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.midtermWeight = midtermWeight;
        this.finalWeight = finalWeight;
        this.midtermGrade = midtermGrade;
        this.finalGrade = finalGrade;
        this.countInGpa = countInGpa;
        this.chapters = new ArrayList<>();
        this.homeworks = new ArrayList<>();
    }

    // Getters and Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public double getMidtermWeight() { return midtermWeight; }
    public void setMidtermWeight(double midtermWeight) { this.midtermWeight = midtermWeight; }

    public double getFinalWeight() { return finalWeight; }
    public void setFinalWeight(double finalWeight) { this.finalWeight = finalWeight; }

    public Double getMidtermGrade() { return midtermGrade; }
    public void setMidtermGrade(Double midtermGrade) { this.midtermGrade = midtermGrade; }

    public Double getFinalGrade() { return finalGrade; }
    public void setFinalGrade(Double finalGrade) { this.finalGrade = finalGrade; }

    public Double getExpectedFinalGrade() { return expectedFinalGrade; }
    public void setExpectedFinalGrade(Double expectedFinalGrade) { this.expectedFinalGrade = expectedFinalGrade; }

    public boolean isCountInGpa() { return countInGpa; }
    public void setCountInGpa(boolean countInGpa) { this.countInGpa = countInGpa; }

    public List<Chapter> getChapters() { return chapters; }
    public void setChapters(List<Chapter> chapters) { this.chapters = chapters; }

    public List<Homework> getHomeworks() { return homeworks; }
    public void setHomeworks(List<Homework> homeworks) { this.homeworks = homeworks; }

    /**
     * Lấy điểm cuối kỳ hiệu dụng (điểm thật nếu đã có, hoặc điểm dự kiến)
     */
    public Double getEffectiveFinalGrade() {
        if (finalGrade != null) {
            return finalGrade;
        }
        return expectedFinalGrade;
    }

    /**
     * Mức hiểu bài trung bình của các chương (0.0 - 100.0%)
     */
    public double getAverageUnderstanding() {
        if (chapters == null || chapters.isEmpty()) return 0.0;
        double sum = 0.0;
        for (Chapter ch : chapters) {
            sum += ch.getUnderstandingLevel();
        }
        return sum / chapters.size();
    }

    /**
     * Số bài tập về nhà chưa hoàn thành
     */
    public int getPendingHomeworkCount() {
        if (homeworks == null) return 0;
        int count = 0;
        for (Homework hw : homeworks) {
            if (!hw.isCompleted()) count++;
        }
        return count;
    }
}
