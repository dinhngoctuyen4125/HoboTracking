package vn.edu.hust.hobotracking.controller;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import vn.edu.hust.hobotracking.model.AppData;
import vn.edu.hust.hobotracking.model.Scholarship;
import vn.edu.hust.hobotracking.model.ScholarshipResult;
import vn.edu.hust.hobotracking.model.Semester;
import vn.edu.hust.hobotracking.service.CalculationService;
import vn.edu.hust.hobotracking.service.NotificationService;
import vn.edu.hust.hobotracking.service.ProbabilityEstimator;
import vn.edu.hust.hobotracking.service.StorageService;
import vn.edu.hust.hobotracking.util.DialogHelper;

import java.io.File;
import java.util.List;

/**
 * Controller cho Màn hình chính (Home Dashboard)
 */
public class MainController {

    @FXML private ComboBox<String> comboCurrentSemester;
    @FXML private Label lblCurrentSemesterTitle;
    @FXML private Label lblCumulativeCredits;
    @FXML private Label lblSummaryGpa;
    @FXML private Label lblSummaryCpa;
    @FXML private Label lblSummaryTp;
    @FXML private Label lblSummaryScholarship;
    @FXML private HBox alertBannerBox;
    @FXML private Label lblAlertPrefix;
    @FXML private Label lblAlertMessage;

    @FXML private VBox quickWidgetCard;
    @FXML private Label lblWidgetBadge;
    @FXML private Label lblWidgetSummary;
    @FXML private LineChart<String, Number> gpaTrendChart;

    private CalculationService calculationService;
    private ProbabilityEstimator probabilityEstimator;
    private NotificationService notificationService;
    private StorageService storageService;
    private AppData appData;
    private boolean updatingSemesterCombo = false;

    public void initialize() {
        this.calculationService = new CalculationService();
        this.probabilityEstimator = new ProbabilityEstimator();
        this.notificationService = new NotificationService();
        this.storageService = NavigationManager.getStorageService();
        this.appData = storageService.loadData();

        comboCurrentSemester.setOnAction(e -> {
            if (updatingSemesterCombo) return;
            int idx = comboCurrentSemester.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < appData.getSemesters().size()) {
                Semester s = appData.getSemesters().get(idx);
                appData.setCurrentSemesterId(s.getId());
                DialogHelper.saveOrWarn(storageService, appData);
                refreshSummary();
            }
        });

