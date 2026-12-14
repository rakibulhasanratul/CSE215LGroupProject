package util;

import exceptions.InvalidOrderException;
import model.Order;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileManager {
    private final String ordersFile = "orders.txt";
    private final String inventoryFile = "inventory.txt";

    public FileManager() {
        // the constructor only exists to check if inventory file exists or not, if it
        // doesn't exist, we need to create one.
        File file = new File(this.inventoryFile);
        if (!file.exists()) {
            System.out.println("[File Manager Constructor] inventory.txt does not exist");
            // create the default demo inventory list
            try (FileWriter writer = new FileWriter(this.inventoryFile)) {
                writer.write("In-House Custom\n10000\n");
                writer.write("Cherry MX\n3000\n");
                writer.write("Gateron\n3000\n");
                writer.write("Kailh\n2500\n");
                System.out.println("[File Manager Constructor] Created " + this.inventoryFile + " with default values");
            } catch (IOException e) {
                System.out.println("[Exception] " + e);
            }
        }
        System.out.println("[File Manager] Constructed");
    }

    public void saveInvoiceRecord(Order order, double finalTotal) {
        // business logic - we need to update the inventory list first.
        File file = new File(this.inventoryFile);
        String updatedData = "";
        String source = order.getSwitchSource();
        int count = order.getSwitchCount();

        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String currentSource = reader.nextLine();
                int currentStock = Integer.parseInt(reader.nextLine());

                if (currentSource.equals(source)) {
                    if (currentStock < count) {
                        throw new InvalidOrderException(
                                "Insufficient stock for " + source + ". Available: " + currentStock);
                    }
                    currentStock = currentStock - count;
                }

                updatedData += currentSource + "\n" + currentStock + "\n";
            }
        } catch (IOException e) {
            System.out.println("[Exception] " + e);
            return;
        }

        try (FileWriter invoiceFileWriter = new FileWriter(this.inventoryFile)) {
            invoiceFileWriter.write(updatedData);
            System.out.println("[Save Invoice Record] Updated inventory record");
        } catch (IOException e) {
            System.out.println("[Exception] " + e);
        }

        // done with inventory, now we can safely save the order
        try (FileWriter orderFileWriter = new FileWriter(this.ordersFile, true)) {
            orderFileWriter.write(order.getOrderType() + "\n");
            orderFileWriter.write(order.getOrderID() + "\n");
            orderFileWriter.write(order.getClientName() + "\n");
            orderFileWriter.write(order.getSwitchCount() + "\n");
            orderFileWriter.write(order.getSwitchSource() + "\n");
            orderFileWriter.write(order.getSwitchSpecSummary() + "\n");
            orderFileWriter.write(order.calculateTotal() + "\n");
            orderFileWriter.write(finalTotal + "\n");
            System.out.println("[Save Invoice Record] Written Order (Order ID: " + order.getOrderID() + ").");
        } catch (IOException e) {
            System.out.println("[Exception] " + e);
        }
    }

    public List<String> loadOrderHistory() throws IOException {
        List<String> history = new ArrayList<String>();
        File file = new File(this.ordersFile);

        if (!file.exists()) {
            System.out
                    .println("[Load Order History] File " + this.ordersFile + " does not exist, returning empty list");
            return history;
        }

        try (Scanner reader = new Scanner(file)) {
            while (reader.hasNextLine()) {
                String orderType = reader.nextLine();
                String orderID = reader.nextLine();
                String clientName = reader.nextLine();
                String switchCount = reader.nextLine();
                String switchSource = reader.nextLine();
                String switchSpecSummary = reader.nextLine();
                String baseTotal = reader.nextLine();
                String finalTotal = reader.nextLine();

                String toAdd = "Order ID: " + orderID + ", " + orderType + " for " + clientName
                        + ", " + switchCount + "x " + switchSource + "(" + switchSpecSummary + ")"
                        + ", Base Total: " + baseTotal
                        + ", Final Total: " + finalTotal;
                history.add(toAdd);
                System.out.println("[Load Order History] Recovered Order (Order ID: " + orderID + ")");
            }
        } catch (IOException e) {
            System.out.println("[Exception] " + e);
            throw e;
        }

        System.out.println("[Load Order History] Loaded orders from " + this.ordersFile);
        return history;
    }
}
