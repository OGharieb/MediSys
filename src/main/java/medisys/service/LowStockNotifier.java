package medisys.service;

import java.util.ArrayList;
import java.util.List;

import medisys.model.Medicine;

public class LowStockNotifier implements StockObserver {
    private final List<String> alerts = new ArrayList<>();

    @Override
    public void onLowStock(Medicine medicine) {
        String label = (medicine.getStockQuantity() == 0) ? "OUT OF STOCK" : "LOW STOCK";
        String message = label + ": " + medicine.getName()
                + " (" + medicine.getStockQuantity()
                + " left, Reorder level: " + medicine.getLowStockThreshold() + ")";
        alerts.add(message);
    }

    public List<String> getAlerts() {
        return new ArrayList<>(alerts);
    }

    public void clearAlerts() {
        alerts.clear();
    }
    public void clearAlertFor(String medicineName) {
        alerts.removeIf(msg -> msg.contains(medicineName));
    }
}