package medisys.service.strategy;

public class CardPayment implements PaymentStrategy {
    private final String lastFourDigits;

    public CardPayment(String cardNumber) {
        if (cardNumber == null || cardNumber.trim().length() < 4) {
            throw new IllegalArgumentException("Card number must have at least 4 digits");
        }
        String trimmed = cardNumber.trim();
        this.lastFourDigits = trimmed.substring(trimmed.length() - 4);
    }

    @Override
    public String processPayment(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        return "Card payment of EGP " + amount + " (ending in " + lastFourDigits + ")";
    }
}