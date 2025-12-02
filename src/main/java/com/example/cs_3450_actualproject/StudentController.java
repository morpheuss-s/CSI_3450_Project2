package com.example.cs_3450_actualproject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class StudentController {

    @FXML
    private TextField idField;

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private ComboBox<String> majorCombo;

    @FXML
    private TableView<Student> studentTable;

    @FXML
    private TableColumn<Student, Integer> colId;

    @FXML
    private TableColumn<Student, String> colFirstName;

    @FXML
    private TableColumn<Student, String> colLastName;

    @FXML
    private TableColumn<Student, String> colMajor;

    @FXML
    private Label statusLabel;

    private final Map<String, Integer> majorNameToId = new HashMap<>();

    @FXML
    public void initialize() {
        // table columns
        colId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colMajor.setCellValueFactory(new PropertyValueFactory<>("majorName"));

        loadMajors();
        loadStudents();

        // when the user clicks a row, populate the fields
        studentTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) {
                        idField.setText(Integer.toString(newSel.getStudentId()));
                        firstNameField.setText(newSel.getFirstName());
                        lastNameField.setText(newSel.getLastName());
                        majorCombo.setValue(newSel.getMajorName());
                    }
                }
        );
    }

    // -------- BUTTON HANDLERS --------

    @FXML
    private void onAddStudent() {
        String idText = idField.getText().trim();
        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();
        String majorName = majorCombo.getValue();

        if (idText.isEmpty() || first.isEmpty() || last.isEmpty() || majorName == null) {
            setStatus("Please fill in ID, first name, last name, and major.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            setStatus("Student ID must be a number.");
            return;
        }

        Integer majorId = majorNameToId.get(majorName);
        if (majorId == null) {
            setStatus("Please select a valid major.");
            return;
        }

        String sql = "INSERT INTO Student (StudentID, FirstName, LastName, MajorID) VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setString(2, first);
            stmt.setString(3, last);
            stmt.setInt(4, majorId);

            stmt.executeUpdate();
            setStatus("Student added.");
            clearFields();
            loadStudents();
        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error adding student: " + e.getMessage());
        }
    }

    @FXML
    private void onUpdateStudent() {
        String idText = idField.getText().trim();
        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();
        String majorName = majorCombo.getValue();

        if (idText.isEmpty()) {
            setStatus("Select a student to update.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            setStatus("Student ID must be a number.");
            return;
        }

        Integer majorId = majorNameToId.get(majorName);
        if (majorId == null) {
            setStatus("Please select a valid major.");
            return;
        }

        String sql = "UPDATE Student SET FirstName = ?, LastName = ?, MajorID = ? WHERE StudentID = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, first);
            stmt.setString(2, last);
            stmt.setInt(3, majorId);
            stmt.setInt(4, id);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                setStatus("Student updated.");
                clearFields();
                loadStudents();
            } else {
                setStatus("No student found with that ID.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error updating student: " + e.getMessage());
        }
    }

    @FXML
    private void onDeleteStudent() {
        String idText = idField.getText().trim();
        if (idText.isEmpty()) {
            setStatus("Select a student to delete.");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            setStatus("Student ID must be a number.");
            return;
        }

        String sql = "DELETE FROM Student WHERE StudentID = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                setStatus("Student deleted.");
                clearFields();
                loadStudents();
            } else {
                setStatus("No student found with that ID.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error deleting student: " + e.getMessage());
        }
    }

    @FXML
    private void onClearFields() {
        clearFields();
        studentTable.getSelectionModel().clearSelection();
        setStatus("");
    }

    // -------- HELPER METHODS --------

    private void clearFields() {
        idField.clear();
        firstNameField.clear();
        lastNameField.clear();
        majorCombo.getSelectionModel().clearSelection();
    }

    private void loadMajors() {
        majorNameToId.clear();
        majorCombo.getItems().clear();

        String sql = "SELECT MajorID, MajorName FROM Major ORDER BY MajorName";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("MajorID");
                String name = rs.getString("MajorName");
                majorNameToId.put(name, id);
                majorCombo.getItems().add(name);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error loading majors: " + e.getMessage());
        }
    }

    private void loadStudents() {
        ObservableList<Student> students = FXCollections.observableArrayList();

        String sql =
                "SELECT s.StudentID, s.FirstName, s.LastName, m.MajorName " +
                        "FROM Student s " +
                        "LEFT JOIN Major m ON s.MajorID = m.MajorID " +
                        "ORDER BY s.StudentID";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Student st = new Student(
                        rs.getInt("StudentID"),
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getString("MajorName")
                );
                students.add(st);
            }

            studentTable.setItems(students);
            setStatus("Loaded " + students.size() + " student(s).");
        } catch (SQLException e) {
            e.printStackTrace();
            setStatus("Error loading students: " + e.getMessage());
        }
    }

    private void setStatus(String msg) {
        if (statusLabel != null) {
            statusLabel.setText(msg);
        }
    }
}
