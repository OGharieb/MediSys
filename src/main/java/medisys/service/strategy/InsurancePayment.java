package medisys.service.strategy;

public class InsurancePayment implements PaymentStrategy {
    private final String providerName;
    private final String policyNumber;

    public InsurancePayment(String providerName, String policyNumber) {
        if (providerName == null || providerName.isBlank()) {
            throw new IllegalArgumentException("Insurance provider is required");
        }
        if (policyNumber == null || policyNumber.isBlank()) {
            throw new IllegalArgumentException("Policy number is required");
        }
        this.providerName = providerName.trim();
        this.policyNumber = policyNumber.trim();
    }

    @Override
    public String processPayment(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        return "Insurance claim of EGP " + amount + " (" + providerName + " - Policy #" + policyNumber + ")";
    }
}