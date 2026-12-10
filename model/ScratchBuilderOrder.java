package model;

import exceptions.InvalidOrderException;

public class ScratchBuilderOrder extends Order {
    private final double bareboneKitCost;
    private final boolean handLubedAndFilled;

    public ScratchBuilderOrder(
            String orderID, String clientName, int switchCount, String switchSource, int baseUnitPrice,
            String switchSpecSummary,
            double bareboneKitCost, boolean handLubedAndFilled) throws InvalidOrderException {
        super(orderID, clientName, switchCount, switchSource, baseUnitPrice, switchSpecSummary);
        this.bareboneKitCost = bareboneKitCost;
        this.handLubedAndFilled = handLubedAndFilled;
    }

    @Override
    public double calculateTotal() {
        return -1;
    }

    @Override
    public String generateInvoiceSummary() {
        return "";
    }
}
