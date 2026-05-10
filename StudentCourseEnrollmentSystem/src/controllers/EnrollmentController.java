package controllers;

import dao.CourseDAO;
import dao.EnrollmentDAO;
import dao.StudentDAO;
import models.Course;
import models.Enrollment;
import models.Student;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class EnrollmentController implements Initializable {

    @FXML
    private ComboBox<Student> studentCombo;
    @FXML
    private ComboBox<Course> courseCombo;
    @FXML
    private DatePicker enrollmentDate;
    @FXML
    private TableView<Enrollment> tableView;
    @FXML
    private TableColumn<Enrollment, Integer> colEnrollmentId;
    @FXML
    private TableColumn<Enrollment, String> colStudentName;
    @FXML
    private TableColumn<Enrollment, String> colCourseName;
    @FXML
    private TableColumn<Enrollment, String> colEnrollmentDate;

    private StudentDAO studentDAO = new StudentDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colEnrollmentId.setCellValueFactory(new PropertyValueFactory<>("enrollmentId"));
        colStudentName.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        colCourseName.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        colEnrollmentDate.setCellValueFactory(new PropertyValueFactory<>("enrollmentDate"));

        studentCombo.getItems().addAll(studentDAO.getAllStudents());
        courseCombo.getItems().addAll(courseDAO.getAllCourses());

        enrollmentDate.setValue(LocalDate.now());

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                selectStudentById(newVal.getStudentId());
                selectCourseById(newVal.getCourseId());
                enrollmentDate.setValue(LocalDate.parse(newVal.getEnrollmentDate()));
            }
        });
    }

    private void selectStudentById(int id) {
        studentCombo.getItems().stream()
                .filter(s -> s.getStudentId() == id)
                .findFirst()
                .ifPresent(studentCombo.getSelectionModel()::select);
    }

    private void selectCourseById(int id) {
        courseCombo.getItems().stream()
                .filter(c -> c.getCourseId() == id)
                .findFirst()
                .ifPresent(courseCombo.getSelectionModel()::select);
    }

    @FXML
    private void viewHandle(ActionEvent event) {
        tableView.getItems().setAll(enrollmentDAO.findAll());
    }

    @FXML
    private void addHandle(ActionEvent event) {
        if (!validateInputs()) {
            showWarning("Missing Data", "Please select student, course, and enrollment date.");
            return;
        }

        Enrollment enrollment = new Enrollment(
                studentCombo.getValue().getStudentId(),
                courseCombo.getValue().getCourseId(),
                enrollmentDate.getValue().toString()
        );

        boolean success = enrollmentDAO.insertOne(enrollment);
        if (success) {
            showInfo("Success", "Enrollment added successfully!");
            clearForm();
            viewHandle(event);
        } else {
            showWarning("Duplicate Enrollment", "This student is already enrolled in this course!");
        }
    }

    @FXML
    private void updateHandle(ActionEvent event) {
        Enrollment selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "Please select an enrollment to update.");
            return;
        }

        if (!validateInputs()) {
            showWarning("Missing Data", "Please fill all fields.");
            return;
        }

        selected.setStudentId(studentCombo.getValue().getStudentId());
        selected.setCourseId(courseCombo.getValue().getCourseId());
        selected.setEnrollmentDate(enrollmentDate.getValue().toString());

        boolean success = enrollmentDAO.updateOne(selected);
        if (success) {
            showInfo("Success", "Enrollment updated successfully!");
            clearForm();
            viewHandle(event);
        } else {
            showWarning("Error", "Failed to update enrollment.");
        }
    }

    @FXML
    private void deleteHandle(ActionEvent event) {
        Enrollment selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "Please select an enrollment to delete.");
            return;
        }

        if (showConfirmation("Delete Confirmation", "Are you sure you want to delete this enrollment?")) {
            enrollmentDAO.deleteOne(selected.getEnrollmentId());
            showInfo("Success", "Enrollment deleted successfully!");
            clearForm();
            viewHandle(event);
        }
    }

    private boolean validateInputs() {
        return studentCombo.getValue() != null
                && courseCombo.getValue() != null
                && enrollmentDate.getValue() != null;
    }

    private void clearForm() {
        studentCombo.getSelectionModel().clearSelection();
        courseCombo.getSelectionModel().clearSelection();
        enrollmentDate.setValue(LocalDate.now());
        tableView.getSelectionModel().clearSelection();
    }

    private void showWarning(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private boolean showConfirmation(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
