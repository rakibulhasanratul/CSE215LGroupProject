package model;

import exceptions.InvalidOrderException;

public abstract class Order implements Billable {
    private final String orderID;
    private final String clientName;
    protected int switchCount;
    protected String switchSource;
    protected int perSwitchPrice;
    protected String switchSpecSummary;

    public Order(String orderID, String clientName, int switchCount, String switchSource, int perSwitchPrice,
            String switchSpecSummary)
            throws InvalidOrderException {
        if (switchCount <= 0) {
            throw new InvalidOrderException("Switch count must be greater than 0.");
        }
        if (perSwitchPrice <= 0) {
            throw new InvalidOrderException("Base unit price must be positive.");
        }
        this.orderID = orderID;
        this.clientName = clientName;
        this.switchCount = switchCount;
        this.switchSource = switchSource;
        this.perSwitchPrice = perSwitchPrice;
        this.switchSpecSummary = switchSpecSummary;
    }

    abstract public String getOrderType();

    public String getOrderID() {
        return this.orderID;
    }

    public String getClientName() {
        return this.clientName;
    }

    public int getSwitchCount() {
        return this.switchCount;
    }

    public String getSwitchSource() {
        return this.switchSource;
    }

    public String getSwitchSpecSummary() {
        return this.switchSpecSummary;
    }

    public double calculateTotal(double discountPercent, double rushFee) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new InvalidOrderException("Discount is expected between 0% and 100%. Got " + discountPercent + "%");
        }
        double total = this.calculateTotal() + rushFee;
        double discount = total * discountPercent / 100.00;
        return (total - discount);
    }

    public double calculateTotal(double discountPercent) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new InvalidOrderException("Discount is expected between 0% and 100%. Got " + discountPercent + "%");
        }
        double total = this.calculateTotal();
        double discount = total * discountPercent / 100.00;
        return (total - discount);
    }
}
