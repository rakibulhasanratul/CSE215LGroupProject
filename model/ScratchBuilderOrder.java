package model;

import exceptions.InvalidOrderException;

public class ScratchBuilderOrder extends Order {
    private final double bareboneKitCost;
    private final boolean handLubedAndFilled;

    public ScratchBuilderOrder(
            String orderID, String clientName, int switchCount, String switchSource, int baseUnitPrice,
            String switchSpecSummary,
            double bareboneKitCost, boolean handLubedAndFilled) throws InvalidOrderException {
        if (switchCount < 60) {
            throw new InvalidOrderException("Cannot build a keyboard from scratch with less than 60 switches");
        }
        super(orderID, clientName, switchCount, switchSource, baseUnitPrice, switchSpecSummary);
        this.bareboneKitCost = bareboneKitCost;
        this.handLubedAndFilled = handLubedAndFilled;
        System.out.println("[Scratch Builder Order] Constructed");
    }

    @Override
    public String getOrderType() {
        return "Scratch Build Order";
    }

    @Override
    public double calculateTotal() {
        final double assemblyFee = 1500;
        final double vatPercentage = 15;

        double lubingCost = this.handLubedAndFilled ? this.switchCount * 10 : 0;
        System.out.println("[Scratch Builder Order] Determined lubing cost : " + lubingCost);

        double switchesPrice = this.switchCount * this.perSwitchPrice;
        double switchesVat = switchesPrice * vatPercentage / 100.0;

        double bareboneKitVat = this.bareboneKitCost * vatPercentage / 100;

        double total = ((this.bareboneKitCost + bareboneKitVat) + (switchesPrice + switchesVat) + assemblyFee
                + lubingCost);

        System.out.println("[Scratch Builder Order] Calculated total : " + total);
        return total;
    }

    @Override
    public String generateInvoiceSummary() {
        return "SCRATCH KEYBOARD BUILD INVOICE\n"
                + "Order ID            : " + this.getOrderID() + "\n"
                + "Client              : " + this.getClientName() + "\n"
                + "Switches            : " + this.switchCount + "x " + this.switchSource + "\n"
                + "Switch Spec         : " + this.switchSpecSummary + "\n"
                + "Barebone Kit        : " + this.bareboneKitCost + "\n"
                + "Hand Lubed & Filmed : " + (this.handLubedAndFilled ? "Yes" : "No");
    }
}
