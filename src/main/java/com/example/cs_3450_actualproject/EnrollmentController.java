package com.example.cs_3450_actualproject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EnrollmentController {

    @FXML
    private ComboBox<Student> studentCombo;

    @FXML
    private TableView<StudentEnrollmentView> enrolledTable;

    @FXML
    private TableColumn<StudentEnrollmentView, String> colEnrolledNumber;

    @FXML
    private TableColumn<StudentEnrollmentView, String> colEnrolledName;

    @FXML
    private TableColumn<StudentEnrollmentView, String> colEnrolledType;

    @FXML
    private TableColumn<StudentEnrollmentView, Integer> colEnrolledCredits;

    @FXML
    private TableView<CourseSectionView> availableTable;

    @FXML
    private TableColumn<CourseSectionView, String> colAvailNumber;

    @FXML
    private TableColumn<CourseSectionView, String> colAvailName;

    @FXML
    private TableColumn<CourseSectionView, String> colAvailType;

    @FXML
    private TableColumn<CourseSectionView, Integer> colAvailCredits;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        // set up column mappings
        colEnrolledNumber.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCourseNumber()));
        colEnrolledName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCourseName()));
        colEnrolledType.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTypeName()));
        colEnrolledCredits.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getCredits()).asObject());

        colAvailNumber.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCourseNumber()));
        colAvailName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCourseName()));
        colAvailType.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTypeName()));
        colAvailCredits.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getCredits()).asObject());

        loadStudents();

        studentCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                refreshForSelectedStudent();
            } else {
                enrolledTable.setItems(FXCollections.observableArrayList());
                availableTable.setItems(FXCollections.observableArrayList());
            }
        });
    }

    @FXML
    private void onRefreshStudentList() {
        loadStudents();
    }

    @FXML
    private void onEnrollInCourse() {
        Student student = studentCombo.getValue();
        CourseSectionView sec = availableTable.getSelectionModel().getSelectedItem();

        if (student == null) {
            setStatus("Select a student first.");
            return;
        }
        if (sec == null) {
            setStatus("Select a course to enroll in.");
            return;
        }

        String sql = "INSERT INTO Enrollment (StudentID, SectionID, Grade) VALUES (?, ?, NULL)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, student.getStudentId());
            stmt.setInt(2, sec.getSectionId());
            stmt.executeUpdate();

            setStatus("Enrolled " + student.getFirstName() + " in " + sec.getCourseNumber() + ".");
            refreshForSelectedStudent();

        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error enrolling: " + e.getMessage());
        }
    }

    @FXML
    private void onDropEnrollment() {
        Student student = studentCombo.getValue();
        StudentEnrollmentView enr = enrolledTable.getSelectionModel().getSelectedItem();

        if (student == null) {
            setStatus("Select a student first.");
            return;
        }
        if (enr == null) {
            setStatus("Select an enrollment to drop.");
            return;
        }

        String sql = "DELETE FROM Enrollment WHERE EnrollmentID = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, enr.getEnrollmentId());
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                setStatus("Dropped " + enr.getCourseNumber() + " for " + student.getFirstName() + ".");
                refreshForSelectedStudent();
            } else {
                setStatus("Enrollment not found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error dropping enrollment: " + e.getMessage());
        }
    }

    // ---------- helper methods ----------

    private void loadStudents() {
        ObservableList<Student> students = FXCollections.observableArrayList();

        String sql = "SELECT s.StudentID, s.FirstName, s.LastName, COALESCE(m.MajorName, 'Undeclared') AS MajorName " +
                "FROM Student s " +
                "LEFT JOIN Major m ON s.MajorID = m.MajorID " +
                "ORDER BY s.StudentID";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Student s = new Student(
                        rs.getInt("StudentID"),
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getString("MajorName")
                );
                students.add(s);
            }

            studentCombo.setItems(students);

            if (!students.isEmpty()) {
                // select first student by default if none selected
                if (studentCombo.getValue() == null) {
                    studentCombo.getSelectionModel().selectFirst();
                } else {
                    refreshForSelectedStudent();
                }
            } else {
                enrolledTable.setItems(FXCollections.observableArrayList());
                availableTable.setItems(FXCollections.observableArrayList());
            }

            setStatus("Loaded " + students.size() + " student(s).");

        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error loading students: " + e.getMessage());
        }
    }

    private void refreshForSelectedStudent() {
        Student student = studentCombo.getValue();
        if (student == null) {
            return;
        }
        loadEnrollments(student.getStudentId());
        loadAvailableSections(student.getStudentId());
    }

    private void loadEnrollments(int studentId) {
        ObservableList<StudentEnrollmentView> list = FXCollections.observableArrayList();

        String sql =
                "SELECT e.EnrollmentID, s.SectionID, c.CourseID, c.CourseNumber, c.CourseName, ct.TypeName, c.Credits " +
                        "FROM Enrollment e " +
                        "JOIN Section s ON e.SectionID = s.SectionID " +
                        "JOIN Course c ON s.CourseID = c.CourseID " +
                        "JOIN CourseType ct ON c.CourseTypeID = ct.CourseTypeID " +
                        "WHERE e.StudentID = ? " +
                        "ORDER BY c.CourseNumber";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    StudentEnrollmentView ev = new StudentEnrollmentView(
                            rs.getInt("EnrollmentID"),
                            rs.getInt("SectionID"),
                            rs.getInt("CourseID"),
                            rs.getString("CourseNumber"),
                            rs.getString("CourseName"),
                            rs.getString("TypeName"),
                            rs.getInt("Credits")
                    );
                    list.add(ev);
                }
            }

            enrolledTable.setItems(list);

        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error loading enrollments: " + e.getMessage());
        }
    }

    private void loadAvailableSections(int studentId) {
        ObservableList<CourseSectionView> list = FXCollections.observableArrayList();

        String sql =
                "SELECT s.SectionID, c.CourseID, c.CourseNumber, c.CourseName, ct.TypeName, c.Credits " +
                        "FROM Section s " +
                        "JOIN Course c ON s.CourseID = c.CourseID " +
                        "JOIN CourseType ct ON c.CourseTypeID = ct.CourseTypeID " +
                        "WHERE s.SectionID NOT IN ( " +
                        "   SELECT SectionID FROM Enrollment WHERE StudentID = ? " +
                        ") " +
                        "ORDER BY c.CourseNumber";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CourseSectionView sv = new CourseSectionView(
                            rs.getInt("SectionID"),
                            rs.getInt("CourseID"),
                            rs.getString("CourseNumber"),
                            rs.getString("CourseName"),
                            rs.getString("TypeName"),
                            rs.getInt("Credits")
                    );
                    list.add(sv);
                }
            }

            availableTable.setItems(list);

        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error loading available courses: " + e.getMessage());
        }
    }

    private void setStatus(String msg) {
        if (statusLabel != null) {
            statusLabel.setText(msg);
        }
    }
}
