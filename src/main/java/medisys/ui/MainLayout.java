package medisys.ui;

import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import medisys.model.enums.Role;
import medisys.model.user.User;
import medisys.service.HospitalFacade;

public class MainLayout extends BorderPane {
    private final HospitalFacade facade;
    private final VBox navBox = new VBox(6);
    private final Label liveAlertBanner = new Label();

    public MainLayout(HospitalFacade facade, Runnable onLogout) {
        this.facade = facade;
        setStyle("-fx-background-color: #f1f5f9;");

        User user = facade.getCurrentUser();
        Role role = user.getRole();

        // Top Live Observer Banner (Observer #2 — reacts live in UI when stock drops)
        liveAlertBanner.setMaxWidth(Double.MAX_VALUE);
        liveAlertBanner.setPadding(new Insets(8, 16, 8, 16));
        liveAlertBanner.setStyle("-fx-background-color: #fef2f2; -fx-text-fill: #b91c1c; -fx-font-weight: bold;");
        liveAlertBanner.setVisible(false);
        liveAlertBanner.setManaged(false);

        facade.addStockObserver(med -> {
            liveAlertBanner.setText("⚠ LIVE STOCK ALERT: " + med.getName()
                    + " dropped to " + med.getStockQuantity()
                    + " (Threshold: " + med.getLowStockThreshold() + ")");
            liveAlertBanner.setVisible(true);
            liveAlertBanner.setManaged(true);
        });

        // Left Sidebar
        VBox sidebar = new VBox(14);
        sidebar.setPrefWidth(230);
        sidebar.setPadding(new Insets(20, 14, 20, 14));
        sidebar.setStyle("-fx-background-color: #0f172a;");

        Label appTitle = new Label("MediSys");
        appTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label userBadge = new Label(user.getName() + "\nRole: " + role);
        userBadge.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8;");

        // Role-Based Navigation Tabs
        addNavButton("Overview", () -> new DashboardView(facade));

        if (role == Role.ADMIN || role == Role.RECEPTIONIST || role == Role.DOCTOR) {
            addNavButton("Patients", () -> new PatientsView(facade));
        }
        if (role == Role.ADMIN || role == Role.RECEPTIONIST || role == Role.DOCTOR) {
            addNavButton("Appointments & Queue", () -> new AppointmentsQueueView(facade));
        }
        if (role == Role.ADMIN || role == Role.DOCTOR) {
            addNavButton("Consultations", () -> new ConsultationsView(facade));
        }
        if (role == Role.ADMIN || role == Role.PHARMACIST || role == Role.DOCTOR) {
            addNavButton("Pharmacy", () -> new PharmacyView(facade));
        }
        if (role == Role.ADMIN || role == Role.ACCOUNTANT || role == Role.RECEPTIONIST) {
            addNavButton("Billing & Payments", () -> new BillingView(facade));
        }
        if (role == Role.ADMIN) {
            addNavButton("Staff & Doctors", () -> new StaffAdminView(facade));
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnLogout = UiComponents.dangerButton("Logout");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setOnAction(e -> onLogout.run());

        sidebar.getChildren().addAll(appTitle, userBadge, navBox, spacer, btnLogout);

        setLeft(sidebar);
        setTop(liveAlertBanner);
        setContent(new DashboardView(facade));
    }

    private void addNavButton(String label, Supplier<Node> viewFactory) {
        Button btn = new Button(label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #e2e8f0;"
            + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 10 12;"
            + "-fx-background-radius: 6; -fx-cursor: hand;"
        );
        btn.setOnAction(e -> setContent(viewFactory.get()));
        navBox.getChildren().add(btn);
    }

    private void setContent(Node view) {
        HBox wrapper = new HBox(view);
        HBox.setHgrow(view, Priority.ALWAYS);
        wrapper.setPadding(new Insets(20));
        setCenter(wrapper);
    }
}
