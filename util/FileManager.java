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

    public FileManager(){
        // the constructor only exists to check if inventory file exists or not, if it doesn't exist, we need to create one.
        File file = new File(this.inventoryFile);
        if (!file.exists()) {
            // create the default demo inventory list
            try (FileWriter writer = new FileWriter(this.inventoryFile)) {
                writer.write("In-House Custom\n500\n");
                writer.write("Cherry MX\n300\n");
                writer.write("Gateron\n300\n");
                writer.write("Kailh\n250\n");
            } catch (IOException e) {
                System.out.println("An error occurred while initializing inventory.");
            }
        }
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
                        throw new InvalidOrderException("Insufficient stock for " + source + ". Available: " + currentStock);
                    }
                    currentStock = currentStock - count;
                }

                updatedData += currentSource + "\n" + currentStock + "\n";
            }
        } catch (IOException e) {
            System.out.println("An error occurred while reading inventory.");
            return;
        }

        try (FileWriter invoiceFileWriter = new FileWriter(this.inventoryFile)) {
            invoiceFileWriter.write(updatedData);
        } catch (IOException e) {
            System.out.println("An error occurred while updating inventory.");
        }

        // done with inventory, now we can safely save the order
        try (FileWriter orderFileWriter = new FileWriter(this.ordersFile, true)) {
            orderFileWriter.write(order.getClass().getSimpleName() + "\n");
            orderFileWriter.write(order.getOrderID() + "\n");
            orderFileWriter.write(order.getClientName() + "\n");
            orderFileWriter.write(order.getSwitchCount() + "\n");
            orderFileWriter.write(order.getSwitchSource() + "\n");
            orderFileWriter.write(order.getSwitchSpecSummary() + "\n");
            orderFileWriter.write(finalTotal + "\n");
            System.out.println("File created and written successfully.");
        } catch (IOException e) {
            System.out.println("An error occurred while writing to the file.");
        }
    }

    public List<String> loadOrderHistory() throws IOException {
        List<String> history = new ArrayList<>();
        File file = new File(this.ordersFile);

        if (!file.exists()) {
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
                String finalTotal = reader.nextLine();

                String toAdd = orderID + ", " + orderType + ", " + clientName
                        + ", " + switchCount + "x " + switchSource
                        + " (" + switchSpecSummary + ") | Final Total: " + finalTotal;
                history.add(toAdd);
            }
        } catch (IOException e) {
            System.out.println("An error occurred while reading the file.");
            throw e;
        }

        return history;
    }
}
