package vn.edu.hust.hobotracking.controller;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import vn.edu.hust.hobotracking.model.AppData;
import vn.edu.hust.hobotracking.model.Chapter;
import vn.edu.hust.hobotracking.model.Course;
import vn.edu.hust.hobotracking.model.Homework;
import vn.edu.hust.hobotracking.model.Semester;
import vn.edu.hust.hobotracking.service.StorageService;
import vn.edu.hust.hobotracking.util.DialogHelper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Controller cho Chức năng 2: "Theo dõi tiến độ môn học"
 */
public class ProgressTrackerController implements NavigableController {

    @FXML private Button btnBack;
    @FXML private Label lblSemesterName;
    @FXML private Label lblPendingHomework;
    @FXML private Label lblLowestUnderstanding;
    @FXML private Label lblCompletedStats;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> comboFilter;
    @FXML private VBox coursesContainer;

    private StorageService storageService;
    private AppData appData;
    private Semester currentSemester;
    private Runnable backHandler;
    // Khung của từng môn được giữ lại để lọc/tìm kiếm không phải dựng lại giao diện
    private final Map<Course, TitledPane> coursePanes = new IdentityHashMap<>();
    private final PauseTransition searchDelay = new PauseTransition(Duration.millis(200));

    public void setBackHandler(Runnable backHandler) {
        this.backHandler = backHandler;
    }

    public void initialize() {
        this.storageService = NavigationManager.getStorageService();
        this.appData = storageService.loadData();
        this.currentSemester = appData.getCurrentSemester();

        comboFilter.getItems().addAll("Tất cả môn học", "Còn BTVN chưa làm", "Mức hiểu bài < 60%");
        comboFilter.setValue("Tất cả môn học");
        comboFilter.setOnAction(e -> renderCourses());
        searchDelay.setOnFinished(e -> renderCourses());
        txtSearch.textProperty().addListener((obs, o, n) -> searchDelay.playFromStart());

        if (currentSemester != null) {
            lblSemesterName.setText(currentSemester.getName());
            renderCourses();
            updateSummary();
        }
    }

    private void renderCourses() {
        List<Node> visible = findVisibleNodes();
        if (!coursesContainer.getChildren().equals(visible)) {
            coursesContainer.getChildren().setAll(visible);
        }
    }

    /**
     * Lưu và cập nhật riêng một môn sau khi chương hoặc bài tập của môn đó thay đổi
     */
    private void saveAndRefresh(Course course) {
        DialogHelper.saveOrWarn(storageService, appData);
        TitledPane pane = coursePanes.get(course);
        pane.setText(buildCoursePaneTitle(course));
        fillCoursePane(pane, course);
        renderCourses();
        updateSummary();
    }

    private List<Node> findVisibleNodes() {
        if (currentSemester == null || currentSemester.getCourses() == null || currentSemester.getCourses().isEmpty()) {
            Label emptyLbl = new Label("Chưa có môn học nào trong kỳ này.");
            emptyLbl.setStyle("-fx-text-fill: #64748B; -fx-padding: 20;");
            return List.of(emptyLbl);
        }

        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String filterMode = comboFilter.getValue();

        List<Node> visible = new ArrayList<>();
        for (Course course : currentSemester.getCourses()) {
            if (!keyword.isEmpty()
                && !course.getName().toLowerCase().contains(keyword)
                && !course.getCode().toLowerCase().contains(keyword)) {
                continue;
            }
            if ("Còn BTVN chưa làm".equals(filterMode) && course.getPendingHomeworkCount() == 0) {
                continue;
            }
            if ("Mức hiểu bài < 60%".equals(filterMode)
                && (course.getChapters() == null || course.getChapters().isEmpty() || course.getAverageUnderstanding() >= 60.0)) {
                continue;
            }
            visible.add(coursePanes.computeIfAbsent(course, this::createCoursePane));
        }

        if (visible.isEmpty()) {
            Label noMatch = new Label("Không có môn học nào khớp với bộ lọc.");
            noMatch.setStyle("-fx-text-fill: #64748B; -fx-padding: 16;");
            visible.add(noMatch);
        }
        return visible;
    }

    private TitledPane createCoursePane(Course course) {
        VBox contentBox = new VBox(12);
        contentBox.setStyle("-fx-padding: 12; -fx-background-color: white;");

        TitledPane pane = new TitledPane(buildCoursePaneTitle(course), contentBox);
        pane.setStyle("-fx-font-weight: bold;");
        // Môn đang thu gọn để trống, đến khi mở ra lần đầu mới dựng nội dung
        pane.expandedProperty().addListener((obs, oldVal, isExpanded) -> {
            if (isExpanded && contentBox.getChildren().isEmpty()) {
                fillCoursePane(pane, course);
            }
        });
        pane.setExpanded(startsExpanded(course));
        if (pane.isExpanded()) {
            fillCoursePane(pane, course);
        }
        return pane;
    }

