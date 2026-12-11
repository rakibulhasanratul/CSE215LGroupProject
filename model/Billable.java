package model;

public interface Billable {
    double calculateTotal();

    String generateInvoiceSummary();
}
