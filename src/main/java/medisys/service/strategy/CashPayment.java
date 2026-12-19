package medisys.service.strategy;

public class CashPayment implements PaymentStrategy{

    @Override
    public String processPayment(double amount){
        if(amount<0){
            throw new IllegalArgumentException("Amount must be positive");
        }
        return "Cash payment of EGP "+ amount;
    }
}