    /**
     * Mặc định mở sẵn các môn còn BTVN chưa làm hoặc mức hiểu thấp (< 70%)
     */
    private boolean startsExpanded(Course course) {
        boolean hasLowUnderstanding = course.getChapters() != null && !course.getChapters().isEmpty()
            && course.getAverageUnderstanding() < 70.0;
        return course.getPendingHomeworkCount() > 0 || hasLowUnderstanding;
    }

    private void fillCoursePane(TitledPane pane, Course course) {
        VBox contentBox = (VBox) pane.getContent();
        contentBox.getChildren().setAll(createUnderstandingSection(pane, course), createHomeworkSection(course));
    }

    /**
     * Khung có tiêu đề và nút thêm, dùng chung cho phần chương và phần bài tập
     */
    private VBox createSection(String title, String addButtonText, Runnable onAdd) {
        VBox section = new VBox(8);
        section.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10;");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B; -fx-font-size: 13px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnAdd = new Button(addButtonText);
        btnAdd.setStyle("-fx-font-size: 11px; -fx-background-color: #E2E8F0; -fx-background-radius: 6; -fx-cursor: hand;");
        btnAdd.setOnAction(e -> onAdd.run());
        header.getChildren().addAll(lblTitle, spacer, btnAdd);
        section.getChildren().add(header);
        return section;
    }

    private VBox createUnderstandingSection(TitledPane pane, Course course) {
        VBox understandSection = createSection("Đánh giá mức độ hiểu bài", "+ Thêm chương", () -> handleAddChapter(course));

        if (course.getChapters() == null || course.getChapters().isEmpty()) {
            Label noChap = new Label("Chưa có chương nào. Bấm '+ Thêm chương' để tự đánh giá mức hiểu bài.");
            noChap.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8; -fx-font-style: italic;");
            understandSection.getChildren().add(noChap);
        } else {
            for (Chapter chap : course.getChapters()) {
                VBox chapBox = new VBox(4);
                HBox chapLabelBox = new HBox(6);
                chapLabelBox.setAlignment(Pos.CENTER_LEFT);
                Label lblChapName = new Label(chap.getName());
                lblChapName.setStyle("-fx-font-weight: 600; -fx-text-fill: #334155;");
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                Label lblPercent = new Label(String.format("%.0f%%", chap.getUnderstandingLevel()));
                lblPercent.setStyle("-fx-font-weight: bold; -fx-text-fill: #059669;");

                Button btnDelChap = new Button("Xóa");
                btnDelChap.setStyle("-fx-font-size: 10px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-cursor: hand;");
                btnDelChap.setOnAction(e -> {
                    course.getChapters().remove(chap);
                    saveAndRefresh(course);
                });

                chapLabelBox.getChildren().addAll(lblChapName, sp, lblPercent, btnDelChap);

                Slider slider = new Slider(0, 100, chap.getUnderstandingLevel());
                slider.valueProperty().addListener((obs, oldVal, newVal) -> {
                    chap.setUnderstandingLevel(newVal.doubleValue());
                    lblPercent.setText(String.format("%.0f%%", newVal.doubleValue()));
                    pane.setText(buildCoursePaneTitle(course));
                    updateSummary();
                    if (!slider.isValueChanging()) {
                        DialogHelper.saveOrWarn(storageService, appData);
                    }
                });
                // Khi đang kéo thì chỉ lưu một lần lúc thả chuột
                slider.valueChangingProperty().addListener((obs, wasChanging, isChanging) -> {
                    if (!isChanging) {
                        DialogHelper.saveOrWarn(storageService, appData);
                    }
                });

                chapBox.getChildren().addAll(chapLabelBox, slider);
                understandSection.getChildren().add(chapBox);
            }
        }
        return understandSection;
    }

    private VBox createHomeworkSection(Course course) {
        VBox hwSection = createSection("Bài tập về nhà", "+ Thêm BTVN", () -> handleAddHomework(course));

        if (course.getHomeworks() == null || course.getHomeworks().isEmpty()) {
            Label noHw = new Label("Không có bài tập về nhà nào.");
            noHw.setStyle("-fx-font-size: 11px; -fx-text-fill: #94A3B8; -fx-font-style: italic;");
            hwSection.getChildren().add(noHw);
        } else {
            for (Homework hw : course.getHomeworks()) {
                HBox hwRow = new HBox(8);
                hwRow.setAlignment(Pos.CENTER_LEFT);
                hwRow.setStyle("-fx-padding: 4 6; -fx-background-radius: 6;");

                CheckBox chk = new CheckBox();
                chk.setSelected(hw.isCompleted());

                Label lblHwTitle = new Label(hw.getTitle());
                lblHwTitle.setStyle(hw.isCompleted()
                    ? "-fx-text-fill: #64748B; -fx-strikethrough: true;"
                    : "-fx-font-weight: 500; -fx-text-fill: #1E293B;");

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Label lblDue = new Label(hw.getDueDate() != null ? hw.getDueDate() : "");
                lblDue.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B; -fx-padding: 2 6; -fx-background-color: #E2E8F0; -fx-background-radius: 10;");

                if (!hw.isCompleted()) {
                    if (hw.isOverdue()) {
                        hwRow.setStyle("-fx-background-color: #FEE2E2; -fx-padding: 4 6; -fx-background-radius: 6;");
                        lblDue.setStyle("-fx-font-size: 11px; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-color: #DC2626; -fx-background-radius: 10;");
                        lblDue.setText("Quá hạn: " + hw.getDueDate());
                    } else if (hw.isNearDeadline()) {
                        hwRow.setStyle("-fx-background-color: #FEF3C7; -fx-padding: 4 6; -fx-background-radius: 6;");
                        lblDue.setStyle("-fx-font-size: 11px; -fx-text-fill: #92400E; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-color: #FDE68A; -fx-background-radius: 10;");
                        lblDue.setText("Sắp hạn: " + hw.getDueDate());
                    }
                }

                chk.selectedProperty().addListener((obs, oldVal, newVal) -> {
                    hw.setCompleted(newVal);
                    saveAndRefresh(course);
                });

                Button btnDelHw = new Button("Xóa");
                btnDelHw.setStyle("-fx-font-size: 10px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-cursor: hand;");
                btnDelHw.setOnAction(e -> {
                    course.getHomeworks().remove(hw);
                    saveAndRefresh(course);
                });

                hwRow.getChildren().addAll(chk, lblHwTitle, sp, lblDue, btnDelHw);
                hwSection.getChildren().add(hwRow);
            }
        }
        return hwSection;
    }

