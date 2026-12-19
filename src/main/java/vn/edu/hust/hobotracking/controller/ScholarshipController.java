package vn.edu.hust.hobotracking.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import vn.edu.hust.hobotracking.config.RegulationsConfig;
import vn.edu.hust.hobotracking.model.AppData;
import vn.edu.hust.hobotracking.model.Scholarship;
import vn.edu.hust.hobotracking.model.ScholarshipDocument;
import vn.edu.hust.hobotracking.model.ScholarshipResult;
import vn.edu.hust.hobotracking.model.Semester;
import vn.edu.hust.hobotracking.service.CalculationService;
import vn.edu.hust.hobotracking.service.ProbabilityEstimator;
import vn.edu.hust.hobotracking.service.StorageService;
import vn.edu.hust.hobotracking.util.DialogHelper;

import java.util.Optional;
import java.util.UUID;

/**
 * Controller cho Chức năng 4: "Học bổng và Dự báo"
 */
public class ScholarshipController implements NavigableController {

    @FXML private Button btnBack;
    @FXML private VBox scholarshipListBox;

    @FXML private Label lblDetailTitle;
    @FXML private Label lblKkhtProbBadge;
    @FXML private Label lblCurrentGpa;
    @FXML private Label lblEffectiveTp;

    @FXML private Label lblCheckA_Gpa;
    @FXML private Label lblCheckA_Tp;
    @FXML private Label lblProbA;

    @FXML private Label lblCheckB_Gpa;
    @FXML private Label lblCheckB_Tp;
    @FXML private Label lblProbB;

    @FXML private Label lblCheckC_Gpa;
    @FXML private Label lblCheckC_Tp;
    @FXML private Label lblProbC;

    @FXML private Label lblConclusion;
    @FXML private Label lblActionAdvice;

    @FXML private ComboBox<String> comboTpStrategy;
    @FXML private TextField txtBenchmarkGpa;
    @FXML private TextField txtBenchmarkTp;

    private CalculationService calculationService;
    private ProbabilityEstimator probabilityEstimator;
    private StorageService storageService;
    private AppData appData;
    private Semester currentSemester;
    private Runnable backHandler;

    public void setBackHandler(Runnable backHandler) {
        this.backHandler = backHandler;
    }

    public void initialize() {
        this.calculationService = new CalculationService();
        this.probabilityEstimator = new ProbabilityEstimator();
        this.storageService = NavigationManager.getStorageService();
        this.appData = storageService.loadData();
        this.currentSemester = appData.getCurrentSemester();

        loadSavedBenchmarkInputs();
        setupStrategyCombo();
        refreshAllData();
    }

    private Scholarship findAutoKkhtScholarship() {
        if (appData == null || appData.getScholarships() == null) return null;
        for (Scholarship s : appData.getScholarships()) {
            if (s.isAutoKkht()) return s;
        }
        return null;
    }

    private void loadSavedBenchmarkInputs() {
        Scholarship kkht = findAutoKkhtScholarship();
        if (kkht != null) {
            if (kkht.getHistoricalCutoffGpa() != null) {
                txtBenchmarkGpa.setText(String.format(java.util.Locale.US, "%.2f", kkht.getHistoricalCutoffGpa()));
            }
            if (kkht.getHistoricalCutoffTp() != null) {
                txtBenchmarkTp.setText(String.valueOf(kkht.getHistoricalCutoffTp()));
            }
        }
    }

    private void setupStrategyCombo() {
        for (RegulationsConfig.TrainingPointStrategy st : RegulationsConfig.TrainingPointStrategy.values()) {
            comboTpStrategy.getItems().add(st.getDescription());
        }
        comboTpStrategy.setValue(appData.getTrainingPointStrategy().getDescription());

        comboTpStrategy.setOnAction(e -> {
            String selected = comboTpStrategy.getValue();
            for (RegulationsConfig.TrainingPointStrategy st : RegulationsConfig.TrainingPointStrategy.values()) {
                if (st.getDescription().equals(selected)) {
                    appData.setTrainingPointStrategy(st);
                    DialogHelper.saveOrWarn(storageService, appData);
                    refreshAllData();
                    break;
                }
            }
        });
    }

