package vn.edu.hust.hobotracking.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import vn.edu.hust.hobotracking.model.AppData;
import vn.edu.hust.hobotracking.model.Course;
import vn.edu.hust.hobotracking.model.Semester;
import vn.edu.hust.hobotracking.service.CalculationService;
import vn.edu.hust.hobotracking.service.StorageService;
import vn.edu.hust.hobotracking.util.DialogHelper;

import java.util.Map;
import java.util.Optional;

/**
 * Controller cho Màn hình "Công cụ tính GPA"
 */
public class GpaCalculatorController implements NavigableController {

    @FXML private Button btnBack;
    @FXML private ComboBox<String> comboSemester;
    @FXML private Label lblGpa;
    @FXML private Label lblLetterGpa;
    @FXML private Label lblCpa;
    @FXML private Label lblTotalCredits;
    @FXML private Label lblGradeDistribution;

    @FXML private TextField txtSearchCourse;
    @FXML private TableView<Course> tableCourses;
    @FXML private TableColumn<Course, String> colCourseName;
    @FXML private TableColumn<Course, String> colCredits;
    @FXML private TableColumn<Course, String> colWeights;
    @FXML private TableColumn<Course, String> colMidterm;
    @FXML private TableColumn<Course, String> colFinal;
    @FXML private TableColumn<Course, String> colScore10;
    @FXML private TableColumn<Course, String> colGrade4;

    @FXML private ComboBox<String> comboTargetObjective;
    @FXML private Label lblRequiredResult;
    @FXML private TextField txtHypotheticalScore;
    @FXML private Label lblWhatIfResult;

    @FXML private ComboBox<String> comboWorstCaseCourse;
    @FXML private ComboBox<String> comboWorstCaseGrade;
    @FXML private Label lblWorstCaseResult;

    private CalculationService calculationService;
    private StorageService storageService;
    private AppData appData;
    private Semester currentSemester;
    private final ObservableList<Course> courseObservableList = FXCollections.observableArrayList();
    private Runnable backHandler;
    private boolean updatingSemesterCombo = false;

    public void setBackHandler(Runnable backHandler) {
        this.backHandler = backHandler;
    }

    public void initialize() {
        this.calculationService = new CalculationService();
        this.storageService = NavigationManager.getStorageService();
        this.appData = storageService.loadData();

        setupTableColumns();
        setupObjectivesDropdown();
        setupWorstCaseDropdowns();
        setupSearchListener();

        comboSemester.setOnAction(event -> {
            if (updatingSemesterCombo) return;
            int idx = comboSemester.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < appData.getSemesters().size()) {
                currentSemester = appData.getSemesters().get(idx);
                appData.setCurrentSemesterId(currentSemester.getId());
                DialogHelper.saveOrWarn(storageService, appData);
                refreshCourseList();
            }
        });

