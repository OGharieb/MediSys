package medisys.model;

import medisys.model.enums.Identifiable;

public class Medicine implements Identifiable {
    private final String id;
    private String name;
    private int stockQuantity;
    private double unitPrice;
    private int lowStockThreshold;

    public Medicine(String id, String name, int stockQuantity, double unitPrice, int lowStockThreshold) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Medicine ID is required");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Medicine name is required");
        if (stockQuantity < 0)
            throw new IllegalArgumentException("Stock cannot be negative");
        if (unitPrice < 0)
            throw new IllegalArgumentException("Unit price cannot be negative");

        this.id = id.trim();
        this.name = name.trim();
        this.stockQuantity = stockQuantity;
        this.unitPrice = unitPrice;
        this.lowStockThreshold = Math.max(0, lowStockThreshold);
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be blank");
        this.name = name.trim();
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0)
            throw new IllegalArgumentException("Stock cannot be negative");
        this.stockQuantity = stockQuantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0)
            throw new IllegalArgumentException("Unit price cannot be negative");
        this.unitPrice = unitPrice;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = Math.max(0, lowStockThreshold);
    }

    public boolean isLowStock() {
        return stockQuantity <= lowStockThreshold;
    }

    @Override
    public String toString() {
        return name + " (Stock: " + stockQuantity + ", EGP " + unitPrice + ")";
    }
}