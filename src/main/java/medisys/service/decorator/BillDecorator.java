package medisys.service.decorator;

public abstract class BillDecorator implements BillComponent {
    protected final BillComponent wrappedBill;

    protected BillDecorator(BillComponent wrappedBill) {
        if (wrappedBill == null) {
            throw new IllegalArgumentException("Wrapped bill cannot be null");
        }
        this.wrappedBill = wrappedBill;
    }
}