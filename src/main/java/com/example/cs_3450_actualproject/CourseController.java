package com.example.cs_3450_actualproject;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class CourseController {
        @FXML
        private Label welcomeText;

        @FXML
        protected void OnSearchButtonClick() {
            welcomeText.setText("itWorks!");
        }
        @FXML
        protected void OnMyCoursesClick() {
            welcomeText.setText("itWorks!");
        }
}
