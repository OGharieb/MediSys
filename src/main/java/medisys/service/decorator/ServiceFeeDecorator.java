package medisys.service.decorator;

public class ServiceFeeDecorator extends BillDecorator {
    private final String serviceName;
    private final double fee;

    public ServiceFeeDecorator(BillComponent wrappedBill, String serviceName, double fee) {
        super(wrappedBill);
        if (serviceName == null || serviceName.isBlank()) {
            throw new IllegalArgumentException("Service name is required");
        }
        if (fee < 0) {
            throw new IllegalArgumentException("Service fee cannot be negative");
        }
        this.serviceName = serviceName.trim();
        this.fee = fee;
    }

    @Override
    public double getCost() {
        return Math.round((wrappedBill.getCost() + fee) * 100.0) / 100.0;
    }

    @Override
    public String getDescription() {
        return wrappedBill.getDescription() + " | " + serviceName + " (EGP " + fee + ")";
    }
}