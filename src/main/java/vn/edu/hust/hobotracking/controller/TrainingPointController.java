package vn.edu.hust.hobotracking.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import vn.edu.hust.hobotracking.config.RegulationsConfig;
import vn.edu.hust.hobotracking.model.Activity;
import vn.edu.hust.hobotracking.model.AppData;
import vn.edu.hust.hobotracking.model.Semester;
import vn.edu.hust.hobotracking.service.CalculationService;
import vn.edu.hust.hobotracking.service.StorageService;
import vn.edu.hust.hobotracking.util.DialogHelper;

import java.time.LocalDate;
import java.util.*;

/**
 * Controller cho Chức năng 3: "Điểm rèn luyện"
 */
public class TrainingPointController implements NavigableController {

    @FXML private Button btnBack;
    @FXML private Button btnNotification;
    @FXML private Label lblScoreRatio;
    @FXML private ProgressBar progressTrainingPoint;
    @FXML private TextField txtCurrentTp;
    @FXML private TextField txtPreviousTp;
    @FXML private TextField txtTargetTp;

    @FXML private Label lblNotiBadge;
    @FXML private VBox notificationListBox;
    @FXML private PieChart pieChartCriteria;
    @FXML private VBox criteriaBarsBox;
    @FXML private Label lblMissingScoreText;
    @FXML private VBox suggestedActivitiesBox;
    @FXML private ComboBox<String> comboActivityFilter;
    @FXML private VBox activitiesListBox;

    private CalculationService calculationService;
    private StorageService storageService;
    private AppData appData;
    private Semester currentSemester;
    private Runnable backHandler;

    public void setBackHandler(Runnable backHandler) {
        this.backHandler = backHandler;
    }

    public void initialize() {
        this.calculationService = new CalculationService();
        this.storageService = NavigationManager.getStorageService();
        this.appData = storageService.loadData();
        this.currentSemester = appData.getCurrentSemester();

        comboActivityFilter.getItems().addAll("Tất cả", "Đã tham gia", "Dự định");
        comboActivityFilter.setValue("Tất cả");
        comboActivityFilter.setOnAction(e -> renderActivitiesList());

        setupScoreListeners();
        refreshAllData();
    }

    private void setupScoreListeners() {
        if (currentSemester == null) return;

        txtCurrentTp.setText(String.valueOf(currentSemester.getTrainingPointCurrent()));
        txtPreviousTp.setText(String.valueOf(currentSemester.getTrainingPointPrevious()));
        txtTargetTp.setText(String.valueOf(currentSemester.getTargetTrainingPoint()));

        txtCurrentTp.setOnAction(e -> handleSaveInputs());
        txtPreviousTp.setOnAction(e -> handleSaveInputs());
        txtTargetTp.setOnAction(e -> handleSaveInputs());
    }

    @FXML
    private void handleSaveInputs() {
        if (currentSemester == null) return;
        try {
            int cur = Integer.parseInt(txtCurrentTp.getText().trim());
            int prev = Integer.parseInt(txtPreviousTp.getText().trim());
            int target = Integer.parseInt(txtTargetTp.getText().trim());

            CalculationService.validateTrainingPoint(cur, "ĐRL kỳ này");
            CalculationService.validateTrainingPoint(prev, "ĐRL kỳ trước");
            CalculationService.validateTrainingPoint(target, "ĐRL mục tiêu");

            currentSemester.setTrainingPointCurrent(cur);
            currentSemester.setTrainingPointPrevious(prev);
            currentSemester.setTargetTrainingPoint(target);
            DialogHelper.saveOrWarn(storageService, appData);

            refreshAllData();
        } catch (NumberFormatException nfe) {
            DialogHelper.showError("Lỗi", "Vui lòng nhập số nguyên hợp lệ.");
        } catch (IllegalArgumentException ex) {
            DialogHelper.showError("Lỗi", ex.getMessage());
        }
    }

