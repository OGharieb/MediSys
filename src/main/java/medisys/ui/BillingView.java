package medisys.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import medisys.model.Appointment;
import medisys.model.Invoice;
import medisys.model.Medicine;
import medisys.model.Patient;
import medisys.model.Prescription;
import medisys.model.user.Doctor;
import medisys.model.user.User;
import medisys.service.HospitalFacade;
import medisys.service.decorator.BillComponent;
import medisys.service.decorator.ConsultationBill;
import medisys.service.decorator.DiscountDecorator;
import medisys.service.decorator.MedicineChargeDecorator;
import medisys.service.decorator.ServiceFeeDecorator;
import medisys.service.strategy.CardPayment;
import medisys.service.strategy.CashPayment;
import medisys.service.strategy.InsurancePayment;
import medisys.service.strategy.PaymentStrategy;

public class BillingView extends VBox {

    public BillingView(HospitalFacade facade) {
        super(14);

        TableView<Invoice> invTable = new TableView<>();
        VBox.setVgrow(invTable, Priority.ALWAYS);

        TableColumn<Invoice, String> cId = new TableColumn<>("INV ID");
        cId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));
        cId.setPrefWidth(75);

        TableColumn<Invoice, String> cPat = new TableColumn<>("Patient");
        cPat.setCellValueFactory(d -> {
            Patient p = facade.findPatientById(d.getValue().getPatientId());
            return new SimpleStringProperty(p != null ? p.getName() : d.getValue().getPatientId());
        });
        cPat.setPrefWidth(140);

        TableColumn<Invoice, String> cAppt = new TableColumn<>("Appt");
        cAppt.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAppointmentId()));
        cAppt.setPrefWidth(75);

        TableColumn<Invoice, String> cTotal = new TableColumn<>("Total (EGP)");
        cTotal.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTotalAmount())));
        cTotal.setPrefWidth(95);

        TableColumn<Invoice, String> cPaid = new TableColumn<>("Paid (EGP)");
        cPaid.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getPaidAmount())));
        cPaid.setPrefWidth(95);

        TableColumn<Invoice, String> cRem = new TableColumn<>("Remaining");
        cRem.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getRemainingBalance())));
        cRem.setPrefWidth(95);

        TableColumn<Invoice, String> cStatus = new TableColumn<>("Status");
        cStatus.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStatus())));
        cStatus.setPrefWidth(115);

        TableColumn<Invoice, String> cDesc = new TableColumn<>("Itemized Breakdown (Decorators)");
        cDesc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getInvoiceSummary()));
        cDesc.setPrefWidth(360);

        invTable.getColumns().addAll(cId, cPat, cAppt, cTotal, cPaid, cRem, cStatus, cDesc);

        Runnable refresh = () -> {
            invTable.setItems(FXCollections.observableArrayList(facade.getAllInvoices()));
            invTable.refresh();
        };
        refresh.run();

        // 1. Decorator Invoice Builder Card
        VBox buildCard = UiComponents.card();
        ComboBox<Appointment> cbAppt = new ComboBox<>(FXCollections.observableArrayList(facade.getAllAppointments()));
        cbAppt.setPromptText("Select Appointment");
        cbAppt.setPrefWidth(195);
        cbAppt.setConverter(new javafx.util.StringConverter<>() {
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

        CheckBox chkIncludeRx = new CheckBox("Auto-wrap Appointment Prescriptions");
        chkIncludeRx.setSelected(true);

        TextField txtService = UiComponents.input("Extra Lab/Service (e.g. ECG)");
        txtService.setPrefWidth(180);
        TextField txtServiceFee = UiComponents.input("Fee EGP");
        txtServiceFee.setPrefWidth(85);

        TextField txtDiscount = UiComponents.input("Discount % (0-100)");
        txtDiscount.setPrefWidth(130);

        Button btnCreateInv = UiComponents.primaryButton("+ Generate Itemized Invoice");
        btnCreateInv.setOnAction(e -> {
            Appointment appt = cbAppt.getValue();
            if (appt == null) {
                UiComponents.showError("Select Appointment", "Choose an appointment to generate an invoice for.");
                return;
            }
            try {
                User docUser = facade.findUserById(appt.getDoctorId());
                double baseFee = (docUser instanceof Doctor d) ? d.getConsultationFee() : 300.0;
                String docName = (docUser != null) ? docUser.getName() : appt.getDoctorId();

                BillComponent bill = new ConsultationBill(docName, baseFee);

                if (chkIncludeRx.isSelected()) {
                    for (Prescription rx : facade.getAllPrescriptions()) {
                        if (rx.getAppointmentId().equals(appt.getId())) {
                            Medicine med = facade.findMedicineById(rx.getMedicineId());
                            if (med != null) {
                                bill = new MedicineChargeDecorator(bill, med.getName(), rx.getQuantity(), med.getUnitPrice());
                            }
                        }
                    }
                }

                if (!txtService.getText().isBlank() && !txtServiceFee.getText().isBlank()) {
                    double fee = Double.parseDouble(txtServiceFee.getText().trim());
                    bill = new ServiceFeeDecorator(bill, txtService.getText(), fee);
                }

                if (!txtDiscount.getText().isBlank()) {
                    double disc = Double.parseDouble(txtDiscount.getText().trim());
                    if (disc > 0) {
                        bill = new DiscountDecorator(bill, disc);
                    }
                }

                facade.createInvoice(appt.getPatientId(), appt.getId(), bill);
                txtService.clear();
                txtServiceFee.clear();
                txtDiscount.clear();
                refresh.run();
            } catch (NumberFormatException ex) {
                UiComponents.showError("Invalid Number", "Enter numeric values for service fee or discount %.");
            } catch (RuntimeException ex) {
                UiComponents.showError("Invoice Error", ex.getMessage());
            }
        });

        buildCard.getChildren().addAll(
            UiComponents.sectionTitle("Generate Invoice (Decorator Pattern)"),
            new HBox(8, cbAppt, chkIncludeRx, txtService, txtServiceFee, txtDiscount, btnCreateInv)
        );

        // 2. Strategy Payment Card
        VBox payCard = UiComponents.card();
        TextField txtAmount = UiComponents.input("Payment Amount (EGP)");
        txtAmount.setPrefWidth(155);

        ComboBox<String> cbMethod = new ComboBox<>(FXCollections.observableArrayList("CASH", "CARD", "INSURANCE"));
        cbMethod.setValue("CASH");

        TextField txtDetail1 = UiComponents.input("Card # or Ins. Provider");
        txtDetail1.setPrefWidth(170);
        TextField txtDetail2 = UiComponents.input("Policy # (Insurance)");
        txtDetail2.setPrefWidth(145);

        Button btnPay = UiComponents.primaryButton("Process Payment");
        btnPay.setOnAction(e -> {
            Invoice sel = invTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                UiComponents.showError("Select Invoice", "Click an invoice row in the table first.");
                return;
            }
            try {
                double amt = Double.parseDouble(txtAmount.getText().trim());
                if (!facade.canPay(sel.getId(), amt)) {
                    UiComponents.showError("Invalid Amount",
                        "Amount must be > 0 and cannot exceed remaining balance (EGP " + sel.getRemainingBalance() + ").");
                    return;
                }
                PaymentStrategy strategy = switch (cbMethod.getValue()) {
                    case "CARD" -> new CardPayment(txtDetail1.getText());
                    case "INSURANCE" -> new InsurancePayment(txtDetail1.getText(), txtDetail2.getText());
                    default -> new CashPayment();
                };
                facade.processPayment(sel.getId(), amt, strategy);
                txtAmount.clear();
                refresh.run();
                UiComponents.showInfo("Payment Recorded",
                    "Updated status: " + sel.getStatus() + " | Remaining: EGP " + sel.getRemainingBalance());
            } catch (NumberFormatException ex) {
                UiComponents.showError("Invalid Amount", "Enter a valid numeric payment amount.");
            } catch (RuntimeException ex) {
                UiComponents.showError("Payment Failed", ex.getMessage());
            }
        });

        payCard.getChildren().addAll(
            UiComponents.sectionTitle("Record Full / Partial Payment (Strategy Pattern)"),
            new HBox(8, txtAmount, cbMethod, txtDetail1, txtDetail2, btnPay)
        );

        getChildren().addAll(
            UiComponents.pageTitle("Billing, Itemized Invoices & Payments"),
            buildCard,
            invTable,
            payCard
        );
    }
}