        setupSemesterSelector();
        refreshSummary();
    }

    private void setupSemesterSelector() {
        updatingSemesterCombo = true;
        try {
            comboCurrentSemester.getItems().clear();
            for (Semester s : appData.getSemesters()) {
                comboCurrentSemester.getItems().add(s.getName());
            }
            Semester cur = appData.getCurrentSemester();
            if (cur != null) {
                int idx = appData.getSemesters().indexOf(cur);
                if (idx >= 0) {
                    comboCurrentSemester.getSelectionModel().select(idx);
                }
            }
        } finally {
            updatingSemesterCombo = false;
        }
    }

    private void refreshSummary() {
        Semester current = appData.getCurrentSemester();
        if (current == null) return;

        lblCurrentSemesterTitle.setText("KỲ HIỆN TẠI: " + current.getName().toUpperCase());

        double gpa = calculationService.calculateSemesterGpa(current);
        double cpa = calculationService.calculateCumulativeCpa(appData.getSemesters());
        int cumCredits = calculationService.calculateCumulativeCredits(appData.getSemesters());

        int effectiveTp = probabilityEstimator.resolveEffectiveTrainingPoint(
            current.getTrainingPointCurrent(),
            current.getTrainingPointPrevious(),
            appData.getTrainingPointStrategy()
        );

        lblSummaryGpa.setText(String.format("%.2f", gpa));
        lblSummaryCpa.setText(String.format("%.2f", cpa));
        lblCumulativeCredits.setText("Tích lũy: " + cumCredits + " TC");
        lblSummaryTp.setText(effectiveTp + " / 100");

        // Đánh giá học bổng khả dĩ nhất (dùng cùng điểm chuẩn tham khảo KKHT nếu có)
        Double customBenchGpa = null;
        Integer customBenchTp = null;
        if (appData.getScholarships() != null) {
            for (Scholarship s : appData.getScholarships()) {
                if (s.isAutoKkht()) {
                    customBenchGpa = s.getHistoricalCutoffGpa();
                    customBenchTp = s.getHistoricalCutoffTp();
                    break;
                }
            }
        }
        ScholarshipResult res = probabilityEstimator.evaluateKkht(
            gpa, current.getTrainingPointCurrent(), current.getTrainingPointPrevious(),
            appData.getTrainingPointStrategy(), current, customBenchGpa, customBenchTp
        );

        String likelyText;
        String borderColor;
        String badgeText;
        if (res.getProbA() >= 50) {
            likelyText = String.format("Loại A (~%.0f%%)", res.getProbA());
            borderColor = "#059669";
            badgeText = "AN TOÀN (LOẠI A)";
        } else if (res.getProbB() >= 50) {
            likelyText = String.format("Loại B (~%.0f%%)", res.getProbB());
            borderColor = "#D97706";
            badgeText = "CẦN CHÚ Ý";
        } else if (res.getProbC() >= 50) {
            likelyText = String.format("Loại C (~%.0f%%)", res.getProbC());
            borderColor = "#D97706";
            badgeText = "CẦN CHÚ Ý";
        } else {
            likelyText = "Cần cố gắng thêm";
            borderColor = "#DC2626";
            badgeText = "NGUY HIỂM";
        }
        lblSummaryScholarship.setText(likelyText);

        quickWidgetCard.setStyle("-fx-border-color: " + borderColor + "; -fx-border-width: 1.5; -fx-border-radius: 12; -fx-background-radius: 12;");
        lblWidgetBadge.setStyle("-fx-background-color: " + borderColor + "; -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 8; -fx-background-radius: 10;");
        lblWidgetBadge.setText(badgeText);
        lblWidgetSummary.setText(String.format("GPA: %.2f | ĐRL hiệu dụng: %d/100 | Học bổng khả dĩ: %s", gpa, effectiveTp, likelyText));

        // Quét thông báo nhắc nhở (chỉ tô màu cam cho cảnh báo thật: quá hạn / sắp đến hạn)
        List<NotificationService.NotificationItem> alerts = notificationService.scanUpcomingDeadlines(
            current, appData.getScholarships()
        );

        boolean hasUrgentWarning = !alerts.isEmpty()
            && ("DANGER".equals(alerts.get(0).getType()) || "WARNING".equals(alerts.get(0).getType()));

        if (alertBannerBox != null) {
            alertBannerBox.getStyleClass().removeAll("hero-alert-neutral", "hero-alert-warning");
            alertBannerBox.getStyleClass().add(hasUrgentWarning ? "hero-alert-warning" : "hero-alert-neutral");
        }
        if (lblAlertPrefix != null) {
            lblAlertPrefix.setText(hasUrgentWarning ? "Cảnh báo:" : "Nhắc nhở:");
            lblAlertPrefix.setStyle(hasUrgentWarning
                ? "-fx-text-fill: #FDE68A; -fx-font-size: 11px; -fx-font-weight: bold;"
                : "-fx-text-fill: rgba(255,255,255,0.85); -fx-font-size: 11px; -fx-font-weight: bold;");
        }

        if (!alerts.isEmpty()) {
            lblAlertMessage.setText(alerts.get(0).getTitle() + ": " + alerts.get(0).getMessage());
        } else {
            lblAlertMessage.setText("Không có hạn nộp nào cận kề. Tiến độ học tập ổn định.");
        }

        renderGpaTrendChart();
    }

    private void renderGpaTrendChart() {
        gpaTrendChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("GPA theo kỳ");
        for (Semester sem : appData.getSemesters()) {
            double g = calculationService.calculateSemesterGpa(sem);
            if (g > 0 || (sem.getCourses() != null && !sem.getCourses().isEmpty())) {
                series.getData().add(new XYChart.Data<>(sem.getId(), g));
            }
        }
        gpaTrendChart.getData().add(series);
    }

    @FXML
    private void handleShowAllNotifications() {
        Semester current = appData.getCurrentSemester();
        List<NotificationService.NotificationItem> alerts = notificationService.scanUpcomingDeadlines(
            current, appData.getScholarships()
        );
        if (alerts.isEmpty()) {
            DialogHelper.showInfo("Thông báo nhắc hạn", "Hiện không có bài tập hoặc học bổng nào sắp đến hạn.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (NotificationService.NotificationItem item : alerts) {
            sb.append("- [").append(item.getTitle()).append("] ").append(item.getMessage()).append("\n");
        }
        DialogHelper.showInfo("Tất cả nhắc nhở hạn nộp", sb.toString().trim());
    }

    @FXML
    private void handleShowDbInfo() {
        DialogHelper.showInfo("Thông tin SQLite Database",
            "Dữ liệu của bạn đang được lưu trữ cục bộ trong cơ sở dữ liệu SQLite tại:\n\n" +
            storageService.getStoragePath().toAbsolutePath());
    }

    @FXML
    private void handleExportJson() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Xuất sao lưu dữ liệu (JSON)");
        chooser.setInitialFileName("hobo_tracking_backup.json");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        File file = chooser.showSaveDialog(comboCurrentSemester.getScene().getWindow());
        if (file != null) {
            if (storageService.exportToJson(file.toPath())) {
                DialogHelper.showInfo("Thành công", "Đã xuất sao lưu dữ liệu ra file:\n" + file.getAbsolutePath());
            } else {
                DialogHelper.showError("Lỗi", "Không thể xuất file sao lưu.");
            }
        }
    }

    @FXML
    private void handleImportJson() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Nhập khôi phục dữ liệu (JSON)");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        File file = chooser.showOpenDialog(comboCurrentSemester.getScene().getWindow());
        if (file != null) {
            if (!DialogHelper.showConfirmation("Nhập khôi phục dữ liệu",
                    "Toàn bộ dữ liệu hiện tại sẽ bị thay thế bằng dữ liệu trong file:\n" + file.getAbsolutePath()
                        + "\n\nBạn chắc chắn muốn tiếp tục?")) {
                return;
            }
            try {
                this.appData = storageService.importFromJson(file.toPath());
                setupSemesterSelector();
                refreshSummary();
                DialogHelper.showInfo("Thành công", "Đã khôi phục dữ liệu vào SQLite thành công!");
            } catch (Exception ex) {
                DialogHelper.showError("Lỗi khôi phục", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleResetSampleData() {
        if (DialogHelper.showConfirmation("Khôi phục dữ liệu mẫu",
                "Thao tác này sẽ xóa dữ liệu hiện tại trong SQLite và nạp lại bộ dữ liệu mẫu mặc định. Bạn chắc chắn muốn tiếp tục?")) {
            try {
                this.appData = storageService.resetToSampleData();
                setupSemesterSelector();
                refreshSummary();
                DialogHelper.showInfo("Hoàn tất", "Đã khôi phục dữ liệu mẫu vào SQLite.");
            } catch (Exception ex) {
                DialogHelper.showError("Lỗi khôi phục", ex.getMessage());
            }
        }
    }

    @FXML
    private void handleOpenGpaCalculator() {
        NavigationManager.navigateToGpaCalculator();
    }

    @FXML
    private void handleOpenProgressTracker() {
        NavigationManager.navigateToProgressTracker();
    }

    @FXML
    private void handleOpenTrainingPoints() {
        NavigationManager.navigateToTrainingPoints();
    }

    @FXML
    private void handleOpenScholarships() {
        NavigationManager.navigateToScholarships();
    }
}
