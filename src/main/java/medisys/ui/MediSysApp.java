package medisys.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import medisys.service.HospitalFacade;

public class MediSysApp extends Application {
    private Stage primaryStage;
    private HospitalFacade facade;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.facade = new HospitalFacade();

        primaryStage.setTitle("MediSys — Hospital & Clinic Management System");
        showLogin();
        primaryStage.show();
    }

    public void showLogin() {
        LoginView loginView = new LoginView(facade, this::showMainLayout);
        Scene scene = new Scene(loginView, 1180, 740);
        primaryStage.setScene(scene);
    }

    public void showMainLayout() {
        MainLayout mainLayout = new MainLayout(facade, () -> {
            facade.logout();
            showLogin();
        });
        Scene scene = new Scene(mainLayout, 1240, 780);
        primaryStage.setScene(scene);
    }
}
