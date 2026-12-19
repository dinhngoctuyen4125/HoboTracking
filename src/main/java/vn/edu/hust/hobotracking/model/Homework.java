package vn.edu.hust.hobotracking.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Model Bài tập về nhà của môn học
 */
public class Homework {
    private String id;
    private String title;
    private String dueDate; // Định dạng YYYY-MM-DD
    private boolean completed;
    private String note;

    public Homework() {
    }

    public Homework(String id, String title, String dueDate, boolean completed) {
        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    /**
     * Kiểm tra xem bài tập có sắp đến hạn không (còn <= 1 ngày và chưa hoàn thành)
     */
    public boolean isNearDeadline() {
        if (completed || dueDate == null || dueDate.isBlank()) return false;
        try {
            LocalDate due = LocalDate.parse(dueDate, DateTimeFormatter.ISO_LOCAL_DATE);
            LocalDate now = LocalDate.now();
            long days = ChronoUnit.DAYS.between(now, due);
            return days >= 0 && days <= 1;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Kiểm tra xem bài tập có bị quá hạn không
     */
    public boolean isOverdue() {
        if (completed || dueDate == null || dueDate.isBlank()) return false;
        try {
            LocalDate due = LocalDate.parse(dueDate, DateTimeFormatter.ISO_LOCAL_DATE);
            return LocalDate.now().isAfter(due);
        } catch (Exception e) {
            return false;
        }
    }
}
