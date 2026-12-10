package model;

import exceptions.InvalidOrderException;

public abstract class Order implements Billable {
    private final String orderID;
    private final String clientName;
    protected int switchCount;
    protected String switchSource;
    protected int baseUnitPrice;
    protected String switchSpecSummary;

    Order(String orderID, String clientName, int switchCount, String switchSource, int baseUnitPrice,
            String switchSpecSummary)
            throws InvalidOrderException {
        this.orderID = orderID;
        this.clientName = clientName;
        this.switchCount = switchCount;
        this.switchSource = switchSource;
        this.baseUnitPrice = baseUnitPrice;
        this.switchSpecSummary = switchSpecSummary;
    }

    public String getOrderID() {
        return this.orderID;
    }

    public String getClientName() {
        return this.clientName;
    }

    public int getSwitchCount() {
        return this.switchCount;
    }

    public void setSwitchCount(int switchCount) {
        this.switchCount = switchCount;
    }

    public String getSwitchSource() {
        return this.switchSource;
    }

    public String getSwitchSpecSummary() {
        return this.switchSpecSummary;
    }

    public double calculateTotal(double discountPercent, double rushFee) {
        return -1;
    }

    public double calculateTotal(double discountPercent) {
        return -1;
    }

    @Override
    public String generateRecord() {
        return "";
    }
}