        loadSemesters();
    }

    private void setupTableColumns() {
        colCourseName.setCellValueFactory(cellData -> {
            Course c = cellData.getValue();
            String prefix = c.isCountInGpa() ? "" : "[Không tính GPA] ";
            return new SimpleStringProperty(prefix + c.getName() + " (" + c.getCode() + ")");
        });

        colCredits.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.valueOf(cellData.getValue().getCredits())));

        colWeights.setCellValueFactory(cellData -> {
            Course c = cellData.getValue();
            return new SimpleStringProperty(String.format("%.0f-%.0f", c.getMidtermWeight(), c.getFinalWeight()));
        });

        colMidterm.setCellValueFactory(cellData -> {
            Double m = cellData.getValue().getMidtermGrade();
            return new SimpleStringProperty(m != null ? String.format("%.1f", m) : "-");
        });

        colFinal.setCellValueFactory(cellData -> {
            Course c = cellData.getValue();
            if (c.getFinalGrade() != null) {
                return new SimpleStringProperty(String.format("%.1f", c.getFinalGrade()));
            } else if (c.getExpectedFinalGrade() != null) {
                return new SimpleStringProperty(String.format("%.1f*", c.getExpectedFinalGrade()));
            } else {
                return new SimpleStringProperty("Chưa có");
            }
        });

        colScore10.setCellValueFactory(cellData -> {
            Double s10 = calculationService.getCourseScore10(cellData.getValue());
            return new SimpleStringProperty(s10 != null ? String.format("%.2f", s10) : "-");
        });

        colGrade4.setCellValueFactory(cellData -> {
            Course c = cellData.getValue();
            Double s10 = calculationService.getCourseScore10(c);
            if (s10 != null) {
                double g4 = calculationService.convertToGrade4(s10);
                String letter = calculationService.convertToLetterGrade(s10);
                return new SimpleStringProperty(String.format("%.1f (%s)", g4, letter));
            }
            return new SimpleStringProperty("-");
        });

        tableCourses.setItems(courseObservableList);
    }

    private void setupObjectivesDropdown() {
        comboTargetObjective.getItems().addAll(
            "Học bổng Loại A (GPA >= 3.60)",
            "Học bổng Loại B (GPA >= 3.20)",
            "Học bổng Loại C (GPA >= 2.50)",
            "Mục tiêu GPA 3.80",
            "Mục tiêu GPA 4.00"
        );
        comboTargetObjective.setValue("Học bổng Loại A (GPA >= 3.60)");
    }

    private void setupWorstCaseDropdowns() {
        comboWorstCaseGrade.getItems().addAll("Điểm C (2.0)", "Điểm D (1.0)", "Điểm F (0.0)");
        comboWorstCaseGrade.setValue("Điểm C (2.0)");
    }

    private void setupSearchListener() {
        txtSearchCourse.textProperty().addListener((obs, oldVal, newVal) -> applyCourseFilter());
    }

    private void loadSemesters() {
        updatingSemesterCombo = true;
        try {
            comboSemester.getItems().clear();
            for (Semester s : appData.getSemesters()) {
                comboSemester.getItems().add(s.getName());
            }

            currentSemester = appData.getCurrentSemester();
            if (currentSemester != null) {
                int idx = appData.getSemesters().indexOf(currentSemester);
                if (idx >= 0) {
                    comboSemester.getSelectionModel().select(idx);
                }
            }
        } finally {
            updatingSemesterCombo = false;
        }

        if (currentSemester != null) {
            refreshCourseList();
        }
    }

    private void refreshCourseList() {
        applyCourseFilter();
        updateWorstCaseCourseOptions();
        updateGpaDisplay();
    }

    private void applyCourseFilter() {
        courseObservableList.clear();
        if (currentSemester == null || currentSemester.getCourses() == null) return;

        String keyword = txtSearchCourse.getText() == null ? "" : txtSearchCourse.getText().trim().toLowerCase();
        for (Course c : currentSemester.getCourses()) {
            if (keyword.isEmpty()
                || c.getName().toLowerCase().contains(keyword)
                || c.getCode().toLowerCase().contains(keyword)) {
                courseObservableList.add(c);
            }
        }
    }

    private void updateWorstCaseCourseOptions() {
        comboWorstCaseCourse.getItems().clear();
        if (currentSemester == null || currentSemester.getCourses() == null) return;
        for (Course c : currentSemester.getCourses()) {
            if (c.isCountInGpa()) {
                comboWorstCaseCourse.getItems().add(c.getCode() + " - " + c.getName());
            }
        }
        if (!comboWorstCaseCourse.getItems().isEmpty()) {
            comboWorstCaseCourse.setValue(comboWorstCaseCourse.getItems().get(0));
        }
    }

    private void updateGpaDisplay() {
        if (currentSemester == null) return;

        double gpa = calculationService.calculateSemesterGpa(currentSemester);
        lblGpa.setText(String.format("%.2f", gpa));

        if (gpa >= 3.6) {
            lblLetterGpa.setText("Xuất sắc (A)");
            lblLetterGpa.setStyle("-fx-text-fill: #059669; -fx-font-weight: bold;");
        } else if (gpa >= 3.2) {
            lblLetterGpa.setText("Giỏi (B)");
            lblLetterGpa.setStyle("-fx-text-fill: #2563EB; -fx-font-weight: bold;");
        } else if (gpa >= 2.5) {
            lblLetterGpa.setText("Khá (C)");
            lblLetterGpa.setStyle("-fx-text-fill: #D97706; -fx-font-weight: bold;");
        } else if (gpa >= 2.0) {
            lblLetterGpa.setText("Trung bình (D)");
            lblLetterGpa.setStyle("-fx-text-fill: #4B5563; -fx-font-weight: bold;");
        } else {
            lblLetterGpa.setText("Yếu / Kém (F)");
            lblLetterGpa.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
        }

        double cpa = calculationService.calculateCumulativeCpa(appData.getSemesters());
        lblCpa.setText(String.format("CPA tích lũy: %.2f", cpa));

        int totalCredits = currentSemester.getCourses().stream()
            .filter(Course::isCountInGpa)
            .mapToInt(Course::getCredits)
            .sum();
        lblTotalCredits.setText(String.format("Tổng tín chỉ: %d", totalCredits));

        Map<String, Integer> dist = calculationService.calculateGradeDistribution(currentSemester);
        StringBuilder distText = new StringBuilder("Phân bố điểm: ");
        boolean any = false;
        for (Map.Entry<String, Integer> entry : dist.entrySet()) {
            if (entry.getValue() > 0) {
                if (any) distText.append(", ");
                distText.append(entry.getKey()).append(" (").append(entry.getValue()).append(")");
                any = true;
            }
        }
        lblGradeDistribution.setText(any ? distText.toString() : "Phân bố điểm: Chưa có môn nào đủ điểm");
    }

    @FXML
    private void handleAddCourse() {
        if (currentSemester == null) {
            DialogHelper.showWarning("Chưa có học kỳ", "Vui lòng thêm một học kỳ trước khi thêm môn học.");
            return;
        }
        Optional<Course> result = DialogHelper.showCourseDialog(null);
        result.ifPresent(course -> {
            currentSemester.getCourses().add(course);
            boolean saved = DialogHelper.saveOrWarn(storageService, appData);
            if (!saved) {
                currentSemester.getCourses().remove(course);
            }
            refreshCourseList();
            if (saved) {
                DialogHelper.showInfo("Thành công", "Đã thêm môn học " + course.getName() + " vào kỳ " + currentSemester.getName());
            }
        });
    }

    @FXML
    private void handleEditCourse() {
        if (currentSemester == null) return;
        Course selected = tableCourses.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning("Chưa chọn môn", "Vui lòng chọn một môn học trong bảng để chỉnh sửa.");
            return;
        }

        int idx = currentSemester.getCourses().indexOf(selected);
        if (idx < 0) return;

        Optional<Course> result = DialogHelper.showCourseDialog(selected);
        result.ifPresent(updatedCourse -> {
            currentSemester.getCourses().set(idx, updatedCourse);
            boolean saved = DialogHelper.saveOrWarn(storageService, appData);
            if (!saved) {
                currentSemester.getCourses().set(idx, selected);
            }
            refreshCourseList();
        });
    }

    @FXML
    private void handleDeleteCourse() {
        if (currentSemester == null) return;
        Course selected = tableCourses.getSelectionModel().getSelectedItem();
        if (selected == null) {
            DialogHelper.showWarning("Chưa chọn môn", "Vui lòng chọn một môn học trong bảng để xóa.");
            return;
        }

        boolean confirm = DialogHelper.showConfirmation("Xác nhận xóa",
            "Bạn có chắc chắn muốn xóa môn " + selected.getName() + " (" + selected.getCode() + ") không?");
        if (confirm) {
            int idx = currentSemester.getCourses().indexOf(selected);
            currentSemester.getCourses().remove(selected);
            if (!DialogHelper.saveOrWarn(storageService, appData) && idx >= 0) {
                currentSemester.getCourses().add(idx, selected);
            }
            refreshCourseList();
        }
    }

    @FXML
    private void handleCloneFromPreviousSemester() {
        if (currentSemester == null) {
            DialogHelper.showWarning("Chưa có học kỳ", "Vui lòng tạo học kỳ trước.");
            return;
        }
        Semester prevSem = appData.findPreviousSemesterWithCourses(currentSemester.getId());
        if (prevSem == null) {
            DialogHelper.showWarning("Không có dữ liệu", "Không tìm thấy môn học nào ở kỳ khác để sao chép.");
            return;
        }

        boolean confirm = DialogHelper.showConfirmation("Sao chép môn học",
            "Sao chép danh sách môn học từ " + prevSem.getName() + " sang " + currentSemester.getName() + "? (Điểm thi sẽ để trống để nhập mới)");
        if (!confirm) return;

        java.util.List<Course> addedCourses = new java.util.ArrayList<>();
        for (Course c : prevSem.getCourses()) {
            boolean exists = currentSemester.getCourses().stream()
                .anyMatch(ex -> ex.getCode().equalsIgnoreCase(c.getCode()));
            if (!exists) {
                Course cloned = new Course(
                    c.getCode(), c.getName(), c.getCredits(),
                    c.getMidtermWeight(), c.getFinalWeight(),
                    null, null, c.isCountInGpa()
                );
                currentSemester.getCourses().add(cloned);
                addedCourses.add(cloned);
            }
        }
        boolean saved = DialogHelper.saveOrWarn(storageService, appData);
        if (!saved) {
            currentSemester.getCourses().removeAll(addedCourses);
        }
        refreshCourseList();
        if (saved) {
            DialogHelper.showInfo("Hoàn tất", "Đã sao chép " + addedCourses.size() + " môn học từ " + prevSem.getName() + ".");
        }
    }

    @FXML
    private void handleAddSemester() {
        TextInputDialog dialog = new TextInputDialog("2026.1");
        dialog.setTitle("Thêm học kỳ mới");
        dialog.setHeaderText("Nhập tên / mã học kỳ mới");
        dialog.setContentText("Học kỳ (VD: 2026.1):");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(semName -> {
            String cleanName = semName.trim();
            if (!cleanName.isEmpty()) {
                String semId = cleanName.replaceFirst("(?i)^kỳ\\s*", "").trim();
                if (semId.isEmpty()) {
                    DialogHelper.showWarning("Thiếu mã học kỳ", "Vui lòng nhập mã học kỳ, ví dụ 2026.1.");
                    return;
                }
                if (appData.hasSemester(semId)) {
                    DialogHelper.showWarning("Học kỳ đã tồn tại", "Học kỳ " + semId + " đã có trong danh sách. Vui lòng nhập mã khác.");
                    return;
                }
                String prevSemId = appData.getCurrentSemesterId();
                Semester newSem = appData.createSemester(semId);
                appData.getSemesters().add(newSem);
                appData.setCurrentSemesterId(semId);
                if (!DialogHelper.saveOrWarn(storageService, appData)) {
                    appData.getSemesters().remove(newSem);
                    appData.setCurrentSemesterId(prevSemId);
                }
                loadSemesters();
            }
        });
    }

    @FXML
    private void handleCalculateRequiredFinalExam() {
        if (currentSemester == null) return;
        String objective = comboTargetObjective.getValue();
        double targetGpa = 3.60;
        if (objective != null) {
            if (objective.contains("3.60")) targetGpa = 3.60;
            else if (objective.contains("3.20")) targetGpa = 3.20;
            else if (objective.contains("2.50")) targetGpa = 2.50;
            else if (objective.contains("3.80")) targetGpa = 3.80;
            else if (objective.contains("4.00")) targetGpa = 4.00;
        }

        Map<String, Double> requiredMap = calculationService.calculateRequiredFinalExamGrades(currentSemester, targetGpa);

        if (requiredMap.isEmpty()) {
            lblRequiredResult.setText("Không có môn chưa thi nào đã có điểm quá trình để tính điểm cuối kỳ cần đạt.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Mục tiêu GPA: %.2f\n", targetGpa));
        for (Map.Entry<String, Double> entry : requiredMap.entrySet()) {
            String courseCode = entry.getKey();
            Double score = entry.getValue();

            Course c = currentSemester.getCourses().stream()
                .filter(course -> course.getCode().equals(courseCode))
                .findFirst().orElse(null);
            String name = c != null ? c.getName() : courseCode;

            if (score < 0) {
                sb.append(String.format("- %s (%s): Cần > 10.0đ (Không thể đạt theo trọng số hiện tại)\n", name, courseCode));
            } else {
                sb.append(String.format("- %s (%s): Cần tối thiểu %.1f điểm cuối kỳ\n", name, courseCode, score));
            }
        }
        lblRequiredResult.setText(sb.toString().trim());
    }

    @FXML
    private void handleSimulateWhatIf() {
        if (currentSemester == null) return;
        try {
            double hypotheticalScore = Double.parseDouble(txtHypotheticalScore.getText().trim());
            CalculationService.validateScore(hypotheticalScore, "Điểm thi giả định");

            double simGpa = calculationService.simulateGpaWithHypotheticalFinalGrade(currentSemester, hypotheticalScore);
            lblWhatIfResult.setText(String.format("=> GPA kỳ sẽ là: %.2f", simGpa));
        } catch (NumberFormatException nfe) {
            DialogHelper.showError("Lỗi nhập liệu", "Vui lòng nhập số hợp lệ trong khoảng 0.0 - 10.0.");
        } catch (Exception ex) {
            DialogHelper.showError("Lỗi", ex.getMessage());
        }
    }

    @FXML
    private void handleSimulateWorstCase() {
        if (currentSemester == null) return;
        String selectedCourse = comboWorstCaseCourse.getValue();
        if (selectedCourse == null || selectedCourse.isBlank()) {
            DialogHelper.showWarning("Chưa có môn", "Không có môn học nào để mô phỏng.");
            return;
        }
        String courseCode = selectedCourse.split(" - ")[0].trim();
        String gradeChoice = comboWorstCaseGrade.getValue();
        String gradeLetter = "C";
        if (gradeChoice != null && gradeChoice.contains("D")) gradeLetter = "D";
        else if (gradeChoice != null && gradeChoice.contains("F")) gradeLetter = "F";

        CalculationService.WorstCaseSimulationResult res =
            calculationService.simulateWorstCase(currentSemester, courseCode, gradeLetter);

        if (res != null) {
            lblWorstCaseResult.setText(String.format(
                "Nếu môn %s bị điểm %s: GPA kỳ tụt còn %.2f -> %s.",
                res.getCourseName(), gradeLetter, res.getDroppedGpa(), res.getLostScholarship()
            ));
        }
    }

    @FXML
    private void handleBack() {
        if (backHandler != null) {
            backHandler.run();
        } else {
            DialogHelper.showInfo("Thông báo", "Quay lại Trang chủ.");
        }
    }
}
