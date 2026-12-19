package vn.edu.hust.hobotracking.model;

import vn.edu.hust.hobotracking.config.RegulationsConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Model Học kỳ (chứa các môn học, hoạt động ngoại khóa, điểm rèn luyện)
 */
public class Semester {
    private String id;                       // Ví dụ: "2025.2", "2025.1", "2024.2"
    private String name;                     // Ví dụ: "Kỳ 2025.2"
    private int trainingPointCurrent;        // Điểm rèn luyện kỳ này (ví dụ: 89)
    private int trainingPointPrevious;       // Điểm rèn luyện kỳ trước (ví dụ: 85)
    private int targetTrainingPoint;         // Điểm rèn luyện mục tiêu (ví dụ: 90)

    private List<Course> courses = new ArrayList<>();
    private List<Activity> activities = new ArrayList<>();
    private List<String> notifications = new ArrayList<>();

    public Semester() {
        this.targetTrainingPoint = 90;
    }

    public Semester(String id, String name, int trainingPointCurrent, int trainingPointPrevious, int targetTrainingPoint) {
        this.id = id;
        this.name = name;
        this.trainingPointCurrent = trainingPointCurrent;
        this.trainingPointPrevious = trainingPointPrevious;
        this.targetTrainingPoint = targetTrainingPoint;
        this.courses = new ArrayList<>();
        this.activities = new ArrayList<>();
        this.notifications = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getTrainingPointCurrent() { return trainingPointCurrent; }
    public void setTrainingPointCurrent(int trainingPointCurrent) { this.trainingPointCurrent = trainingPointCurrent; }

    public int getTrainingPointPrevious() { return trainingPointPrevious; }
    public void setTrainingPointPrevious(int trainingPointPrevious) { this.trainingPointPrevious = trainingPointPrevious; }

    public int getTargetTrainingPoint() { return targetTrainingPoint; }
    public void setTargetTrainingPoint(int targetTrainingPoint) { this.targetTrainingPoint = targetTrainingPoint; }

    public List<Course> getCourses() { return courses; }
    public void setCourses(List<Course> courses) { this.courses = courses; }

    public List<Activity> getActivities() { return activities; }
    public void setActivities(List<Activity> activities) { this.activities = activities; }

    public List<String> getNotifications() { return notifications; }
    public void setNotifications(List<String> notifications) { this.notifications = notifications; }

    /**
     * Ghi nhận tham gia hoạt động và cộng ĐRL (không vượt quá mức tối đa).
     *
     * @param countPoints false nếu hoạt động không được tính điểm (trùng tiêu chí, nhóm đã đầy)
     * @return số điểm thực sự được cộng
     */
    public int joinActivity(Activity activity, boolean countPoints) {
        int room = Math.max(0, RegulationsConfig.MAX_TRAINING_POINTS - trainingPointCurrent);
        int credited = countPoints ? Math.min(activity.getPoints(), room) : 0;
        activity.setParticipated(true);
        activity.setCreditedPoints(credited);
        trainingPointCurrent += credited;
        return credited;
    }

    /**
     * Hủy tham gia hoạt động, chỉ trừ lại đúng số điểm đã cộng trước đó.
     */
    public void leaveActivity(Activity activity) {
        trainingPointCurrent = Math.max(0, trainingPointCurrent - activity.getCreditedPoints());
        activity.setParticipated(false);
        activity.setCreditedPoints(null);
    }
}
