package medisys.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import medisys.model.Medicine;
import medisys.model.Patient;
import medisys.model.Prescription;
import medisys.model.enums.Role;
import medisys.service.HospitalFacade;

public class PharmacyView extends VBox {

    public PharmacyView(HospitalFacade facade) {
        super(14);

        TableView<Medicine> medTable = new TableView<>();
        VBox.setVgrow(medTable, Priority.ALWAYS);

        TableColumn<Medicine, String> mId = new TableColumn<>("ID");
        mId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));

        TableColumn<Medicine, String> mName = new TableColumn<>("Medication Name");
        mName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        mName.setPrefWidth(200);

        TableColumn<Medicine, String> mStock = new TableColumn<>("In Stock");
        mStock.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStockQuantity())));

        TableColumn<Medicine, String> mPrice = new TableColumn<>("Unit Price (EGP)");
        mPrice.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getUnitPrice())));
        mPrice.setPrefWidth(120);

        TableColumn<Medicine, String> mThresh = new TableColumn<>("Low Threshold");
        mThresh.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getLowStockThreshold())));
        mThresh.setPrefWidth(110);

        TableColumn<Medicine, String> mAlert = new TableColumn<>("Stock Status");
        mAlert.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().isLowStock() ? "LOW STOCK" : "OK"
        ));
        mAlert.setPrefWidth(110);

        medTable.getColumns().addAll(mId, mName, mStock, mPrice, mThresh, mAlert);

        TableView<Prescription> rxTable = new TableView<>();
        rxTable.setPrefHeight(200);

        TableColumn<Prescription, String> rId = new TableColumn<>("Prescription ID");
        rId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));

        TableColumn<Prescription, String> rPat = new TableColumn<>("Patient");
        rPat.setCellValueFactory(d -> {
            Patient p = facade.findPatientById(d.getValue().getPatientId());
            return new SimpleStringProperty(p != null ? p.getName() : d.getValue().getPatientId());
        });
        rPat.setPrefWidth(150);

        TableColumn<Prescription, String> rMed = new TableColumn<>("Medication");
        rMed.setCellValueFactory(d -> {
            Medicine m = facade.findMedicineById(d.getValue().getMedicineId());
            return new SimpleStringProperty(m != null ? m.getName() : d.getValue().getMedicineId());
        });
        rMed.setPrefWidth(170);

        TableColumn<Prescription, String> rQty = new TableColumn<>("Qty");
        rQty.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getQuantity())));

        TableColumn<Prescription, String> rDose = new TableColumn<>("Instructions");
        rDose.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDosageInstructions()));
        rDose.setPrefWidth(210);

        TableColumn<Prescription, String> rState = new TableColumn<>("Status");
        rState.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isDispensed() ? "DISPENSED" : "PENDING"));

        rxTable.getColumns().addAll(rId, rPat, rMed, rQty, rDose, rState);

        Runnable refresh = () -> {
            medTable.setItems(FXCollections.observableArrayList(facade.getAllMedicines()));
            medTable.refresh();
            rxTable.setItems(FXCollections.observableArrayList(facade.getAllPrescriptions()));
            rxTable.refresh();
        };
        refresh.run();

        boolean readOnly = facade.getCurrentUser().getRole() == Role.DOCTOR;

        // Restock & Add Medicine Controls
        TextField txtRestockQty = UiComponents.input("Add Qty");
        txtRestockQty.setPrefWidth(90);

        Button btnRestock = UiComponents.secondaryButton("+ Add Stock to Selected");
        btnRestock.setOnAction(e -> {
            Medicine sel = medTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                UiComponents.showError("Select Medicine", "Select a medicine row in the inventory table first.");
                return;
            }
            try {
                int add = Integer.parseInt(txtRestockQty.getText().trim());
                facade.addStock(sel.getId(), add);
                txtRestockQty.clear();
                refresh.run();
            } catch (NumberFormatException ex) {
                UiComponents.showError("Invalid Number", "Enter a positive integer quantity.");
            } catch (RuntimeException ex) {
                UiComponents.showError("Restock Error", ex.getMessage());
            }
        });

        TextField txtMedName = UiComponents.input("New Medicine Name");
        TextField txtInitStock = UiComponents.input("Stock");
        txtInitStock.setPrefWidth(75);
        TextField txtPrice = UiComponents.input("Price EGP");
        txtPrice.setPrefWidth(90);
        TextField txtThresh = UiComponents.input("Threshold");
        txtThresh.setPrefWidth(85);

        Button btnNewMed = UiComponents.primaryButton("+ Add Medicine");
        btnNewMed.setOnAction(e -> {
            try {
                String id = facade.generateId("M", facade.getAllMedicines());
                Medicine m = new Medicine(
                    id,
                    txtMedName.getText(),
                    Integer.parseInt(txtInitStock.getText().trim()),
                    Double.parseDouble(txtPrice.getText().trim()),
                    Integer.parseInt(txtThresh.getText().trim())
                );
                facade.saveMedicine(m);
                txtMedName.clear();
                txtInitStock.clear();
                txtPrice.clear();
                txtThresh.clear();
                refresh.run();
            } catch (NumberFormatException ex) {
                UiComponents.showError("Invalid Numbers", "Check stock, price, and threshold values.");
            } catch (RuntimeException ex) {
                UiComponents.showError("Validation Error", ex.getMessage());
            }
        });

        // Dispense / Reject Prescription Controls
        Button btnDispense = UiComponents.primaryButton("Dispense Selected Prescription");
        btnDispense.setOnAction(e -> {
            Prescription rx = rxTable.getSelectionModel().getSelectedItem();
            if (rx == null) {
                UiComponents.showError("Select Prescription", "Select a PENDING prescription below.");
                return;
            }
            if (!facade.canDispense(rx.getId())) {
                UiComponents.showError("Cannot Dispense",
                    "Prescription is already dispensed or pharmacy stock is insufficient.");
                return;
            }
            facade.dispensePrescription(rx.getId());
            refresh.run();
        });

        Button btnReject = UiComponents.dangerButton("Reject Unfulfilled prescription");
        btnReject.setOnAction(e -> {
            Prescription rx = rxTable.getSelectionModel().getSelectedItem();
            if (rx == null) return;
            try {
                facade.rejectPrescription(rx.getId());
                refresh.run();
            } catch (RuntimeException ex) {
                UiComponents.showError("Cannot Reject", ex.getMessage());
            }
        });

        getChildren().add(UiComponents.pageTitle("Pharmacy Inventory & Prescription Fulfillment"));
        if (!readOnly) {
            getChildren().add(new HBox(8, txtMedName, txtInitStock, txtPrice, txtThresh, btnNewMed, txtRestockQty, btnRestock));
        }
        getChildren().addAll(medTable, UiComponents.sectionTitle("Prescriptions Queue"));
        if (!readOnly) {
            getChildren().add(new HBox(10, btnDispense, btnReject));
        }
        getChildren().add(rxTable);
    }
}