    public void refreshAllData() {
        if (currentSemester == null) return;

        double gpa = calculationService.calculateSemesterGpa(currentSemester);
        int curTp = currentSemester.getTrainingPointCurrent();
        int prevTp = currentSemester.getTrainingPointPrevious();

        int effectiveTp = probabilityEstimator.resolveEffectiveTrainingPoint(
            curTp, prevTp, appData.getTrainingPointStrategy()
        );

        lblDetailTitle.setText("Học bổng KKHT - " + currentSemester.getName());
        lblCurrentGpa.setText(String.format("%.2f", gpa));
        lblEffectiveTp.setText(String.valueOf(effectiveTp));

        Scholarship kkhtSch = findAutoKkhtScholarship();
        Double customBenchGpa = kkhtSch != null ? kkhtSch.getHistoricalCutoffGpa() : null;
        Integer customBenchTp = kkhtSch != null ? kkhtSch.getHistoricalCutoffTp() : null;

        ScholarshipResult res = probabilityEstimator.evaluateKkht(
            gpa, curTp, prevTp, appData.getTrainingPointStrategy(), currentSemester,
            customBenchGpa, customBenchTp
        );

        lblCheckA_Gpa.setText(res.isEligibleA_Gpa() ? "✓ (>= 3.6)" : String.format("✗ (Thiếu %.2f)", res.getMissingA_Gpa()));
        lblCheckA_Gpa.setStyle(res.isEligibleA_Gpa() ? "-fx-text-fill: #059669; -fx-font-weight: bold;" : "-fx-text-fill: #DC2626; -fx-font-weight: bold;");
        lblCheckA_Tp.setText(res.isEligibleA_Tp() ? "✓ (>= 90)" : String.format("✗ (Thiếu %dđ)", res.getMissingA_Tp()));
        lblCheckA_Tp.setStyle(res.isEligibleA_Tp() ? "-fx-text-fill: #059669; -fx-font-weight: bold;" : "-fx-text-fill: #DC2626; -fx-font-weight: bold;");
        lblProbA.setText(res.getProbA() > 0 ? String.format("%.0f%%", res.getProbA()) : "0%");

        lblCheckB_Gpa.setText(res.isEligibleB_Gpa() ? "✓ (>= 3.2)" : String.format("✗ (Thiếu %.2f)", res.getMissingB_Gpa()));
        lblCheckB_Gpa.setStyle(res.isEligibleB_Gpa() ? "-fx-text-fill: #059669; -fx-font-weight: bold;" : "-fx-text-fill: #DC2626; -fx-font-weight: bold;");
        lblCheckB_Tp.setText(res.isEligibleB_Tp() ? "✓ (>= 80)" : String.format("✗ (Thiếu %dđ)", res.getMissingB_Tp()));
        lblCheckB_Tp.setStyle(res.isEligibleB_Tp() ? "-fx-text-fill: #059669; -fx-font-weight: bold;" : "-fx-text-fill: #DC2626; -fx-font-weight: bold;");
        lblProbB.setText(res.getProbB() > 0 ? String.format("%.0f%%", res.getProbB()) : "0%");

        lblCheckC_Gpa.setText(res.isEligibleC_Gpa() ? "✓ (>= 2.5)" : String.format("✗ (Thiếu %.2f)", res.getMissingC_Gpa()));
        lblCheckC_Gpa.setStyle(res.isEligibleC_Gpa() ? "-fx-text-fill: #059669; -fx-font-weight: bold;" : "-fx-text-fill: #DC2626; -fx-font-weight: bold;");
        lblCheckC_Tp.setText(res.isEligibleC_Tp() ? "✓ (>= 70)" : String.format("✗ (Thiếu %dđ)", res.getMissingC_Tp()));
        lblCheckC_Tp.setStyle(res.isEligibleC_Tp() ? "-fx-text-fill: #059669; -fx-font-weight: bold;" : "-fx-text-fill: #DC2626; -fx-font-weight: bold;");
        lblProbC.setText(res.getProbC() > 0 ? String.format("%.0f%%", res.getProbC()) : "0%");

        double maxProb = Math.max(res.getProbA(), Math.max(res.getProbB(), res.getProbC()));
        lblKkhtProbBadge.setText(String.format("%.0f%% (Ước lượng)", maxProb > 0 ? maxProb : 0));

        lblConclusion.setText(res.getConclusionText());
        lblActionAdvice.setText(res.getActionSuggestion());

        renderScholarshipCards(gpa, effectiveTp, maxProb);
    }

