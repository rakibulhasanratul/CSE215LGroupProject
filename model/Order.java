package model;

import exceptions.InvalidOrderException;

public abstract class Order implements Billable {
    private final String orderID;
    private final String clientName;
    protected int switchCount;
    protected String switchSource;
    protected int baseUnitPrice;
    protected String switchSpecSummary;

    Order(String orderID, String clientName, int switchCount, String switchSource, int baseUnitPrice, String switchSpecSummary)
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
        return clientName;
    }

    public int getSwitchCount() {
        return switchCount;
    }

    public void setSwitchCount(int switchCount) {
        this.switchCount = switchCount;
    }

    public String getSwitchSource() {
        return switchSource;
    }

    public String getSwitchSpecSummary() {
        return switchSpecSummary;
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
