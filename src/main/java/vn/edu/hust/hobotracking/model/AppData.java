package vn.edu.hust.hobotracking.model;

import vn.edu.hust.hobotracking.config.RegulationsConfig;
import java.util.ArrayList;
import java.util.List;

/**
 * Root Data Container chứa toàn bộ dữ liệu ứng dụng lưu offline
 */
public class AppData {
    private String currentSemesterId;
    private RegulationsConfig.TrainingPointStrategy trainingPointStrategy = RegulationsConfig.DEFAULT_TP_STRATEGY;
    private List<Semester> semesters = new ArrayList<>();
    private List<Scholarship> scholarships = new ArrayList<>();

    public AppData() {
        this.currentSemesterId = "2025.2";
    }

    public String getCurrentSemesterId() { return currentSemesterId; }
    public void setCurrentSemesterId(String currentSemesterId) { this.currentSemesterId = currentSemesterId; }

    public RegulationsConfig.TrainingPointStrategy getTrainingPointStrategy() {
        if (trainingPointStrategy == null) {
            trainingPointStrategy = RegulationsConfig.DEFAULT_TP_STRATEGY;
        }
        return trainingPointStrategy;
    }
    public void setTrainingPointStrategy(RegulationsConfig.TrainingPointStrategy trainingPointStrategy) {
        this.trainingPointStrategy = trainingPointStrategy;
    }

    public List<Semester> getSemesters() { return semesters; }
    public void setSemesters(List<Semester> semesters) { this.semesters = semesters; }

    public List<Scholarship> getScholarships() { return scholarships; }
    public void setScholarships(List<Scholarship> scholarships) { this.scholarships = scholarships; }

    /**
     * Kiểm tra mã học kỳ đã tồn tại chưa (mã học kỳ là khóa chính trong SQLite)
     */
    public boolean hasSemester(String semesterId) {
        if (semesters == null) return false;
        for (Semester s : semesters) {
            if (s.getId().equalsIgnoreCase(semesterId)) return true;
        }
        return false;
    }

    /**
     * Tạo học kỳ mới (chưa thêm vào danh sách) với ĐRL kỳ trước lấy từ học kỳ liền trước.
     * Nếu để 0 thì cách xét "thấp hơn của 2 kỳ" luôn cho ĐRL hiệu dụng bằng 0, tức xác suất học bổng 0%.
     */
    public Semester createSemester(String semesterId) {
        Semester previous = findPreviousSemester(semesterId);
        int previousPoints = previous != null ? previous.getTrainingPointCurrent() : 0;
        return new Semester(semesterId, "Kỳ " + semesterId, 0, previousPoints, 90);
    }

    /**
     * Học kỳ gần nhất đứng trước mã đã cho (mã dạng "2025.2" nên so sánh chuỗi đúng thứ tự thời gian)
     */
    public Semester findPreviousSemester(String semesterId) {
        Semester previous = null;
        if (semesters == null) return null;
        for (Semester s : semesters) {
            if (s.getId().compareTo(semesterId) < 0
                && (previous == null || s.getId().compareTo(previous.getId()) > 0)) {
                previous = s;
            }
        }
        return previous;
    }

    /**
     * Học kỳ gần nhất đứng trước mã đã cho và có ít nhất 1 môn học (fallback sang kỳ khác mới nhất có môn học)
     */
    public Semester findPreviousSemesterWithCourses(String semesterId) {
        if (semesters == null) return null;
        Semester previous = null;
        Semester latestOther = null;
        for (Semester s : semesters) {
            if (s.getId().equalsIgnoreCase(semesterId) || s.getCourses() == null || s.getCourses().isEmpty()) {
                continue;
            }
            if (s.getId().compareTo(semesterId) < 0
                && (previous == null || s.getId().compareTo(previous.getId()) > 0)) {
                previous = s;
            }
            if (latestOther == null || s.getId().compareTo(latestOther.getId()) > 0) {
                latestOther = s;
            }
        }
        return previous != null ? previous : latestOther;
    }

    /**
     * Lấy học kỳ hiện tại
     */
    public Semester getCurrentSemester() {
        if (semesters == null || semesters.isEmpty()) return null;
        for (Semester s : semesters) {
            if (s.getId().equalsIgnoreCase(currentSemesterId)) {
                return s;
            }
        }
        return semesters.get(0);
    }
}
