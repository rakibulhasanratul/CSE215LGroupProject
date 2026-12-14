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
        System.out.println("[Client Modding Order] Constructed");
    }

    @Override
    public String getOrderType() {
        return "Modding Order";
    }

    @Override
    public double calculateTotal() {
        final double fixedCost = 2000;
        // fixed cost includes cost of doing machineries, labors etc.
        final double vatPercentage = 15;

        double desolderCost = this.requiredDesoldering ? this.switchCount * 50 : 0;
        System.out.println("[Client Modding Order] Determined desoldering cost : " + desolderCost);

        double tuningCost = this.foamAndStabTuning ? this.switchCount * 15 : 0;
        System.out.println("[Client Modding Order] Determined tuning cost : " + tuningCost);

        double switchesPrice = this.switchCount * this.baseUnitPrice;
        double switchesVat = switchesPrice * vatPercentage / 100.0;

        double total = (fixedCost + (switchesPrice + switchesVat) + desolderCost + tuningCost);
        System.out.println("[Client Modding Order] Calculated total : " + total);
        return total;
    }

    @Override
    public String generateInvoiceSummary() {
        return "KEYBOARD MODDING ORDER INVOICE\n"
                + "Order ID            : " + this.getOrderID() + "\n"
                + "Client              : " + this.getClientName() + "\n"
                + "Switches            : " + this.switchCount + "x " + this.switchSource + "\n"
                + "Switch Spec         : " + this.switchSpecSummary + "\n"
                + "Desoldering Needed  : " + (this.requiredDesoldering ? "Yes" : "No") + "\n"
                + "Tuning Needed       : " + (this.foamAndStabTuning ? "Yes" : "No");
    }
}