    private void renderScholarshipCards(double gpa, int effectiveTp, double kkhtMaxProb) {
        scholarshipListBox.getChildren().clear();

        for (Scholarship sch : appData.getScholarships()) {
            VBox cardWrapper = new VBox(8);
            cardWrapper.setStyle(sch.isAutoKkht()
                ? "-fx-background-color: #FEF2F2; -fx-padding: 12 14; -fx-background-radius: 10; -fx-border-color: #991B1B; -fx-border-width: 1.5; -fx-border-radius: 10;"
                : "-fx-background-color: white; -fx-padding: 12 14; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");

            HBox topRow = new HBox(10);
            topRow.setAlignment(Pos.CENTER_LEFT);

            VBox info = new VBox(3);
            Label nameLbl = new Label(sch.getName());
            nameLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B; -fx-font-size: 13px;");

            String deadlineText = sch.getDeadline() != null ? "Hạn: " + sch.getDeadline() : "Xét theo kỳ";
            Label dueLbl = new Label(deadlineText + " | Yêu cầu: GPA >= " + sch.getMinGpa() + ", ĐRL >= " + sch.getMinTrainingPoint());
            dueLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
            info.getChildren().addAll(nameLbl, dueLbl);
            HBox.setHgrow(info, Priority.ALWAYS);

            double prob = sch.isAutoKkht()
                ? kkhtMaxProb
                : probabilityEstimator.estimateProbability(
                    gpa, effectiveTp, sch.getMinGpa(), sch.getMinTrainingPoint(),
                    sch.getHistoricalCutoffGpa(), sch.getHistoricalCutoffTp()
                );
            sch.setEstimatedProbability(prob);

            Label badge = new Label(String.format("%.0f%% (Ước lượng)", prob));
            badge.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 8;");
            if (prob >= 70.0) {
                badge.setStyle(badge.getStyle() + "-fx-background-color: #D1FAE5; -fx-text-fill: #065F46;");
            } else if (prob >= 40.0) {
                badge.setStyle(badge.getStyle() + "-fx-background-color: #DBEAFE; -fx-text-fill: #1E40AF;");
            } else {
                badge.setStyle(badge.getStyle() + "-fx-background-color: #F1F5F9; -fx-text-fill: #64748B;");
            }

            Button btnEdit = new Button("Sửa");
            btnEdit.setStyle("-fx-font-size: 11px; -fx-background-color: #E2E8F0; -fx-background-radius: 6; -fx-cursor: hand;");
            btnEdit.setOnAction(e -> handleEditScholarship(sch));

            topRow.getChildren().addAll(info, badge, btnEdit);
            if (!sch.isAutoKkht()) {
                Button btnDel = new Button("Xóa");
                btnDel.setStyle("-fx-font-size: 11px; -fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-cursor: hand;");
                btnDel.setOnAction(e -> {
                    appData.getScholarships().remove(sch);
                    DialogHelper.saveOrWarn(storageService, appData);
                    refreshAllData();
                });
                topRow.getChildren().add(btnDel);
            }

            cardWrapper.getChildren().add(topRow);

            // Checklist hồ sơ giấy tờ
            VBox docBox = new VBox(4);
            docBox.setStyle("-fx-padding: 6 0 0 0; -fx-border-color: #E2E8F0 transparent transparent transparent;");

            HBox docHeader = new HBox(8);
            docHeader.setAlignment(Pos.CENTER_LEFT);
            Label docTitle = new Label("Checklist hồ sơ & giấy tờ:");
            docTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #475569;");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label note7Days = new Label("Lưu ý xin bảng điểm trước 7 ngày");
            note7Days.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #DC2626;");
            Button btnAddDoc = new Button("+ Giấy tờ");
            btnAddDoc.setStyle("-fx-font-size: 10px; -fx-background-color: #E2E8F0; -fx-background-radius: 4; -fx-cursor: hand;");
            btnAddDoc.setOnAction(e -> handleAddDocument(sch));
            docHeader.getChildren().addAll(docTitle, sp, note7Days, btnAddDoc);
            docBox.getChildren().add(docHeader);

            for (ScholarshipDocument doc : sch.getDocuments()) {
                HBox docRow = new HBox(6);
                docRow.setAlignment(Pos.CENTER_LEFT);
                CheckBox chk = new CheckBox(doc.getTitle());
                chk.setSelected(doc.isChecked());
                chk.setStyle(doc.isChecked()
                    ? "-fx-font-size: 11px; -fx-text-fill: #94A3B8; -fx-strikethrough: true;"
                    : "-fx-font-size: 11px; -fx-text-fill: #334155;");
                chk.selectedProperty().addListener((obs, o, n) -> {
                    doc.setChecked(n);
                    DialogHelper.saveOrWarn(storageService, appData);
                    refreshAllData();
                });
                docRow.getChildren().add(chk);
                docBox.getChildren().add(docRow);
            }

            cardWrapper.getChildren().add(docBox);
            scholarshipListBox.getChildren().add(cardWrapper);
        }
    }

