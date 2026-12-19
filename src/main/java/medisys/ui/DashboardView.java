package medisys.ui;

import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import medisys.service.HospitalFacade;

public class DashboardView extends VBox {

    public DashboardView(HospitalFacade facade) {
        super(18);

        int totalPatients = facade.getAllPatients().size();
        int totalAppointments = facade.getAllAppointments().size();
        int waitingToday = facade.getWaitingQueue(LocalDate.now(), null).size();
        int unpaidInvoices = facade.getUnpaidInvoices().size();
        double revenue = facade.getTotalRevenueCollected();

        HBox statsRow = new HBox(14,
            UiComponents.statCard("Registered Patients", String.valueOf(totalPatients), "#2563eb"),
            UiComponents.statCard("Total Appointments", String.valueOf(totalAppointments), "#0891b2"),
            UiComponents.statCard("Waiting in Queue Today", String.valueOf(waitingToday), "#d97706"),
            UiComponents.statCard("Unpaid Invoices", String.valueOf(unpaidInvoices), "#dc2626"),
            UiComponents.statCard("Revenue Collected", "EGP " + revenue, "#16a34a")
        );

        VBox alertsCard = UiComponents.card();
        VBox.setVgrow(alertsCard, Priority.ALWAYS);

        ListView<String> alertList = new ListView<>(
            FXCollections.observableArrayList(facade.getLowStockAlerts())
        );
        if (alertList.getItems().isEmpty()) {
            alertList.getItems().add("All pharmacy inventory levels are healthy.");
        }
        VBox.setVgrow(alertList, Priority.ALWAYS);

        alertsCard.getChildren().addAll(
            UiComponents.sectionTitle("Pharmacy Low-Stock Observer Feed"),
            alertList
        );

        getChildren().addAll(
            UiComponents.pageTitle("Hospital Overview & Operational Summary"),
            statsRow,
            alertsCard
        );
    }
}
