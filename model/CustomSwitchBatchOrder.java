package model;

import exceptions.InvalidOrderException;

public class CustomSwitchBatchOrder extends Order {
    private final double toolingSetupFee;
    private final boolean factoryLubed;

    public CustomSwitchBatchOrder(
            String orderID, String clientName, int switchCount, String switchSource, int baseUnitPrice,
            String switchSpecSummary,
            double toolingSetupFee, boolean factoryLubed) throws InvalidOrderException {
        if (!(switchSource.equals("In-House Custom"))) {
            throw new InvalidOrderException("Source must be \"In-House Custom\" for Custom Switch Batch Order");
        }

        final int minSwitchRequirement = 200;
        if (switchCount < minSwitchRequirement) {
            throw new InvalidOrderException(
                    "Cannot initiate a manufacturing request for less than " + minSwitchRequirement + " switches");
        }

        super(orderID, clientName, switchCount, switchSource, baseUnitPrice, switchSpecSummary);
        this.toolingSetupFee = toolingSetupFee;
        this.factoryLubed = factoryLubed;
        System.out.println("[Custom Switch Batch Order] Constructed");
    }

    @Override
    public double calculateTotal() {
        double lubingCost = this.factoryLubed ? this.switchCount * 15 : 0;
        System.out.println("[Custom Switch Batch Order] Determined lubing cost : " + lubingCost);

        double manufacturingCost = this.switchCount * this.perSwitchPrice;
        double margin = manufacturingCost * 30 / 100.0;
        double switchesPrice = manufacturingCost + margin;

        double total = (this.toolingSetupFee + switchesPrice + lubingCost);
        System.out.println("[Custom Switch Batch Order] Calculated total : " + total);
        return total;
    }

    @Override
    public String getOrderType() {
        return "Custom Switch Batch Order";
    }

    @Override
    public String generateInvoiceSummary() {
        return "CUSTOM SWITCH BATCH ORDER INVOICE\n"
                + "Order ID            : " + this.getOrderID() + "\n"
                + "Client              : " + this.getClientName() + "\n"
                + "Batch               : " + this.switchCount + "x " + this.switchSource + "\n"
                + "Switch Spec         : " + this.switchSpecSummary + "\n"
                + "Tooling Setup Fee   : " + this.toolingSetupFee + "\n"
                + "Factory Lubed       : " + (this.factoryLubed ? "Yes" : "No");
    }
}
