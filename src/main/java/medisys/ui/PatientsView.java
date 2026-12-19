package medisys.ui;

import java.time.LocalDate;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import medisys.model.Patient;
import medisys.model.enums.Role;
import medisys.service.HospitalFacade;

public class PatientsView extends VBox {

    public PatientsView(HospitalFacade facade) {
        super(14);

        TableView<Patient> table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Patient, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));

        TableColumn<Patient, String> colName = new TableColumn<>("Full Name");
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colName.setPrefWidth(170);

        TableColumn<Patient, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        colPhone.setPrefWidth(120);

        TableColumn<Patient, String> colDob = new TableColumn<>("Birth Date");
        colDob.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDateOfBirth())));

        TableColumn<Patient, String> colAddr = new TableColumn<>("Address");
        colAddr.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAddress()));
        colAddr.setPrefWidth(180);

        TableColumn<Patient, String> colEmerg = new TableColumn<>("Emergency Contact");
        colEmerg.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmergencyContact()));
        colEmerg.setPrefWidth(140);

        table.getColumns().addAll(colId, colName, colPhone, colDob, colAddr, colEmerg);
        table.setItems(FXCollections.observableArrayList(facade.getAllPatients()));

        // Search Bar
        TextField txtSearch = UiComponents.input("Search by ID, Name, or Phone...");
        txtSearch.setPrefWidth(280);
        txtSearch.textProperty().addListener((obs, oldV, newV) ->
            table.setItems(FXCollections.observableArrayList(facade.searchPatients(newV)))
        );

        // Register / Update Form (Hidden for Read-Only Doctors if needed, enabled for Reception/Admin)
        VBox formCard = UiComponents.card();
        TextField txtName = UiComponents.input("Full Name");
        TextField txtPhone = UiComponents.input("Phone");
        DatePicker dpDob = new DatePicker(LocalDate.of(1995, 1, 1));
        TextField txtAddress = UiComponents.input("Address");
        TextField txtEmergency = UiComponents.input("Emergency Phone");

        Button btnSave = UiComponents.primaryButton("+ Register Patient");
        btnSave.setOnAction(e -> {
            if (txtName.getText().isBlank() || txtPhone.getText().isBlank() || dpDob.getValue() == null) {
                UiComponents.showError("Validation Error", "Name, Phone, and Birth Date are required.");
                return;
            }
            String newId = facade.generateId("P", facade.getAllPatients());
            Patient p = new Patient(
                newId,
                txtName.getText(),
                txtPhone.getText(),
                dpDob.getValue(),
                txtAddress.getText(),
                txtEmergency.getText()
            );
            facade.savePatient(p);
            table.setItems(FXCollections.observableArrayList(facade.getAllPatients()));
            txtName.clear();
            txtPhone.clear();
            txtAddress.clear();
            txtEmergency.clear();
        });

        HBox formRow = new HBox(10, txtName, txtPhone, dpDob, txtAddress, txtEmergency, btnSave);
        formCard.getChildren().addAll(UiComponents.sectionTitle("Register New Patient"), formRow);

        getChildren().add(UiComponents.pageTitle("Patient Records & Directory"));
        if (facade.getCurrentUser().getRole() != Role.DOCTOR) {
            getChildren().add(formCard);
        }
        getChildren().addAll(new HBox(10, txtSearch), table);
    }
}
