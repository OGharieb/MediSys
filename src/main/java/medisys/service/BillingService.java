package medisys.service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import medisys.model.Invoice;
import medisys.model.enums.InvoiceStatus;
import medisys.repository.Repository;
import medisys.service.decorator.BillComponent;
import medisys.service.strategy.PaymentStrategy;

public class BillingService {
    private final Repository<Invoice> invoiceRepo;

    public BillingService(Repository<Invoice> invoiceRepo) {
        if (invoiceRepo == null) {
            throw new IllegalArgumentException("Invoice repository cannot be null");
        }
        this.invoiceRepo = invoiceRepo;
    }

    public Invoice createInvoice(
            String invoiceId,
            String patientId,
            String appointmentId,
            BillComponent bill) {
        if (bill == null) {
            throw new IllegalArgumentException("Bill component cannot be null");
        }
        Invoice invoice = new Invoice(
                invoiceId,
                patientId,
                appointmentId,
                bill.getDescription(),
                bill.getCost(),
                LocalDate.now()
        );
        invoiceRepo.save(invoice);
        return invoice;
    }

    public boolean canPay(String invoiceId, double amount) {
        Invoice invoice = invoiceRepo.findById(invoiceId);
        return invoice != null && invoice.canAcceptPayment(amount);
    }

    public void processPayment(String invoiceId, double amount, PaymentStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Payment strategy cannot be null");
        }
        if (!canPay(invoiceId, amount)) {
            throw new IllegalStateException("Invalid payment amount or invoice not payable: " + invoiceId);
        }

        Invoice invoice = invoiceRepo.findById(invoiceId);
        String receiptSummary = strategy.processPayment(amount);
        invoice.recordPayment(amount, receiptSummary);
        invoiceRepo.save(invoice);
    }

    public Invoice findInvoiceById(String id) {
        return invoiceRepo.findById(id);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepo.findAll();
    }

    public List<Invoice> getUnpaidInvoices() {
        List<Invoice> unpaid = new ArrayList<>();
        for (Invoice inv : invoiceRepo.findAll()) {
            if (inv.getStatus() != InvoiceStatus.PAID) {
                unpaid.add(inv);
            }
        }
        return unpaid;
    }

    public double getTotalRevenueCollected() {
        double total = 0.0;
        for (Invoice inv : invoiceRepo.findAll()) {
            total += inv.getPaidAmount();
        }
        return Math.round(total * 100.0) / 100.0;
    }
}