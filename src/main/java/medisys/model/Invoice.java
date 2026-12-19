package medisys.model;

import java.time.LocalDate;

import medisys.model.enums.Identifiable;
import medisys.model.enums.InvoiceStatus;

public class Invoice implements Identifiable {
    private final String id;
    private final String patientId;
    private final String appointmentId;
    private final String invoiceSummary;
    private final double totalAmount;
    private double paidAmount;
    private InvoiceStatus status;
    private String paymentHistory;
    private final LocalDate issuedDate;

    public Invoice(
        String id, String patientId, String appointmentId,
        String invoiceSummary, double totalAmount, LocalDate issuedDate
    ) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Invoice ID is required");
        if (patientId == null || appointmentId == null || invoiceSummary == null) {
            throw new IllegalArgumentException("Patient ID, appointment ID, and summary are required");
        }
        if (totalAmount < 0) throw new IllegalArgumentException("Total amount cannot be negative");
        if (issuedDate == null) throw new IllegalArgumentException("Issued date is required");

        this.id = id.trim();
        this.patientId = patientId.trim();
        this.appointmentId = appointmentId.trim();
        this.invoiceSummary = invoiceSummary.trim();
        this.totalAmount = totalAmount;
        this.paidAmount = 0.0;
        this.status = (totalAmount == 0.0) ? InvoiceStatus.PAID : InvoiceStatus.UNPAID;
        this.paymentHistory = "";
        this.issuedDate = issuedDate;
    }

    @Override
    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getAppointmentId() { return appointmentId; }
    public String getInvoiceSummary() { return invoiceSummary; }
    public double getTotalAmount() { return totalAmount; }
    public double getPaidAmount() { return paidAmount; }
    public InvoiceStatus getStatus() { return status; }
    public String getPaymentHistory() { return paymentHistory; }
    public LocalDate getIssuedDate() { return issuedDate; }

    public double getRemainingBalance() {
        return Math.round((totalAmount - paidAmount) * 100.0) / 100.0;
    }

    public boolean canAcceptPayment(double amount) {
        return status != InvoiceStatus.PAID && amount > 0 && amount <= getRemainingBalance();
    }

    public void recordPayment(double amount, String methodSummary) {
        if (!canAcceptPayment(amount)) {
            throw new IllegalArgumentException("Invalid payment amount: " + amount);
        }
        if (methodSummary == null || methodSummary.isBlank()) {
            throw new IllegalArgumentException("Payment method is required");
        }

        this.paidAmount = Math.round((this.paidAmount + amount) * 100.0) / 100.0;
        String entry = LocalDate.now() + " - EGP " + amount + " (" + methodSummary.trim() + ")";
        this.paymentHistory = this.paymentHistory.isEmpty()
            ? entry
            : this.paymentHistory + " | " + entry;

        if (getRemainingBalance() == 0.0) {
            this.status = InvoiceStatus.PAID;
        } else {
            this.status = InvoiceStatus.PARTIALLY_PAID;
        }
    }
}