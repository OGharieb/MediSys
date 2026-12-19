package medisys.ui;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import medisys.factory.UserFactory;
import medisys.factory.UserRequest;
import medisys.model.enums.Department;
import medisys.model.enums.Role;
import medisys.model.user.Doctor;
import medisys.model.user.User;
import medisys.service.HospitalFacade;

public class StaffAdminView extends VBox {

    public StaffAdminView(HospitalFacade facade) {
        super(14);

        TableView<User> table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<User, String> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));

        TableColumn<User, String> cName = new TableColumn<>("Full Name");
        cName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        cName.setPrefWidth(170);

        TableColumn<User, String> cRole = new TableColumn<>("Role");
        cRole.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getRole())));
        cRole.setPrefWidth(115);

        TableColumn<User, String> cUser = new TableColumn<>("Username");
        cUser.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        cUser.setPrefWidth(110);

        TableColumn<User, String> cPhone = new TableColumn<>("Phone");
        cPhone.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPhone()));
        cPhone.setPrefWidth(120);

        TableColumn<User, String> cDetails = new TableColumn<>("Doctor Details / Status");
        cDetails.setCellValueFactory(d -> {
            if (d.getValue().getRole() == Role.DOCTOR) {
                Doctor doc = (Doctor) d.getValue();
                return new SimpleStringProperty(
                    doc.getDepartment() + " | " + doc.getSpecialty()
                    + " | " + doc.getWorkingHours()
                    + " | EGP " + doc.getConsultationFee()
                    + " | " + (doc.isActive() ? "ACTIVE" : "INACTIVE")
                );
            }
            return new SimpleStringProperty("Active Staff");
        });
        cDetails.setPrefWidth(380);

        table.getColumns().addAll(cId, cName, cRole, cUser, cPhone, cDetails);

        Runnable refresh = () -> {
            table.setItems(FXCollections.observableArrayList(facade.getAllUsers()));
            table.refresh();
        };
        refresh.run();

        VBox formCard = UiComponents.card();
        ComboBox<Role> cbRole = new ComboBox<>(FXCollections.observableArrayList(Role.values()));
        cbRole.setValue(Role.DOCTOR);

        TextField txtName = UiComponents.input("Full Name");
        TextField txtPhone = UiComponents.input("Phone");
        TextField txtUsername = UiComponents.input("Username");
        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Password");
        txtPassword.setStyle("-fx-padding: 7 10; -fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-radius: 6;");

        // Doctor-only inputs
        TextField txtSpec = UiComponents.input("Specialty");
        ComboBox<Department> cbDept = new ComboBox<>(FXCollections.observableArrayList(Department.values()));
        cbDept.setValue(Department.CARDIOLOGY);
        TextField txtStart = UiComponents.input("Start (09:00)");
        txtStart.setText("09:00");
        txtStart.setPrefWidth(85);
        TextField txtEnd = UiComponents.input("End (17:00)");
        txtEnd.setText("17:00");
        txtEnd.setPrefWidth(85);
        TextField txtFee = UiComponents.input("Fee EGP");
        txtFee.setText("400");
        txtFee.setPrefWidth(85);

        HBox doctorFieldsRow = new HBox(8, txtSpec, cbDept, txtStart, txtEnd, txtFee);
        cbRole.valueProperty().addListener((obs, oldR, newR) -> {
            boolean docSelected = (newR == Role.DOCTOR);
            doctorFieldsRow.setVisible(docSelected);
            doctorFieldsRow.setManaged(docSelected);
        });

        Button btnCreate = UiComponents.primaryButton("+ Create Staff Account");
        btnCreate.setOnAction(e -> {
            try {
                Role r = cbRole.getValue();
                String prefix = (r == Role.DOCTOR) ? "D" : "U";
                String id = facade.generateId(prefix, facade.getAllUsers());

                UserRequest req = new UserRequest(
                    r, id, txtName.getText(), txtPhone.getText(), txtUsername.getText(), txtPassword.getText()
                );

                if (r == Role.DOCTOR) {
                    req.withSpecialty(txtSpec.getText())
                       .withDepartment(cbDept.getValue())
                       .withWorkingHours(
                           LocalTime.parse(txtStart.getText().trim()),
                           LocalTime.parse(txtEnd.getText().trim())
                       )
                       .withConsultationFee(Double.parseDouble(txtFee.getText().trim()));
                }

                User created = UserFactory.createUser(req);
                facade.saveUser(created);
                txtName.clear();
                txtPhone.clear();
                txtUsername.clear();
                txtPassword.clear();
                txtSpec.clear();
                refresh.run();
            } catch (DateTimeParseException ex) {
                UiComponents.showError("Invalid Hours", "Use HH:mm format for working hours (e.g. 09:00 and 17:00).");
            } catch (NumberFormatException ex) {
                UiComponents.showError("Invalid Fee", "Enter a numeric consultation fee.");
            } catch (RuntimeException ex) {
                UiComponents.showError("Creation Error", ex.getMessage());
            }
        });

        Button btnToggleDoctor = UiComponents.secondaryButton("Toggle Selected Doctor Active/Inactive");
        btnToggleDoctor.setOnAction(e -> {
            User sel = table.getSelectionModel().getSelectedItem();
            if (sel == null || sel.getRole() != Role.DOCTOR) {
                UiComponents.showError("Select a Doctor", "Select a DOCTOR row in the table to toggle active status.");
                return;
            }
            Doctor doc = (Doctor) sel;
            doc.setActive(!doc.isActive());
            facade.saveUser(doc);
            refresh.run();
        });

        formCard.getChildren().addAll(
            UiComponents.sectionTitle("Add Staff / Doctor (UserFactory + Builder)"),
            new HBox(8, cbRole, txtName, txtPhone, txtUsername, txtPassword, btnCreate),
            doctorFieldsRow
        );

        getChildren().addAll(
            UiComponents.pageTitle("Staff Administration & Doctor Schedules"),
            formCard,
            new HBox(10, btnToggleDoctor),
            table
        );
    }
}
