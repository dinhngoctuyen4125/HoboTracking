package vn.edu.hust.hobotracking.model;

/**
 * Model đầu mục giấy tờ cần chuẩn bị cho học bổng (Checklist hồ sơ)
 */
public class ScholarshipDocument {
    private String id;
    private String title;
    private boolean checked;

    public ScholarshipDocument() {
    }

    public ScholarshipDocument(String id, String title, boolean checked) {
        this.id = id;
        this.title = title;
        this.checked = checked;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) { this.checked = checked; }
}