    public void refreshAllData() {
        if (currentSemester == null) return;

        int currentScore = currentSemester.getTrainingPointCurrent();
        int targetScore = currentSemester.getTargetTrainingPoint();

        lblScoreRatio.setText(currentScore + " / 100");
        progressTrainingPoint.setProgress(Math.min(1.0, currentScore / 100.0));
        txtCurrentTp.setText(String.valueOf(currentScore));

        renderNotifications();
        renderPieChart();
        renderMissingAndSuggestions(currentScore, targetScore);
        renderActivitiesList();
    }

    private void renderNotifications() {
        notificationListBox.getChildren().clear();
        List<String> notifs = currentSemester.getNotifications();
        if (notifs == null || notifs.isEmpty()) {
            lblNotiBadge.setText("(0)");
            btnNotification.setText("Thông báo (0)");
            Label empty = new Label("Chưa có thông báo mới.");
            empty.setStyle("-fx-text-fill: #94A3B8; -fx-font-style: italic;");
            notificationListBox.getChildren().add(empty);
            return;
        }

        lblNotiBadge.setText("(" + notifs.size() + ")");
        btnNotification.setText("Thông báo (" + notifs.size() + ")");

        for (String msg : notifs) {
            HBox item = new HBox(6);
            item.setAlignment(Pos.CENTER_LEFT);
            Label bullet = new Label("-");
            bullet.setStyle("-fx-text-fill: #991B1B; -fx-font-weight: bold;");
            Label text = new Label(msg);
            text.setWrapText(true);
            text.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
            item.getChildren().addAll(bullet, text);
            notificationListBox.getChildren().add(item);
        }
    }

    private void renderPieChart() {
        Map<Integer, Integer> groupScores = calculateGroupScores();

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        criteriaBarsBox.getChildren().clear();

        for (RegulationsConfig.CriteriaGroupConfig cfg : RegulationsConfig.CRITERIA_GROUPS) {
            int score = groupScores.getOrDefault(cfg.getId(), 0);
            pieData.add(new PieChart.Data(cfg.getName() + " (" + score + "/" + cfg.getMaxScore() + "đ)", score));

            HBox barRow = new HBox(8);
            barRow.setAlignment(Pos.CENTER_LEFT);
            Label lblName = new Label(cfg.getName());
            lblName.setPrefWidth(140.0);
            lblName.setStyle("-fx-font-size: 11px; -fx-font-weight: 600; -fx-text-fill: #334155;");

            ProgressBar pb = new ProgressBar(cfg.getMaxScore() > 0 ? (double) score / cfg.getMaxScore() : 0);
            pb.setPrefHeight(10.0);
            HBox.setHgrow(pb, Priority.ALWAYS);
            pb.setMaxWidth(Double.MAX_VALUE);

            Label lblVal = new Label(score + "/" + cfg.getMaxScore() + "đ");
            lblVal.setPrefWidth(55.0);
            lblVal.setAlignment(Pos.CENTER_RIGHT);
            lblVal.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + (score >= cfg.getMaxScore() ? "#059669" : "#991B1B") + ";");

            barRow.getChildren().addAll(lblName, pb, lblVal);
            criteriaBarsBox.getChildren().add(barRow);
        }

