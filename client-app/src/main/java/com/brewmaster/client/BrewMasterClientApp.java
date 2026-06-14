package com.brewmaster.client;

import com.brewmaster.shared.constants.AppConstants;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public final class BrewMasterClientApp extends Application {
    private static final int LOGIN_WIDTH = 980;
    private static final int LOGIN_HEIGHT = 640;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(BrewMasterClientApp.class.getResource("/fxml/login.fxml"));
        Scene scene = new Scene(loader.load(), LOGIN_WIDTH, LOGIN_HEIGHT);
        scene.getStylesheets().add(BrewMasterClientApp.class.getResource("/css/app.css").toExternalForm());

        stage.setTitle(AppConstants.APPLICATION_NAME + " - Đăng nhập POS");
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