    private String buildCoursePaneTitle(Course course) {
        int totalHw = course.getHomeworks() != null ? course.getHomeworks().size() : 0;
        int doneHw = totalHw - course.getPendingHomeworkCount();
        String understandingStr = (course.getChapters() != null && !course.getChapters().isEmpty())
            ? String.format("Hiểu: %.0f%%", course.getAverageUnderstanding())
            : "Chưa đánh giá";
        return String.format("%s : %s  (%s | BTVN: %d/%d)",
            course.getCode(), course.getName(), understandingStr, doneHw, totalHw);
    }

    private void handleAddChapter(Course course) {
        TextInputDialog dialog = new TextInputDialog("Chương mới");
        dialog.setTitle("Thêm chương môn học");
        dialog.setHeaderText("Môn: " + course.getName());
        dialog.setContentText("Tên chương:");

        Optional<String> res = dialog.showAndWait();
        res.ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                Chapter ch = new Chapter("ch_" + UUID.randomUUID().toString().substring(0, 8), name.trim(), 50.0);
                course.getChapters().add(ch);
                saveAndRefresh(course);
            }
        });
    }

    private void handleAddHomework(Course course) {
        Dialog<Homework> dialog = new Dialog<>();
        dialog.setTitle("Thêm bài tập về nhà");
        dialog.setHeaderText("Môn: " + course.getName());

        ButtonType btnAddType = new ButtonType("Thêm", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAddType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField txtTitle = new TextField();
        txtTitle.setPromptText("Ví dụ: Hoàn thành SBT 3.4.2");

        DatePicker dpDue = new DatePicker(LocalDate.now().plusDays(2));

        grid.add(new Label("Tên bài tập:"), 0, 0);
        grid.add(txtTitle, 1, 0);
        grid.add(new Label("Hạn nộp:"), 0, 1);
        grid.add(dpDue, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnAddType) {
                String title = txtTitle.getText().trim();
                if (!title.isEmpty()) {
                    String due = dpDue.getValue() != null ? dpDue.getValue().toString() : LocalDate.now().toString();
                    return new Homework("hw_" + UUID.randomUUID().toString().substring(0, 8), title, due, false);
                }
            }
            return null;
        });

        Optional<Homework> result = dialog.showAndWait();
        result.ifPresent(hw -> {
            course.getHomeworks().add(hw);
            saveAndRefresh(course);
        });
    }

    private void updateSummary() {
        if (currentSemester == null || currentSemester.getCourses() == null) return;

        int pendingCount = 0;
        int totalHw = 0;
        Course lowestCourse = null;
        double lowestScore = 101.0;

        for (Course c : currentSemester.getCourses()) {
            int cTotal = c.getHomeworks() != null ? c.getHomeworks().size() : 0;
            totalHw += cTotal;
            pendingCount += c.getPendingHomeworkCount();

            if (c.getChapters() != null && !c.getChapters().isEmpty()) {
                double avg = c.getAverageUnderstanding();
                if (avg < lowestScore) {
                    lowestScore = avg;
                    lowestCourse = c;
                }
            }
        }

        lblPendingHomework.setText(pendingCount + " bài chưa hoàn thành");
        lblCompletedStats.setText(String.format("Hoàn thành: %d/%d BTVN", (totalHw - pendingCount), totalHw));

        if (lowestCourse != null) {
            lblLowestUnderstanding.setText(String.format("%s: %s (%.0f%%)",
                lowestCourse.getCode(), lowestCourse.getName(), lowestScore));
        } else {
            lblLowestUnderstanding.setText("Chưa có đánh giá");
        }
    }

    @FXML
    private void handleBack() {
        if (backHandler != null) {
            backHandler.run();
        } else {
            DialogHelper.showInfo("Thông báo", "Quay trở lại Trang chủ.");
        }
    }
}
