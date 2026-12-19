package medisys.service.decorator;

public class MedicineChargeDecorator extends BillDecorator {
    private final String medicineName;
    private final int quantity;
    private final double unitPrice;

    public MedicineChargeDecorator(BillComponent wrappedBill, String medicineName, int quantity, double unitPrice)
     {
        super(wrappedBill);
        if (medicineName == null || medicineName.isBlank()) {
            throw new IllegalArgumentException("Medicine name is required");
        }
        if (quantity <= 0 || unitPrice < 0) {
            throw new IllegalArgumentException("Invalid medicine quantity or unit price");
        }
        this.medicineName = medicineName.trim();
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    @Override
    public double getCost() {
        return Math.round((wrappedBill.getCost() + (quantity * unitPrice)) * 100.0) / 100.0;
    }

    @Override
    public String getDescription() {
        double subtotal = Math.round((quantity * unitPrice) * 100.0) / 100.0;
        return wrappedBill.getDescription()
                + " | " + medicineName + " x" + quantity + " (EGP " + subtotal + ")";
    }
}