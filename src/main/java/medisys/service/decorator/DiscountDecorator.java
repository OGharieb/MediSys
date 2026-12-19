package medisys.service.decorator;

public class DiscountDecorator extends BillDecorator {
    private final double discountPercent;

    public DiscountDecorator(BillComponent wrappedBill, double discountPercent) {
        super(wrappedBill);
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount percent must be between 0 and 100");
        }
        this.discountPercent = discountPercent;
    }

    @Override
    public double getCost() {
        double currentTotal = wrappedBill.getCost();
        double discounted = currentTotal * (1.0 - (discountPercent / 100.0));
        return Math.round(discounted * 100.0) / 100.0;
    }

    @Override
    public String getDescription() {
        return wrappedBill.getDescription() + " | Discount (-" + discountPercent + "%)";
    }
}