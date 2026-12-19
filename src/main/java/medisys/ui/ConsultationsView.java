package medisys.ui;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import medisys.model.Appointment;
import medisys.model.Medicine;
import medisys.model.Patient;
import medisys.model.Prescription;
import medisys.model.enums.AppointmentStatus;
import medisys.model.enums.Role;
import medisys.model.user.User;
import medisys.service.HospitalFacade;

public class ConsultationsView extends VBox {

    public ConsultationsView(HospitalFacade facade) {
        super(14);

        User current = facade.getCurrentUser();
        ComboBox<Appointment> cbActiveAppt = new ComboBox<>();
        cbActiveAppt.setPromptText("Select IN_PROGRESS Appointment");
        cbActiveAppt.setPrefWidth(360);
        cbActiveAppt.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Appointment a) {
                if (a == null) return "";
                Patient p = facade.findPatientById(a.getPatientId());
                String pName = (p != null) ? p.getName() : a.getPatientId();
                return a.getId() + " — " + pName + " (" + a.getStatus() + ")";
            }

            @Override
            public Appointment fromString(String s) {
                return null;
            }
        });

        TableView<Appointment> historyTable = new TableView<>();
        VBox.setVgrow(historyTable, Priority.ALWAYS);

        TableColumn<Appointment, String> hId = new TableColumn<>("Appt ID");
        hId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));

        TableColumn<Appointment, String> hPat = new TableColumn<>("Patient");
        hPat.setCellValueFactory(d -> {
            Patient p = facade.findPatientById(d.getValue().getPatientId());
            return new SimpleStringProperty(p != null ? p.getName() : d.getValue().getPatientId());
        });
        hPat.setPrefWidth(150);

        TableColumn<Appointment, String> hDate = new TableColumn<>("Date");
        hDate.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDate())));

        TableColumn<Appointment, String> hVitals = new TableColumn<>("Vitals");
        hVitals.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getVitals()));
        hVitals.setPrefWidth(150);

        TableColumn<Appointment, String> hDiag = new TableColumn<>("Diagnosis");
        hDiag.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDiagnosis()));
        hDiag.setPrefWidth(180);

        TableColumn<Appointment, String> hNotes = new TableColumn<>("Medical Notes");
        hNotes.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicalNotes()));
        hNotes.setPrefWidth(240);

        historyTable.getColumns().addAll(hId, hPat, hDate, hVitals, hDiag, hNotes);

        Runnable reloadLists = () -> {
            List<Appointment> source = (current.getRole() == Role.DOCTOR)
                ? facade.getAppointmentsByDoctor(current.getId())
                : facade.getAllAppointments();

            List<Appointment> inProgress = new ArrayList<>();
            List<Appointment> completed = new ArrayList<>();
            for (Appointment a : source) {
                if (a.getStatus() == AppointmentStatus.IN_PROGRESS) {
                    inProgress.add(a);
                } else if (a.getStatus() == AppointmentStatus.COMPLETED) {
                    completed.add(a);
                }
            }
            cbActiveAppt.setItems(FXCollections.observableArrayList(inProgress));
            if (!inProgress.isEmpty()) {
                cbActiveAppt.setValue(inProgress.get(0));
            }
            historyTable.setItems(FXCollections.observableArrayList(completed));
        };
        reloadLists.run();

        // Clinical Notes Form
        VBox consultCard = UiComponents.card();
        TextField txtVitals = UiComponents.input("Vitals (e.g. BP 120/80, HR 74, Temp 37.0C)");
        TextField txtDiagnosis = UiComponents.input("Primary Diagnosis");
        TextArea txtNotes = new TextArea();
        txtNotes.setPromptText("Clinical findings & follow-up instructions...");
        txtNotes.setPrefRowCount(3);

        // Prescription Builder inside Consultation
        ComboBox<Medicine> cbMedicine = new ComboBox<>(FXCollections.observableArrayList(facade.getAllMedicines()));
        cbMedicine.setPromptText("Select Medicine");
        cbMedicine.setPrefWidth(200);

        TextField txtQty = UiComponents.input("Qty");
        txtQty.setPrefWidth(70);

        TextField txtDosage = UiComponents.input("Dosage (e.g. 1 tab every 12h for 5 days)");
        txtDosage.setPrefWidth(260);

        Button btnAddRx = UiComponents.secondaryButton("+ Issue Prescription");
        btnAddRx.setOnAction(e -> {
            Appointment appt = cbActiveAppt.getValue();
            Medicine med = cbMedicine.getValue();
            if (appt == null || med == null) {
                UiComponents.showError("Selection Missing", "Select an IN_PROGRESS appointment and a medicine.");
                return;
            }
            try {
                int qty = Integer.parseInt(txtQty.getText().trim());
                String rxId = facade.generateId("RX", facade.getAllPrescriptions());
                Prescription rx = new Prescription(
                    rxId,
                    appt.getId(),
                    appt.getPatientId(),
                    appt.getDoctorId(),
                    med.getId(),
                    qty,
                    txtDosage.getText(),
                    false
                );
                facade.addPrescription(rx);
                UiComponents.showInfo("Prescription Sent",
                    "Issued " + rxId + " (" + med.getName() + " x" + qty + ") to Pharmacy queue.");
                txtQty.clear();
                txtDosage.clear();
            } catch (NumberFormatException ex) {
                UiComponents.showError("Invalid Quantity", "Enter a positive whole number for quantity.");
            } catch (RuntimeException ex) {
                UiComponents.showError("Prescription Error", ex.getMessage());
            }
        });

        Button btnComplete = UiComponents.primaryButton("Complete Consultation");
        btnComplete.setOnAction(e -> {
            Appointment appt = cbActiveAppt.getValue();
            if (appt == null) {
                UiComponents.showError("No Active Session",
                    "No IN_PROGRESS appointment selected. Call a waiting patient from Appointments & Queue first.");
                return;
            }
            if (txtDiagnosis.getText().isBlank()) {
                UiComponents.showError("Diagnosis Required", "Enter a diagnosis before completing the consultation.");
                return;
            }
            try {
                facade.completeConsultation(
                    appt.getId(),
                    txtVitals.getText(),
                    txtDiagnosis.getText(),
                    txtNotes.getText()
                );
                txtVitals.clear();
                txtDiagnosis.clear();
                txtNotes.clear();
                reloadLists.run();
                UiComponents.showInfo("Consultation Saved", "Appointment " + appt.getId() + " marked COMPLETED.");
            } catch (RuntimeException ex) {
                UiComponents.showError("Completion Error", ex.getMessage());
            }
        });

        consultCard.getChildren().addAll(
            UiComponents.sectionTitle("Active Clinical Consultation"),
            new HBox(10, new Label("Active Session:"), cbActiveAppt),
            new HBox(10, txtVitals, txtDiagnosis),
            txtNotes,
            new HBox(8, cbMedicine, txtQty, txtDosage, btnAddRx, btnComplete)
        );

        getChildren().addAll(
            UiComponents.pageTitle("Clinical Consultations & Medical Records"),
            consultCard,
            UiComponents.sectionTitle("Completed Consultation History"),
            historyTable
        );
    }
}
