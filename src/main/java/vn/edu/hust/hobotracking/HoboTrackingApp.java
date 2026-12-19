package vn.edu.hust.hobotracking;

import javafx.application.Application;
import javafx.stage.Stage;
import vn.edu.hust.hobotracking.controller.NavigationManager;


public class HoboTrackingApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Hobo Tracking - ĐHBK Hà Nội");
        primaryStage.setMinWidth(480);
        primaryStage.setMinHeight(700);

        NavigationManager.setPrimaryStage(primaryStage);
        NavigationManager.navigateToHome();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
