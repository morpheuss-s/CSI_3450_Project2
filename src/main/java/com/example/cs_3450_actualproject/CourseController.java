package com.example.cs_3450_actualproject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CourseController {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Course> courseTable;

    @FXML
    private TableColumn<Course, String> colNumber;

    @FXML
    private TableColumn<Course, String> colName;

    @FXML
    private TableColumn<Course, String> colType;

    @FXML
    private TableColumn<Course, String> colTerm;

    @FXML
    private TableColumn<Course, String> colInstructor;

    @FXML
    private TableColumn<Course, Integer> colCredits;

    @FXML
    private Label welcomeText;  // used as a status label now

    @FXML
    public void initialize() {
        // map table columns to Course properties (getter names)
        colNumber.setCellValueFactory(new PropertyValueFactory<>("courseNumber"));
        colName.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeName"));
        colTerm.setCellValueFactory(new PropertyValueFactory<>("termName"));
        colInstructor.setCellValueFactory(new PropertyValueFactory<>("instructorName"));
        colCredits.setCellValueFactory(new PropertyValueFactory<>("credits"));

        // load all courses on startup
        loadCourses(null);
    }

    @FXML
    protected void OnSearchButtonClick() {
        String term = searchField.getText();
        if (term != null && term.isBlank()) {
            term = null;
        }
        loadCourses(term);
    }

    @FXML
    protected void OnMyCoursesClick() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    CourseCatalog.class.getResource("student_screen.fxml")
            );
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Student Management");
            stage.setScene(new javafx.scene.Scene(root, 800, 600));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            // if you still have welcomeText as a label, you can use it:
            // welcomeText.setText("Failed to open student screen: " + e.getMessage());
        }
    }

    @FXML
    protected void OnManageEnrollmentsClick() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    CourseCatalog.class.getResource("enrollment_screen.fxml")
            );
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Course Enrollment");
            stage.setScene(new javafx.scene.Scene(root, 1000, 700));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            if (welcomeText != null) {
                welcomeText.setText("Failed to open enrollment screen: " + e.getMessage());
            }
        }
    }

    private void loadCourses(String searchTerm) {
        ObservableList<Course> courses = FXCollections.observableArrayList();

        StringBuilder sql = new StringBuilder(
                "SELECT " +
                        "c.CourseID, " +
                        "c.CourseName, " +
                        "c.CourseNumber, " +
                        "c.Credits, " +
                        "ct.TypeName, " +
                        "COALESCE(t.TermName, 'TBA') AS TermName, " +
                        "COALESCE(i.FirstName || ' ' || i.LastName, 'TBA') AS InstructorName " +
                        "FROM Course c " +
                        "JOIN CourseType ct ON c.CourseTypeID = ct.CourseTypeID " +
                        "LEFT JOIN Section s ON c.CourseID = s.CourseID " +
                        "LEFT JOIN Instructor i ON s.InstructorID = i.InstructorID " +
                        "LEFT JOIN Term t ON s.TermID = t.TermID "
        );

        boolean hasSearch = searchTerm != null && !searchTerm.isBlank();
        if (hasSearch) {
            sql.append("WHERE c.CourseName LIKE ? OR c.CourseNumber LIKE ? ");
        }

        sql.append("ORDER BY c.CourseNumber");

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            if (hasSearch) {
                String pattern = "%" + searchTerm.trim() + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Course course = new Course(
                            rs.getInt("CourseID"),
                            rs.getString("CourseName"),
                            rs.getString("CourseNumber"),
                            rs.getInt("Credits"),
                            rs.getString("TypeName"),
                            rs.getString("TermName"),
                            rs.getString("InstructorName")
                    );
                    courses.add(course);
                }
            }

            courseTable.setItems(courses);
            welcomeText.setText("Loaded " + courses.size() + " course(s).");

        } catch (SQLException e) {
            e.printStackTrace();
            welcomeText.setText("Error loading courses: " + e.getMessage());
        }
    }
}