    private void handleAddDocument(Scholarship sch) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Thêm giấy tờ hồ sơ");
        dialog.setHeaderText("Học bổng: " + sch.getName());
        dialog.setContentText("Tên giấy tờ:");
        dialog.showAndWait().ifPresent(title -> {
            if (!title.trim().isEmpty()) {
                sch.getDocuments().add(new ScholarshipDocument(
                    "doc_" + UUID.randomUUID().toString().substring(0, 8), title.trim(), false
                ));
                DialogHelper.saveOrWarn(storageService, appData);
                refreshAllData();
            }
        });
    }

    @FXML
    private void handleAddNewScholarship() {
        showScholarshipDialog(null);
    }

    private void handleEditScholarship(Scholarship existing) {
        showScholarshipDialog(existing);
    }

    private void showScholarshipDialog(Scholarship existing) {
        Dialog<Scholarship> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Thêm học bổng mới" : "Chỉnh sửa học bổng");
        dialog.setHeaderText("Nhập thông tin điều kiện học bổng");

        ButtonType btnSaveType = new ButtonType("Lưu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSaveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField txtName = new TextField(existing != null ? existing.getName() : "");
        txtName.setPromptText("VD: Học bổng Samsung, Viettel");

        TextField txtDeadline = new TextField(existing != null && existing.getDeadline() != null ? existing.getDeadline() : "T8/2026");
        TextField txtMinGpa = new TextField(existing != null ? String.valueOf(existing.getMinGpa()) : "3.2");
        TextField txtMinTp = new TextField(existing != null ? String.valueOf(existing.getMinTrainingPoint()) : "80");
        TextField txtDesc = new TextField(existing != null && existing.getDescription() != null ? existing.getDescription() : "");

        grid.add(new Label("Tên học bổng:"), 0, 0);
        grid.add(txtName, 1, 0);
        grid.add(new Label("Hạn nộp:"), 0, 1);
        grid.add(txtDeadline, 1, 1);
        grid.add(new Label("GPA tối thiểu:"), 0, 2);
        grid.add(txtMinGpa, 1, 2);
        grid.add(new Label("ĐRL tối thiểu:"), 0, 3);
        grid.add(txtMinTp, 1, 3);
        grid.add(new Label("Mô tả:"), 0, 4);
        grid.add(txtDesc, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Button btnSave = (Button) dialog.getDialogPane().lookupButton(btnSaveType);
        btnSave.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                String name = txtName.getText().trim();
                if (name.isEmpty()) throw new IllegalArgumentException("Tên học bổng không được để trống.");
                double minGpa = Double.parseDouble(txtMinGpa.getText().trim());
                int minTp = Integer.parseInt(txtMinTp.getText().trim());
                CalculationService.validateGpa(minGpa, "GPA tối thiểu");
                CalculationService.validateTrainingPoint(minTp, "ĐRL tối thiểu");
            } catch (NumberFormatException nfe) {
                DialogHelper.showError("Lỗi nhập liệu", "Vui lòng nhập đúng định dạng số cho GPA và ĐRL tối thiểu.");
                event.consume();
            } catch (Exception ex) {
                DialogHelper.showError("Lỗi nhập liệu", ex.getMessage());
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == btnSaveType) {
                String name = txtName.getText().trim();
                double minGpa = Double.parseDouble(txtMinGpa.getText().trim());
                int minTp = Integer.parseInt(txtMinTp.getText().trim());

                Scholarship s = existing != null ? existing : new Scholarship();
                if (s.getId() == null) s.setId("sch_" + UUID.randomUUID().toString().substring(0, 8));
                s.setName(name);
                s.setDeadline(txtDeadline.getText().trim());
                s.setMinGpa(minGpa);
                s.setMinTrainingPoint(minTp);
                s.setDescription(txtDesc.getText().trim());
                return s;
            }
            return null;
        });

        Optional<Scholarship> res = dialog.showAndWait();
        res.ifPresent(sch -> {
            if (existing == null) {
                appData.getScholarships().add(sch);
            }
            DialogHelper.saveOrWarn(storageService, appData);
            refreshAllData();
        });
    }

    @FXML
    private void handleApplyBenchmark() {
        try {
            double gpa = Double.parseDouble(txtBenchmarkGpa.getText().trim());
            int tp = Integer.parseInt(txtBenchmarkTp.getText().trim());
            CalculationService.validateGpa(gpa, "Điểm chuẩn GPA");
            CalculationService.validateTrainingPoint(tp, "Điểm chuẩn ĐRL");

            for (Scholarship s : appData.getScholarships()) {
                if (s.isAutoKkht()) {
                    s.setHistoricalCutoffGpa(gpa);
                    s.setHistoricalCutoffTp(tp);
                }
            }
            boolean saved = DialogHelper.saveOrWarn(storageService, appData);
            refreshAllData();
            if (saved) {
                DialogHelper.showInfo("Cập nhật", "Đã cập nhật điểm chuẩn tham khảo kỳ trước và tính lại bảng dự báo KKHT.");
            }
        } catch (NumberFormatException nfe) {
            DialogHelper.showError("Lỗi nhập liệu", "Vui lòng nhập số hợp lệ cho điểm chuẩn GPA (0.0 - 4.0) và ĐRL (0 - 100).");
        } catch (Exception ex) {
            DialogHelper.showError("Lỗi", ex.getMessage());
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
