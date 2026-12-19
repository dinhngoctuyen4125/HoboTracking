package vn.edu.hust.hobotracking.service;

import vn.edu.hust.hobotracking.model.Course;
import vn.edu.hust.hobotracking.model.Homework;
import vn.edu.hust.hobotracking.model.Scholarship;
import vn.edu.hust.hobotracking.model.Semester;

import java.util.ArrayList;
import java.util.List;

/**
 * Service quản lý thông báo cục bộ và nhắc hạn nộp:
 * - Nhắc bài tập về nhà trước hạn 1 ngày hoặc quá hạn
 * - Nhắc hạn nộp học bổng
 */
public class NotificationService {

    public static class NotificationItem {
        private final String title;
        private final String message;
        private final String type; // "WARNING", "INFO", "DEADLINE"

        public NotificationItem(String title, String message, String type) {
            this.title = title;
            this.message = message;
            this.type = type;
        }

        public String getTitle() { return title; }
        public String getMessage() { return message; }
        public String getType() { return type; }
    }

    /**
     * Quét và tạo danh sách thông báo nhắc hạn bài tập và học bổng
     */
    public List<NotificationItem> scanUpcomingDeadlines(Semester semester, List<Scholarship> scholarships) {
        List<NotificationItem> items = new ArrayList<>();

        if (semester != null && semester.getCourses() != null) {
            for (Course course : semester.getCourses()) {
                if (course.getHomeworks() != null) {
                    for (Homework hw : course.getHomeworks()) {
                        if (!hw.isCompleted()) {
                            if (hw.isOverdue()) {
                                items.add(new NotificationItem(
                                    "Bài tập quá hạn!",
                                    String.format("Môn %s: '%s' đã quá hạn nộp (%s)!", course.getName(), hw.getTitle(), hw.getDueDate()),
                                    "DANGER"
                                ));
                            } else if (hw.isNearDeadline()) {
                                items.add(new NotificationItem(
                                    "Nhắc hạn bài tập (trước 1 ngày)",
                                    String.format("Môn %s: '%s' sắp đến hạn nộp vào ngày mai (%s)!", course.getName(), hw.getTitle(), hw.getDueDate()),
                                    "WARNING"
                                ));
                            }
                        }
                    }
                }
            }
        }

        if (scholarships != null) {
            for (Scholarship sch : scholarships) {
                if (sch.getDeadline() != null && !sch.getDeadline().isBlank()) {
                    items.add(new NotificationItem(
                        "Hạn nộp học bổng",
                        String.format("Học bổng '%s' có hạn chót: %s", sch.getName(), sch.getDeadline()),
                        "INFO"
                    ));
                }
            }
        }

        return items;
    }
}
