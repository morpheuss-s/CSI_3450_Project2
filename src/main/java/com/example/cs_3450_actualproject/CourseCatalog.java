package com.example.cs_3450_actualproject;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class CourseCatalog extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(CourseCatalog.class.getResource("home_screen.fxml")); //switch fxml with actual layout
        Scene scene = new Scene(fxmlLoader.load(), 1200, 1000);
        stage.setTitle("OU Course Catalog");
        stage.setScene(scene);
        stage.show();
    }
}
