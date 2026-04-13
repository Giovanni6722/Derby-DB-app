package org.example.javafxdb_sql_shellcode;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import org.example.javafxdb_sql_shellcode.db.ConnDbOps;

import java.io.File;
import java.util.List;
import java.util.Optional;

public class MainController {

    //table
    @FXML private TableView<Person> personTable;
    @FXML private TableColumn<Person, Integer> colId;
    @FXML private TableColumn<Person, String>  colFirstName;
    @FXML private TableColumn<Person, String>  colLastName;
    @FXML private TableColumn<Person, String>  colEmail;
    @FXML private TableColumn<Person, String>  colPhone;
    @FXML private TableColumn<Person, String>  colAddress;

    //form fields
    @FXML private TextField     fieldFirstName;
    @FXML private TextField     fieldLastName;
    @FXML private TextField     fieldEmail;
    @FXML private TextField     fieldPhone;
    @FXML private TextField     fieldAddress;
    @FXML private PasswordField fieldPassword;
    @FXML private TextField     searchField;

    //photo
    @FXML private ImageView profilePhoto;
    @FXML private Label     photoLabel;

    //menu
    @FXML private MenuBar menuBar;

    //state
    private final ConnDbOps db = new ConnDbOps();
    private final ObservableList<Person> personList = FXCollections.observableArrayList();
    private boolean darkMode = false;
    private String currentPhotoPath = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));

        personTable.setItems(personList);

        personTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> { if (newVal != null) populateForm(newVal); }
        );

        db.connectToDatabase();
        refreshTable();
    }

    @FXML
    private void handleAdd() {
        if (!validateFields()) return;

        Person p = new Person(
                fieldFirstName.getText().trim(),
                fieldLastName.getText().trim(),
                fieldEmail.getText().trim(),
                fieldPhone.getText().trim(),
                fieldAddress.getText().trim(),
                fieldPassword.getText().trim()
        );
        p.setPhotoPath(currentPhotoPath);

        if (db.insertPerson(p)) {
            refreshTable();
            handleClear();
            showInfo("Success", "Person added successfully!");
        } else {
            showError("Insert Failed", "Could not add person. Email may already exist.");
        }
    }

    @FXML
    private void handleEdit() {
        Person selected = personTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("No Selection", "Please select a person to edit."); return; }
        if (!validateFields()) return;

        selected.setFirstName(fieldFirstName.getText().trim());
        selected.setLastName (fieldLastName.getText().trim());
        selected.setEmail    (fieldEmail.getText().trim());
        selected.setPhone    (fieldPhone.getText().trim());
        selected.setAddress  (fieldAddress.getText().trim());
        selected.setPassword (fieldPassword.getText().trim());
        if (currentPhotoPath != null) selected.setPhotoPath(currentPhotoPath);

        if (db.updatePerson(selected)) {
            refreshTable();
            handleClear();
            showInfo("Success", "Person updated successfully!");
        } else {
            showError("Update Failed", "Could not update person.");
        }
    }

    @FXML
    private void handleDelete() {
        Person selected = personTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("No Selection", "Please select a person to delete."); return; }

        // Ask user to confirm before deleting
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Delete " + selected.getFirstName() + " " + selected.getLastName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (db.deletePerson(selected.getId())) {
                refreshTable();
                handleClear();
                showInfo("Deleted", "Person removed successfully.");
            } else {
                showError("Delete Failed", "Could not delete person.");
            }
        }
    }

    @FXML
    public void handleClear() {
        fieldFirstName.clear();
        fieldLastName.clear();
        fieldEmail.clear();
        fieldPhone.clear();
        fieldAddress.clear();
        fieldPassword.clear();
        searchField.clear();
        currentPhotoPath = null;
        photoLabel.setText("No photo selected");
        profilePhoto.setImage(null);
        personTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) { refreshTable(); return; }
        List<Person> results = db.queryByName(query);
        personList.setAll(results);
    }

    @FXML
    public void handleRefresh() {
        refreshTable();
    }

    private void refreshTable() {
        personList.setAll(db.getAllPersons());
    }

    @FXML
    public void handleThemeToggle() {
        darkMode = !darkMode;
        var root = personTable.getScene().getRoot();
        if (darkMode) root.getStyleClass().add("dark");
        else          root.getStyleClass().remove("dark");
        personTable.refresh(); // force table to redraw after theme change
    }

    @FXML
    private void handlePhotoUpload() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Profile Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File file = chooser.showOpenDialog(profilePhoto.getScene().getWindow());
        if (file != null) {
            currentPhotoPath = file.getAbsolutePath();
            profilePhoto.setImage(new Image(file.toURI().toString()));
            photoLabel.setText(file.getName());
        }
    }

    @FXML private void handleConnect() {
        db.connectToDatabase();
        refreshTable();
        showInfo("Connected", "Database connected successfully.");
    }

    @FXML private void handleExit() {
        db.closeConnection();
        System.exit(0);
    }

    @FXML private void handleHelp() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Help — Challenges & Solutions");
        alert.setHeaderText("Development Challenges");
        alert.setContentText(
                "1. Derby DB embedded setup — solved by using 'create=true' in the URL.\n\n" +
                        "2. Table already exists error — handled by catching SQLState X0Y32.\n\n" +
                        "3. Theme toggling without restart — solved using CSS class on root node.\n\n" +
                        "4. Photo persistence — stored file path in DB, loaded on demand.\n\n" +
                        "5. Splitting 'name' column into first/last — handled in mapRow()."
        );
        alert.showAndWait();
    }

    private void populateForm(Person p) {
        fieldFirstName.setText(p.getFirstName());
        fieldLastName.setText (p.getLastName());
        fieldEmail.setText    (p.getEmail());
        fieldPhone.setText    (p.getPhone());
        fieldAddress.setText  (p.getAddress());
        fieldPassword.setText (p.getPassword());
        currentPhotoPath = p.getPhotoPath();

        if (p.getPhotoPath() != null && !p.getPhotoPath().isEmpty()) {
            File f = new File(p.getPhotoPath());
            if (f.exists()) {
                profilePhoto.setImage(new Image(f.toURI().toString()));
                photoLabel.setText(f.getName());
            }
        }
    }

    private boolean validateFields() {
        if (fieldFirstName.getText().trim().isEmpty() ||
                fieldEmail.getText().trim().isEmpty() ||
                fieldPassword.getText().trim().isEmpty()) {
            showError("Validation Error", "First Name, Email, and Password are required.");
            return false;
        }
        return true;
    }

    private void showError(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title); a.setContentText(msg); a.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setContentText(msg); a.showAndWait();
    }
}
