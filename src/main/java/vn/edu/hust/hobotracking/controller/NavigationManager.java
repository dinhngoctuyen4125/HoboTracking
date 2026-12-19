package vn.edu.hust.hobotracking.controller;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import vn.edu.hust.hobotracking.service.StorageService;
import vn.edu.hust.hobotracking.util.DialogHelper;

import java.io.IOException;

/**
 * Quản lý điều hướng chuyển đổi màn hình giữa Trang chủ và 4 chức năng,
 * kèm hiệu ứng chuyển trang mượt (Fade + Trượt ngang theo chiều điều hướng).
 */
public class NavigationManager {

    private static final double DEFAULT_WIDTH = 600;
    private static final double DEFAULT_HEIGHT = 820;
    private static final Duration TRANSITION_DURATION = Duration.millis(230);
    private static final double SLIDE_DISTANCE = 28.0;
    private static final Interpolator EASE_OUT_CUBIC = Interpolator.SPLINE(0.22, 1.0, 0.36, 1.0);

    private static Stage primaryStage;
    private static StorageService sharedStorageService;

    public static StorageService getStorageService() {
        if (sharedStorageService == null) {
            sharedStorageService = new StorageService();
        }
        return sharedStorageService;
    }

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static void navigateToHome() {
        navigate("/fxml/MainView.fxml", "Hobo Tracking - Trang chủ (ĐHBK Hà Nội)", false, false);
    }

    public static void navigateToGpaCalculator() {
        navigate("/fxml/GpaCalculatorView.fxml", "Hobo Tracking - Công cụ tính GPA", true, true);
    }

    public static void navigateToProgressTracker() {
        navigate("/fxml/ProgressTrackerView.fxml", "Hobo Tracking - Theo dõi tiến độ", true, true);
    }

    public static void navigateToTrainingPoints() {
        navigate("/fxml/TrainingPointView.fxml", "Hobo Tracking - Điểm rèn luyện", true, true);
    }

    public static void navigateToScholarships() {
        navigate("/fxml/ScholarshipView.fxml", "Hobo Tracking - Học bổng & Dự báo", true, true);
    }

    private static void navigate(String fxmlPath, String title, boolean attachBackHandler, boolean forward) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationManager.class.getResource(fxmlPath));
            Parent root = loader.load();
            if (attachBackHandler && loader.getController() instanceof NavigableController navigable) {
                navigable.setBackHandler(NavigationManager::navigateToHome);
            }
            applyScene(root, title, forward);
        } catch (IOException e) {
            e.printStackTrace();
            DialogHelper.showError("Lỗi điều hướng", "Không thể mở giao diện (" + fxmlPath + "): " + e.getMessage());
        }
    }

    private static void applyScene(Parent nextView, String title, boolean forward) {
        if (primaryStage == null) return;
        Scene currentScene = primaryStage.getScene();
        if (currentScene == null) {
            StackPane container = new StackPane(nextView);
            container.setStyle("-fx-background-color: #F8FAFC;");
            primaryStage.setScene(new Scene(container, DEFAULT_WIDTH, DEFAULT_HEIGHT));
            playInitialFadeUp(nextView);
        } else if (currentScene.getRoot() instanceof StackPane container) {
            Node previousView = container.getChildren().isEmpty() ? null : container.getChildren().get(container.getChildren().size() - 1);
            nextView.setOpacity(0.0);
            nextView.setTranslateX(forward ? SLIDE_DISTANCE : -SLIDE_DISTANCE);
            container.getChildren().add(nextView);

            FadeTransition fadeIn = new FadeTransition(TRANSITION_DURATION, nextView);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.setInterpolator(EASE_OUT_CUBIC);

            TranslateTransition slideIn = new TranslateTransition(TRANSITION_DURATION, nextView);
            slideIn.setFromX(forward ? SLIDE_DISTANCE : -SLIDE_DISTANCE);
            slideIn.setToX(0.0);
            slideIn.setInterpolator(EASE_OUT_CUBIC);

            ParallelTransition transition = new ParallelTransition(fadeIn, slideIn);
            if (previousView != null) {
                FadeTransition fadeOut = new FadeTransition(Duration.millis(170), previousView);
                fadeOut.setFromValue(1.0);
                fadeOut.setToValue(0.0);
                fadeOut.setInterpolator(EASE_OUT_CUBIC);

                TranslateTransition slideOut = new TranslateTransition(Duration.millis(170), previousView);
                slideOut.setFromX(0.0);
                slideOut.setToX(forward ? -SLIDE_DISTANCE * 0.45 : SLIDE_DISTANCE * 0.45);
                slideOut.setInterpolator(EASE_OUT_CUBIC);

                transition.getChildren().addAll(fadeOut, slideOut);
            }

            transition.setOnFinished(e -> {
                nextView.setOpacity(1.0);
                nextView.setTranslateX(0.0);
                container.getChildren().setAll(nextView);
            });
            transition.play();
        } else {
            StackPane container = new StackPane(nextView);
            container.setStyle("-fx-background-color: #F8FAFC;");
            currentScene.setRoot(container);
            playInitialFadeUp(nextView);
        }
        primaryStage.setTitle(title);
        primaryStage.show();
    }

    private static void playInitialFadeUp(Node view) {
        view.setOpacity(0.0);
        view.setTranslateY(12.0);

        FadeTransition fade = new FadeTransition(Duration.millis(240), view);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setInterpolator(EASE_OUT_CUBIC);

        TranslateTransition slide = new TranslateTransition(Duration.millis(240), view);
        slide.setFromY(12.0);
        slide.setToY(0.0);
        slide.setInterpolator(EASE_OUT_CUBIC);

        new ParallelTransition(fade, slide).play();
    }
}
