package model;

import exceptions.InvalidOrderException;

public class ClientModdingOrder extends Order {
    private final boolean requiredDesoldering;
    private final boolean foamAndStabTuning;

    public ClientModdingOrder(
            String orderID, String clientName, int switchCount, String switchSource, int baseUnitPrice,
            String switchSpecSummary,
            boolean requiredDesoldering, boolean foamAndStabTuning) throws InvalidOrderException {
        super(orderID, clientName, switchCount, switchSource, baseUnitPrice, switchSpecSummary);
        this.requiredDesoldering = requiredDesoldering;
        this.foamAndStabTuning = foamAndStabTuning;
    }

    @Override
    public double calculateTotal() {
        return 0;
    }

    @Override
    public String generateInvoiceSummary() {
        return "";
    }
}
