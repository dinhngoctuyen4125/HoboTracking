package vn.edu.hust.hobotracking.util;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import vn.edu.hust.hobotracking.model.AppData;
import vn.edu.hust.hobotracking.model.Course;
import vn.edu.hust.hobotracking.service.CalculationService;
import vn.edu.hust.hobotracking.service.StorageService;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Tiện ích hiển thị thông báo, hộp thoại xác nhận và hộp thoại Thêm/Sửa môn học.
 * Kiểm tra tính hợp lệ dữ liệu chặt chẽ theo yêu cầu đề bài:
 * - Điểm 0 - 10
 * - Tín chỉ > 0
 * - Tổng trọng số = 100%
 */
public class DialogHelper {

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("Lỗi nhập liệu");
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Lưu dữ liệu và cảnh báo người dùng nếu không ghi được xuống SQLite
     */
    public static boolean saveOrWarn(StorageService storageService, AppData appData) {
        boolean saved = storageService.saveData(appData);
        if (!saved) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Lưu thất bại");
            alert.setHeaderText("Chưa lưu được dữ liệu");
            alert.setContentText("Thay đổi vừa rồi chưa được ghi vào database và sẽ mất khi bạn rời màn hình này.");
            alert.showAndWait();
        }
        return saved;
    }

    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Đồng bộ giá trị người dùng gõ tay trên Spinner editable trước khi đọc getValue()
     */
    public static int commitSpinnerValue(Spinner<Integer> spinner, String fieldName) {
        if (spinner.isEditable()) {
            String text = spinner.getEditor().getText();
            if (text == null || text.trim().isEmpty()) {
                throw new IllegalArgumentException(fieldName + " không được để trống.");
            }
            int parsed = Integer.parseInt(text.trim());
            SpinnerValueFactory.IntegerSpinnerValueFactory factory =
                (SpinnerValueFactory.IntegerSpinnerValueFactory) spinner.getValueFactory();
            if (parsed < factory.getMin() || parsed > factory.getMax()) {
                throw new IllegalArgumentException(fieldName + " phải nằm trong khoảng ["
                    + factory.getMin() + " - " + factory.getMax() + "].");
            }
            factory.setValue(parsed);
        }
        return spinner.getValue();
    }

    /**
     * Hộp thoại nhập / sửa môn học kèm kiểm tra ràng buộc nghiệp vụ
     */
    public static Optional<Course> showCourseDialog(Course existingCourse) {
        Dialog<Course> dialog = new Dialog<>();
        dialog.setTitle(existingCourse == null ? "Thêm môn học mới" : "Chỉnh sửa môn học");
        dialog.setHeaderText(existingCourse == null ? "Nhập thông tin học phần Bách Khoa" : "Cập nhật điểm và trọng số");

        ButtonType btnSaveType = new ButtonType("Lưu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSaveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField txtCode = new TextField();
        txtCode.setPromptText("Ví dụ: MI1121, ME2016E");

        TextField txtName = new TextField();
        txtName.setPromptText("Ví dụ: Giải tích II, Vẽ kỹ thuật");

        Spinner<Integer> spnCredits = new Spinner<>(1, 12, 3);
        spnCredits.setEditable(true);

        ComboBox<String> comboWeight = new ComboBox<>();
        comboWeight.getItems().addAll("30-70 (30% QT - 70% CK)", "40-60 (40% QT - 60% CK)", "50-50 (50% QT - 50% CK)", "Tùy chỉnh");
        comboWeight.setValue("30-70 (30% QT - 70% CK)");

        TextField txtCustomMidWeight = new TextField("30");
        TextField txtCustomFinalWeight = new TextField("70");
        txtCustomMidWeight.setDisable(true);
        txtCustomFinalWeight.setDisable(true);

        comboWeight.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.startsWith("Tùy chỉnh")) {
                txtCustomMidWeight.setDisable(false);
                txtCustomFinalWeight.setDisable(false);
            } else if (newVal != null && newVal.startsWith("30-70")) {
                txtCustomMidWeight.setText("30");
                txtCustomFinalWeight.setText("70");
                txtCustomMidWeight.setDisable(true);
                txtCustomFinalWeight.setDisable(true);
            } else if (newVal != null && newVal.startsWith("40-60")) {
                txtCustomMidWeight.setText("40");
                txtCustomFinalWeight.setText("60");
                txtCustomMidWeight.setDisable(true);
                txtCustomFinalWeight.setDisable(true);
            } else if (newVal != null && newVal.startsWith("50-50")) {
                txtCustomMidWeight.setText("50");
                txtCustomFinalWeight.setText("50");
                txtCustomMidWeight.setDisable(true);
                txtCustomFinalWeight.setDisable(true);
            }
        });

        TextField txtMidGrade = new TextField();
        txtMidGrade.setPromptText("Thang 10 (Ví dụ: 10.0, 9.5)");

        TextField txtFinalGrade = new TextField();
        txtFinalGrade.setPromptText("Bỏ trống nếu chưa có điểm thi");

        TextField txtExpectedFinalGrade = new TextField();
        txtExpectedFinalGrade.setPromptText("Điểm dự kiến nếu chưa thi (tùy chọn)");

        CheckBox chkCountInGpa = new CheckBox("Tính vào GPA");
        chkCountInGpa.setSelected(true);

        // Nạp dữ liệu cũ nếu là chế độ Sửa (Edit)
        if (existingCourse != null) {
            txtCode.setText(existingCourse.getCode());
            txtName.setText(existingCourse.getName());
            spnCredits.getValueFactory().setValue(existingCourse.getCredits());
            
            double mw = existingCourse.getMidtermWeight();
            double fw = existingCourse.getFinalWeight();
            txtCustomMidWeight.setText(String.valueOf(mw));
            txtCustomFinalWeight.setText(String.valueOf(fw));

            if (mw == 30 && fw == 70) comboWeight.setValue("30-70 (30% QT - 70% CK)");
            else if (mw == 40 && fw == 60) comboWeight.setValue("40-60 (40% QT - 60% CK)");
            else if (mw == 50 && fw == 50) comboWeight.setValue("50-50 (50% QT - 50% CK)");
            else {
                comboWeight.setValue("Tùy chỉnh");
                txtCustomMidWeight.setDisable(false);
                txtCustomFinalWeight.setDisable(false);
            }

            if (existingCourse.getMidtermGrade() != null) {
                txtMidGrade.setText(String.valueOf(existingCourse.getMidtermGrade()));
            }
            if (existingCourse.getFinalGrade() != null) {
                txtFinalGrade.setText(String.valueOf(existingCourse.getFinalGrade()));
            }
            if (existingCourse.getExpectedFinalGrade() != null) {
                txtExpectedFinalGrade.setText(String.valueOf(existingCourse.getExpectedFinalGrade()));
            }
            chkCountInGpa.setSelected(existingCourse.isCountInGpa());
        }

        grid.add(new Label("Mã học phần:"), 0, 0);
        grid.add(txtCode, 1, 0);
        grid.add(new Label("Tên môn học:"), 0, 1);
        grid.add(txtName, 1, 1);
        grid.add(new Label("Số tín chỉ (>0):"), 0, 2);
        grid.add(spnCredits, 1, 2);
        grid.add(new Label("Trọng số QT - CK:"), 0, 3);
        javafx.scene.layout.HBox weightSelectBox = new javafx.scene.layout.HBox(6);
        Button btnW3070 = new Button("30-70");
        Button btnW4060 = new Button("40-60");
        Button btnW5050 = new Button("50-50");
        btnW3070.setOnAction(e -> comboWeight.setValue("30-70 (30% QT - 70% CK)"));
        btnW4060.setOnAction(e -> comboWeight.setValue("40-60 (40% QT - 60% CK)"));
        btnW5050.setOnAction(e -> comboWeight.setValue("50-50 (50% QT - 50% CK)"));
        weightSelectBox.getChildren().addAll(comboWeight, btnW3070, btnW4060, btnW5050);
        grid.add(weightSelectBox, 1, 3);
        grid.add(new Label("Trọng số chi tiết (%):"), 0, 4);
        
        GridPane weightPane = new GridPane();
        weightPane.setHgap(6);
        weightPane.add(new Label("QT:"), 0, 0);
        weightPane.add(txtCustomMidWeight, 1, 0);
        weightPane.add(new Label("CK:"), 2, 0);
        weightPane.add(txtCustomFinalWeight, 3, 0);
        grid.add(weightPane, 1, 4);

        grid.add(new Label("Điểm quá trình (ĐQT):"), 0, 5);
        grid.add(txtMidGrade, 1, 5);
        grid.add(new Label("Điểm cuối kỳ (ĐCK):"), 0, 6);
        grid.add(txtFinalGrade, 1, 6);
        grid.add(new Label("Điểm CK dự kiến:"), 0, 7);
        grid.add(txtExpectedFinalGrade, 1, 7);
        grid.add(chkCountInGpa, 1, 8);

        dialog.getDialogPane().setContent(grid);

        // Validation logic khi nhấn OK
        final Button btnOk = (Button) dialog.getDialogPane().lookupButton(btnSaveType);
        btnOk.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                String code = txtCode.getText().trim();
                String name = txtName.getText().trim();
                if (code.isEmpty() || name.isEmpty()) {
                    throw new IllegalArgumentException("Mã học phần và tên môn học không được để trống!");
                }

                int credits = commitSpinnerValue(spnCredits, "Số tín chỉ");
                CalculationService.validateCredits(credits);

                double midWeight = Double.parseDouble(txtCustomMidWeight.getText().trim());
                double finalWeight = Double.parseDouble(txtCustomFinalWeight.getText().trim());
                CalculationService.validateWeights(midWeight, finalWeight);

                Double midGrade = null;
                if (!txtMidGrade.getText().trim().isEmpty()) {
                    midGrade = Double.parseDouble(txtMidGrade.getText().trim());
                    CalculationService.validateScore(midGrade, "Điểm quá trình");
                }

                Double finalGrade = null;
                if (!txtFinalGrade.getText().trim().isEmpty()) {
                    finalGrade = Double.parseDouble(txtFinalGrade.getText().trim());
                    CalculationService.validateScore(finalGrade, "Điểm cuối kỳ");
                }

                Double expFinalGrade = null;
                if (!txtExpectedFinalGrade.getText().trim().isEmpty()) {
                    expFinalGrade = Double.parseDouble(txtExpectedFinalGrade.getText().trim());
                    CalculationService.validateScore(expFinalGrade, "Điểm CK dự kiến");
                }

            } catch (NumberFormatException nfe) {
                showError("Định dạng số không hợp lệ", "Vui lòng nhập đúng định dạng số cho điểm và trọng số!");
                event.consume();
            } catch (Exception ex) {
                showError("Lỗi nhập liệu", ex.getMessage());
                event.consume();
            }
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnSaveType) {
                Course course = new Course();
                if (existingCourse != null) {
                    if (existingCourse.getChapters() != null) {
                        course.setChapters(new ArrayList<>(existingCourse.getChapters()));
                    }
                    if (existingCourse.getHomeworks() != null) {
                        course.setHomeworks(new ArrayList<>(existingCourse.getHomeworks()));
                    }
                }
                course.setCode(txtCode.getText().trim());
                course.setName(txtName.getText().trim());
                course.setCredits(commitSpinnerValue(spnCredits, "Số tín chỉ"));
                course.setMidtermWeight(Double.parseDouble(txtCustomMidWeight.getText().trim()));
                course.setFinalWeight(Double.parseDouble(txtCustomFinalWeight.getText().trim()));
                
                String midStr = txtMidGrade.getText().trim();
                course.setMidtermGrade(midStr.isEmpty() ? null : Double.parseDouble(midStr));

                String finStr = txtFinalGrade.getText().trim();
                course.setFinalGrade(finStr.isEmpty() ? null : Double.parseDouble(finStr));

                String expStr = txtExpectedFinalGrade.getText().trim();
                course.setExpectedFinalGrade(expStr.isEmpty() ? null : Double.parseDouble(expStr));

                course.setCountInGpa(chkCountInGpa.isSelected());
                return course;
            }
            return null;
        });

        return dialog.showAndWait();
    }
}