        pieChartCriteria.setData(pieData);
    }

    private Map<Integer, Integer> calculateGroupScores() {
        return calculationService.calculateCriteriaGroupScores(currentSemester);
    }

    private void renderMissingAndSuggestions(int currentScore, int targetScore) {
        suggestedActivitiesBox.getChildren().clear();

        int missing = Math.max(0, targetScore - currentScore);
        if (missing == 0) {
            lblMissingScoreText.setText("Đã đạt điểm mục tiêu (" + targetScore + "đ)");
            lblMissingScoreText.setStyle("-fx-text-fill: #059669; -fx-font-weight: bold;");
        } else {
            lblMissingScoreText.setText("Thiếu " + missing + " điểm để đạt mục tiêu (" + targetScore + "đ)");
            lblMissingScoreText.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
        }

        List<Activity> unparticipated = new ArrayList<>();
        if (currentSemester.getActivities() != null) {
            for (Activity act : currentSemester.getActivities()) {
                if (!act.isParticipated()) {
                    unparticipated.add(act);
                }
            }
        }

        unparticipated.sort((a, b) -> Double.compare(b.getEfficiency(), a.getEfficiency()));

        if (unparticipated.isEmpty()) {
            Label noSug = new Label("Hiện không có hoạt động dự định nào. Bấm '+ Thêm' để bổ sung.");
            noSug.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B; -fx-font-style: italic;");
            suggestedActivitiesBox.getChildren().add(noSug);
            return;
        }

        for (Activity act : unparticipated) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: white; -fx-padding: 8 10; -fx-background-radius: 8; -fx-border-color: #FECACA; -fx-border-radius: 8;");

            Label dash = new Label("-");
            dash.setStyle("-fx-text-fill: #991B1B; -fx-font-weight: bold;");

            VBox infoBox = new VBox(2);
            Label nameLbl = new Label(act.getName());
            nameLbl.setWrapText(true);
            nameLbl.setStyle("-fx-font-weight: 600; -fx-text-fill: #1E293B;");
            Label subInfo = new Label("Nhóm: " + getGroupName(act.getCriteriaGroupId()) + " | Thời gian: ~" + act.getEstimatedHours() + "h | Ngày: " + act.getDate());
            subInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
            infoBox.getChildren().addAll(nameLbl, subInfo);
            HBox.setHgrow(infoBox, Priority.ALWAYS);

            Label badge = new Label("+" + act.getPoints() + "đ");
            badge.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B; -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 12;");

            Button btnJoin = new Button("Tham gia");
            btnJoin.setStyle("-fx-font-size: 11px; -fx-background-color: #991B1B; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand;");
            btnJoin.setOnAction(e -> handleMarkParticipated(act));

            row.getChildren().addAll(dash, infoBox, badge, btnJoin);
            suggestedActivitiesBox.getChildren().add(row);
        }
    }

    private void renderActivitiesList() {
        activitiesListBox.getChildren().clear();

        if (currentSemester.getActivities() == null || currentSemester.getActivities().isEmpty()) {
            Label noAct = new Label("Chưa có hoạt động nào.");
            noAct.setStyle("-fx-text-fill: #94A3B8; -fx-font-style: italic;");
            activitiesListBox.getChildren().add(noAct);
            return;
        }

        String filter = comboActivityFilter.getValue();
        for (Activity act : currentSemester.getActivities()) {
            if ("Đã tham gia".equals(filter) && !act.isParticipated()) continue;
            if ("Dự định".equals(filter) && act.isParticipated()) continue;

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 8 12; -fx-background-radius: 8; -fx-border-color: #E2E8F0; -fx-border-radius: 8;");

            VBox info = new VBox(2);
            Label name = new Label(act.getName());
            name.setWrapText(true);
            name.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
            Label sub = new Label("Nhóm: " + getGroupName(act.getCriteriaGroupId()) + " | Điểm: +" + act.getPoints() + "đ | " + act.getDate());
            sub.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
            info.getChildren().addAll(name, sub);
            HBox.setHgrow(info, Priority.ALWAYS);

            ComboBox<String> statusCombo = new ComboBox<>();
            statusCombo.getItems().addAll("Dự định", "Đã tham gia");
            statusCombo.setValue(act.isParticipated() ? "Đã tham gia" : "Dự định");
            statusCombo.setStyle("-fx-font-size: 11px;");

            statusCombo.setOnAction(e -> {
                boolean isPart = "Đã tham gia".equals(statusCombo.getValue());
                if (isPart && !act.isParticipated()) {
                    handleMarkParticipated(act);
                } else if (!isPart && act.isParticipated()) {
                    currentSemester.leaveActivity(act);
                    DialogHelper.saveOrWarn(storageService, appData);
                    refreshAllData();
                }
            });

            Button btnDel = new Button("Xóa");
            btnDel.setStyle("-fx-font-size: 11px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-cursor: hand;");
            btnDel.setOnAction(e -> {
                if (act.isParticipated()) {
                    currentSemester.leaveActivity(act);
                }
                currentSemester.getActivities().remove(act);
                DialogHelper.saveOrWarn(storageService, appData);
                refreshAllData();
            });

            row.getChildren().addAll(info, statusCombo, btnDel);
            activitiesListBox.getChildren().add(row);
        }
    }

    private String getGroupName(int groupId) {
        return RegulationsConfig.CRITERIA_GROUPS.stream()
            .filter(g -> g.getId() == groupId)
            .findFirst()
            .map(RegulationsConfig.CriteriaGroupConfig::getName)
            .orElse("Nhóm " + groupId);
    }

    private void handleMarkParticipated(Activity act) {
        // Kiểm tra trùng mã tiêu chí phụ (criterionSubCode)
        boolean duplicateSubCriterion = false;
        if (act.getCriterionSubCode() != null && !act.getCriterionSubCode().isBlank()) {
            for (Activity other : currentSemester.getActivities()) {
                if (other != act && other.isParticipated()
                    && act.getCriterionSubCode().equalsIgnoreCase(other.getCriterionSubCode())) {
                    duplicateSubCriterion = true;
                    break;
                }
            }
        }

        Map<Integer, Integer> scores = calculateGroupScores();
        int curGroupScore = scores.getOrDefault(act.getCriteriaGroupId(), 0);
        int maxGroupScore = RegulationsConfig.CRITERIA_GROUPS.stream()
            .filter(g -> g.getId() == act.getCriteriaGroupId())
            .findFirst().map(RegulationsConfig.CriteriaGroupConfig::getMaxScore).orElse(20);

        if (curGroupScore >= maxGroupScore || duplicateSubCriterion) {
            String reason = duplicateSubCriterion
                ? "hoạt động này trùng tiêu chí với một hoạt động bạn đã tham gia trước đó."
                : "nhóm tiêu chí '" + getGroupName(act.getCriteriaGroupId()) + "' đã đạt điểm tối đa (" + maxGroupScore + "đ).";
            DialogHelper.showWarning("Cảnh báo trùng tiêu chí",
                "Hoạt động này không được cộng thêm điểm do " + reason);
            currentSemester.joinActivity(act, false);
            DialogHelper.saveOrWarn(storageService, appData);
            refreshAllData();
            return;
        }

        int credited = currentSemester.joinActivity(act, true);
        boolean saved = DialogHelper.saveOrWarn(storageService, appData);
        refreshAllData();

        if (saved) {
            DialogHelper.showInfo("Thành công",
                "Đã ghi nhận tham gia hoạt động '" + act.getName() + "'. +" + credited + " điểm rèn luyện.");
        }
    }

    @FXML
    private void handleAddNewActivity() {
        if (currentSemester == null) {
            DialogHelper.showWarning("Chưa có học kỳ", "Vui lòng tạo học kỳ trước khi thêm hoạt động.");
            return;
        }
        Dialog<Activity> dialog = new Dialog<>();
        dialog.setTitle("Thêm hoạt động ngoại khóa mới");
        dialog.setHeaderText("Nhập thông tin hoạt động rèn luyện");

        ButtonType btnAddType = new ButtonType("Thêm", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAddType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField txtName = new TextField();
        txtName.setPromptText("Tên hoạt động (VD: Ngày hội việc làm SESIKO)");

        Spinner<Integer> spnPoints = new Spinner<>(1, 15, 3);
        Spinner<Integer> spnHours = new Spinner<>(1, 20, 2);

        ComboBox<String> comboGroup = new ComboBox<>();
        for (RegulationsConfig.CriteriaGroupConfig g : RegulationsConfig.CRITERIA_GROUPS) {
            comboGroup.getItems().add(g.getId() + ". " + g.getName() + " (Tối đa " + g.getMaxScore() + "đ)");
        }
        comboGroup.setValue(comboGroup.getItems().get(4));

        DatePicker dpDate = new DatePicker(LocalDate.now());

        grid.add(new Label("Tên hoạt động:"), 0, 0);
        grid.add(txtName, 1, 0);
        grid.add(new Label("Điểm cộng (+):"), 0, 1);
        grid.add(spnPoints, 1, 1);
        grid.add(new Label("Nhóm tiêu chí:"), 0, 2);
        grid.add(comboGroup, 1, 2);
        grid.add(new Label("Thời gian ước tính (h):"), 0, 3);
        grid.add(spnHours, 1, 3);
        grid.add(new Label("Ngày diễn ra:"), 0, 4);
        grid.add(dpDate, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnAddType) {
                String name = txtName.getText().trim();
                if (!name.isEmpty()) {
                    int groupId = Integer.parseInt(comboGroup.getValue().substring(0, 1));
                    String date = dpDate.getValue() != null ? dpDate.getValue().toString() : LocalDate.now().toString();
                    String suffix = UUID.randomUUID().toString().substring(0, 8);
                    return new Activity("act_" + suffix, name, spnPoints.getValue(),
                        groupId, "SUB_" + groupId + "_" + suffix, date, false, spnHours.getValue(), "");
                }
            }
            return null;
        });

        Optional<Activity> res = dialog.showAndWait();
        res.ifPresent(act -> {
            currentSemester.getActivities().add(act);

            String notifMsg = String.format("Bổ sung hoạt động \"%s\" (+%d điểm)", act.getName(), act.getPoints());
            currentSemester.getNotifications().add(0, notifMsg);

            boolean saved = DialogHelper.saveOrWarn(storageService, appData);
            refreshAllData();
            if (saved) {
                DialogHelper.showInfo("Thông báo", "Đã thêm hoạt động mới và cập nhật mục Thông báo.");
            }
        });
    }

    @FXML
    private void handleSelfGrading() {
        if (currentSemester == null) return;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Chấm điểm rèn luyện tự đánh giá");
        dialog.setHeaderText("Tự đánh giá điểm theo 5 nhóm tiêu chí (Thang 100)");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        Map<Integer, Integer> groupScores = calculateGroupScores();
        List<Spinner<Integer>> spinners = new ArrayList<>();

        int rowIdx = 0;
        for (RegulationsConfig.CriteriaGroupConfig cfg : RegulationsConfig.CRITERIA_GROUPS) {
            int currentVal = groupScores.getOrDefault(cfg.getId(), (int) (cfg.getMaxScore() * 0.8));
            Spinner<Integer> spn = new Spinner<>(0, cfg.getMaxScore(), currentVal);
            spn.setEditable(true);
            spinners.add(spn);

            grid.add(new Label(cfg.getName() + " (Tối đa " + cfg.getMaxScore() + "đ):"), 0, rowIdx);
            grid.add(spn, 1, rowIdx);
            rowIdx++;
        }

        dialog.getDialogPane().setContent(grid);
        Button btnOk = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        btnOk.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                for (int i = 0; i < spinners.size(); i++) {
                    DialogHelper.commitSpinnerValue(spinners.get(i), RegulationsConfig.CRITERIA_GROUPS.get(i).getName());
                }
            } catch (NumberFormatException nfe) {
                DialogHelper.showError("Lỗi nhập liệu", "Vui lòng nhập số nguyên hợp lệ cho các nhóm tiêu chí.");
                event.consume();
            } catch (IllegalArgumentException ex) {
                DialogHelper.showError("Lỗi nhập liệu", ex.getMessage());
                event.consume();
            }
        });

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            int total = 0;
            for (int i = 0; i < spinners.size(); i++) {
                total += DialogHelper.commitSpinnerValue(spinners.get(i), RegulationsConfig.CRITERIA_GROUPS.get(i).getName());
            }
            total = Math.min(100, total);
            currentSemester.setTrainingPointCurrent(total);
            txtCurrentTp.setText(String.valueOf(total));
            boolean saved = DialogHelper.saveOrWarn(storageService, appData);
            refreshAllData();
            if (saved) {
                DialogHelper.showInfo("Kết quả chấm điểm", "Điểm rèn luyện tự chấm của bạn là: " + total + " / 100 điểm.");
            }
        }
    }

    @FXML
    private void handleViewNotifications() {
        if (currentSemester == null || currentSemester.getNotifications() == null || currentSemester.getNotifications().isEmpty()) {
            DialogHelper.showInfo("Hộp thư thông báo", "Không có thông báo mới nào.");
            return;
        }
        StringBuilder sb = new StringBuilder("Danh sách thông báo gần đây:\n\n");
        for (String s : currentSemester.getNotifications()) {
            sb.append("- ").append(s).append("\n");
        }
        DialogHelper.showInfo("Thông báo hoạt động", sb.toString());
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
