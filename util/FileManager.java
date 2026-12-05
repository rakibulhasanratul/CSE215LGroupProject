package util;

import model.Order;

import java.io.IOException;
import java.util.List;

public class FileManager {
    private String ordersFile;
    private String inventoryFile;

    public void saveInvoiceRecord(Order order, double finalTotal) {

    }

    public List<Order> loadOrderHistory() throws IOException {
        return List.of();
    }
}
