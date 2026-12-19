package medisys.ui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import medisys.model.Appointment;
import medisys.model.Patient;
import medisys.model.enums.Role;
import medisys.model.user.Doctor;
import medisys.model.user.User;
import medisys.service.HospitalFacade;

public class AppointmentsQueueView extends VBox {

    public AppointmentsQueueView(HospitalFacade facade) {
        super(14);

        TableView<Appointment> apptTable = new TableView<>();
        VBox.setVgrow(apptTable, Priority.ALWAYS);

        TableColumn<Appointment, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));
        colId.setPrefWidth(75);

        TableColumn<Appointment, String> colToken = new TableColumn<>("Token");
        colToken.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getQueueToken()));
        colToken.setPrefWidth(70);

        TableColumn<Appointment, String> colPat = new TableColumn<>("Patient");
        colPat.setCellValueFactory(d -> {
            Patient p = facade.findPatientById(d.getValue().getPatientId());
            return new SimpleStringProperty(p != null ? p.getName() + " (" + p.getId() + ")" : d.getValue().getPatientId());
        });
        colPat.setPrefWidth(160);

        TableColumn<Appointment, String> colDoc = new TableColumn<>("Doctor");
        colDoc.setCellValueFactory(d -> {
            User u = facade.findUserById(d.getValue().getDoctorId());
            return new SimpleStringProperty(u != null ? u.getName() : d.getValue().getDoctorId());
        });
        colDoc.setPrefWidth(150);

        TableColumn<Appointment, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDate())));
        colDate.setPrefWidth(95);

        TableColumn<Appointment, String> colTime = new TableColumn<>("Time");
        colTime.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTime())));
        colTime.setPrefWidth(75);

        TableColumn<Appointment, String> colPriority = new TableColumn<>("Priority");
        colPriority.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getPriority())));
        colPriority.setPrefWidth(85);

        TableColumn<Appointment, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStatus())));
        colStatus.setPrefWidth(110);

        apptTable.getColumns().addAll(colId, colToken, colPat, colDoc, colDate, colTime, colPriority, colStatus);

        TableView<Appointment> queueTable = new TableView<>();
        queueTable.setPrefHeight(175);

        TableColumn<Appointment, String> qToken = new TableColumn<>("Token");
        qToken.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getQueueToken()));
        qToken.setPrefWidth(75);

        TableColumn<Appointment, String> qPrio = new TableColumn<>("Priority");
        qPrio.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getPriority())));
        qPrio.setPrefWidth(90);

        TableColumn<Appointment, String> qPat = new TableColumn<>("Waiting Patient");
        qPat.setCellValueFactory(d -> {
            Patient p = facade.findPatientById(d.getValue().getPatientId());
            return new SimpleStringProperty(p != null ? p.getName() : d.getValue().getPatientId());
        });
        qPat.setPrefWidth(170);

        TableColumn<Appointment, String> qDoc = new TableColumn<>("Assigned Doctor");
        qDoc.setCellValueFactory(d -> {
            User u = facade.findUserById(d.getValue().getDoctorId());
            return new SimpleStringProperty(u != null ? u.getName() : d.getValue().getDoctorId());
        });
        qDoc.setPrefWidth(160);

        TableColumn<Appointment, String> qTime = new TableColumn<>("Slot");
        qTime.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTime())));

        queueTable.getColumns().addAll(qToken, qPrio, qPat, qDoc, qTime);

        User current = facade.getCurrentUser();
        boolean isDoc = current.getRole() == Role.DOCTOR;

        Runnable refreshTables = () -> {
            if (isDoc) {
                apptTable.setItems(FXCollections.observableArrayList(facade.getAppointmentsByDoctor(current.getId())));
                queueTable.setItems(FXCollections.observableArrayList(facade.getWaitingQueue(LocalDate.now(), current.getId())));
            } else {
                apptTable.setItems(FXCollections.observableArrayList(facade.getAllAppointments()));
                queueTable.setItems(FXCollections.observableArrayList(facade.getWaitingQueue(LocalDate.now(), null)));
            }
        };
        refreshTables.run();

        // Booking Card (Receptionist / Admin)
        VBox bookingCard = UiComponents.card();
        ComboBox<Patient> cbPatient = new ComboBox<>(FXCollections.observableArrayList(facade.getAllPatients()));
        cbPatient.setPromptText("Select Patient");
        cbPatient.setPrefWidth(170);

        ComboBox<Doctor> cbDoctor = new ComboBox<>(FXCollections.observableArrayList(facade.getActiveDoctors()));
        cbDoctor.setPromptText("Select Doctor");
        cbDoctor.setPrefWidth(190);

        DatePicker dpDate = new DatePicker(LocalDate.now());
        dpDate.setPrefWidth(130);

        TextField txtTime = UiComponents.input("HH:mm (e.g. 10:30)");
        txtTime.setText("10:00");
        txtTime.setPrefWidth(120);

        TextField txtNotes = UiComponents.input("Reason / Notes");
        txtNotes.setPrefWidth(160);

        Button btnBook = UiComponents.primaryButton("+ Book");
        btnBook.setOnAction(e -> {
            Patient p = cbPatient.getValue();
            Doctor d = cbDoctor.getValue();
            if (p == null || d == null || dpDate.getValue() == null) {
                UiComponents.showError("Missing Fields", "Select a patient, active doctor, and date.");
                return;
            }
            try {
                LocalTime time = LocalTime.parse(txtTime.getText().trim());
                String err = facade.getBookingError(p.getId(), d.getId(), dpDate.getValue(), time);
                if (err != null) {
                    UiComponents.showError("Scheduling Conflict", err);
                    return;
                }
                facade.bookAppointment(p.getId(), d.getId(), dpDate.getValue(), time, txtNotes.getText());
                txtNotes.clear();
                refreshTables.run();
            } catch (DateTimeParseException ex) {
                UiComponents.showError("Invalid Time", "Enter time in 24h HH:mm format (e.g. 09:30 or 14:00).");
            } catch (RuntimeException ex) {
                UiComponents.showError("Booking Error", ex.getMessage());
            }
        });

        bookingCard.getChildren().addAll(
            UiComponents.sectionTitle("Book New Appointment"),
            new HBox(8, cbPatient, cbDoctor, dpDate, txtTime, txtNotes, btnBook)
        );

        // Action Bar for Selected Appointment
        ComboBox<medisys.model.enums.Priority> cbPriority = new ComboBox<>(
            FXCollections.observableArrayList(medisys.model.enums.Priority.values())
        );
        cbPriority.setValue(medisys.model.enums.Priority.NORMAL);

        Button btnCheckIn = UiComponents.primaryButton("Check In Selected");
        btnCheckIn.setOnAction(e -> {
            Appointment sel = apptTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                UiComponents.showError("No Selection", "Select a BOOKED appointment in the table first.");
                return;
            }
            try {
                facade.checkInPatient(sel.getId(), cbPriority.getValue());
                refreshTables.run();
            } catch (RuntimeException ex) {
                UiComponents.showError("Check-In Blocked", ex.getMessage());
            }
        });

        DatePicker dpResched = new DatePicker(LocalDate.now());
        dpResched.setPrefWidth(125);
        TextField txtReschedTime = UiComponents.input("New HH:mm");
        txtReschedTime.setPrefWidth(95);

        Button btnReschedule = UiComponents.secondaryButton("Reschedule");
        btnReschedule.setOnAction(e -> {
            Appointment sel = apptTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                UiComponents.showError("No Selection", "Select a BOOKED appointment first.");
                return;
            }
            try {
                LocalTime newTime = LocalTime.parse(txtReschedTime.getText().trim());
                facade.rescheduleAppointment(sel.getId(), dpResched.getValue(), newTime);
                refreshTables.run();
            } catch (DateTimeParseException ex) {
                UiComponents.showError("Invalid Time", "Use HH:mm format (e.g. 11:30).");
            } catch (RuntimeException ex) {
                UiComponents.showError("Reschedule Blocked", ex.getMessage());
            }
        });

        Button btnNoShow = UiComponents.secondaryButton("Mark No-Show");
        btnNoShow.setOnAction(e -> {
            Appointment sel = apptTable.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            try {
                facade.markNoShow(sel.getId());
                refreshTables.run();
            } catch (RuntimeException ex) {
                UiComponents.showError("Status Error", ex.getMessage());
            }
        });

        Button btnCancel = UiComponents.dangerButton("Cancel");
        btnCancel.setOnAction(e -> {
            Appointment sel = apptTable.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            try {
                facade.cancelAppointment(sel.getId());
                refreshTables.run();
            } catch (RuntimeException ex) {
                UiComponents.showError("Cancel Blocked", ex.getMessage());
            }
        });

        // Call Next Patient from Live Queue
        ComboBox<Doctor> cbCallDoc = new ComboBox<>(FXCollections.observableArrayList(facade.getActiveDoctors()));
        cbCallDoc.setPromptText("Doctor for Queue");
        if (isDoc) {
            cbCallDoc.setValue((Doctor) current);
            cbCallDoc.setDisable(true);
        } else if (!cbCallDoc.getItems().isEmpty()) {
            cbCallDoc.setValue(cbCallDoc.getItems().get(0));
        }

        Button btnCallNext = UiComponents.primaryButton("Call Next Waiting Patient -> IN_PROGRESS");
        btnCallNext.setOnAction(e -> {
            Doctor targetDoc = cbCallDoc.getValue();
            if (targetDoc == null) {
                UiComponents.showError("Select Doctor", "Choose which doctor is calling the next patient.");
                return;
            }
            try {
                Appointment called = facade.callNextPatient(LocalDate.now(), targetDoc.getId());
                if (called == null) {
                    UiComponents.showInfo("Queue Empty", "No CHECKED_IN patients waiting today for " + targetDoc.getName() + ".");
                } else {
                    UiComponents.showInfo("Patient Called",
                        "Now IN_PROGRESS: Token " + called.getQueueToken() + " (Appointment " + called.getId() + ")");
                }
                refreshTables.run();
            } catch (RuntimeException ex) {
                UiComponents.showError("Cannot Call Next", ex.getMessage());
            }
        });

        VBox queueCard = UiComponents.card();
        queueCard.getChildren().addAll(
            new HBox(12, UiComponents.sectionTitle("Today's Priority Waiting Queue (Sorted by Priority -> Time)"), cbCallDoc, btnCallNext),
            queueTable
        );

        HBox actionsRow = new HBox(8,
            new Label("Priority:"), cbPriority, btnCheckIn,
            dpResched, txtReschedTime, btnReschedule,
            btnNoShow, btnCancel
        );

        getChildren().add(UiComponents.pageTitle("Appointments & Live Waiting Queue"));
        if (!isDoc) {
            getChildren().add(bookingCard);
        }
        getChildren().addAll(actionsRow, apptTable, queueCard);
    }
}
