import exceptions.InvalidOrderException;
import model.ClientModdingOrder;
import model.CustomSwitchBatchOrder;
import model.Order;
import model.ScratchBuilderOrder;
import util.FileManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.List;

public class ERPInvoiceFrame extends JFrame implements ActionListener {
    private final FileManager fileManager;
    private final JComboBox<String> serviceTypeBox;
    private final JTextField clientNameField;
    private final JTextField switchCountField;
    private final JComboBox<String> switchSourceBox;
    private final JComboBox<String> feelVariantBox;
    private final JComboBox<String> pinOptionBox;
    private final JComboBox<String> heightProfileBox;
    private final JComboBox<String> sprintForceBox;
    private final JComboBox<String> materialBox;
    private final JTextField discountField;
    private final JCheckBox rushCheckBox;
    private final JTextArea outputArea;
    private final JButton generateButton;

    public ERPInvoiceFrame() {
        final String[] serviceTypes = { "Scratch Build", "Client Modding", "Custom Switch Batch" },
                switchSources = { "In-House Custom", "Cherry MX", "Gateron", "Kailh" },
                feelVariants = { "Linear", "Tactile", "Clicky" },
                pinOptions = { "5-Pin", "3-Pin" },
                heightProfiles = { "Standard MX", "Low-Profile", "Long-Pole" },
                sprintForceOptions = { "45g", "55g", "62g", "67g" },
                materials = { "Nylon", "Polycarbonate", "POM" };

        // initialize properties
        this.fileManager = new FileManager();
        this.serviceTypeBox = new JComboBox<String>(serviceTypes);
        this.clientNameField = new JTextField();
        this.switchCountField = new JTextField();
        this.switchSourceBox = new JComboBox<String>(switchSources);
        this.feelVariantBox = new JComboBox<String>(feelVariants);
        this.pinOptionBox = new JComboBox<String>(pinOptions);
        this.heightProfileBox = new JComboBox<String>(heightProfiles);
        this.sprintForceBox = new JComboBox<String>(sprintForceOptions);
        this.materialBox = new JComboBox<String>(materials);
        this.discountField = new JTextField("0");
        this.rushCheckBox = new JCheckBox("Rush Order");
        this.generateButton = new JButton("Generate Invoice");
        this.generateButton.setBackground(new Color(0, 103, 192)); // using Windows blue shade
        this.generateButton.setForeground(Color.WHITE);
        this.generateButton.setFocusPainted(false);
        this.generateButton.addActionListener(this);
        System.out.println("[Invoice Frame Constructor] Instantiated each of the properties");

        // Setup UI
        this.setTitle("ERP Invoice Management System");
        this.setSize(1024, 576);
        System.out.println("[Invoice Frame Constructor] Set title, background color, size");

        // this line is to make sure closing the window actually kills the program.
        // It's annoying when I literally have to CTRL+C to kill from terminal.
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        System.out.println("[Invoice Frame Constructor] Set default closing operation to exit on close");

        // layout - populating following tailwind class properties: grid-columns-2,
        // gap-x-[5px], gap-y-[2px]
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 2));
        form.setBackground(Color.white);
        form.setPreferredSize(new Dimension(360, 0));
        form.add(new JLabel("Service Type:"));
        form.add(this.serviceTypeBox);
        form.add(new JLabel("Client Name:"));
        form.add(this.clientNameField);
        form.add(new JLabel("Switch Count:"));
        form.add(this.switchCountField);
        form.add(new JLabel("Switch Source:"));
        form.add(this.switchSourceBox);
        form.add(new JLabel("Feel Variant:"));
        form.add(this.feelVariantBox);
        form.add(new JLabel("Pin Option:"));
        form.add(this.pinOptionBox);
        form.add(new JLabel("Height Profile:"));
        form.add(this.heightProfileBox);
        form.add(new JLabel("Spring Force:"));
        form.add(this.sprintForceBox);
        form.add(new JLabel("Material:"));
        form.add(this.materialBox);
        form.add(new JLabel("Discount (%):"));
        form.add(this.discountField);
        form.add(this.rushCheckBox);
        form.add(this.generateButton);
        System.out.println("[Invoice Frame Constructor] Configured CRM form");

        this.outputArea = new JTextArea();
        this.outputArea.setEditable(false);
        this.outputArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        System.out.println("[Invoice Frame Constructor] Configured output area");

        this.add(form, BorderLayout.WEST);
        this.add(new JScrollPane(this.outputArea), BorderLayout.CENTER);
        System.out.println("[Invoice Frame Constructor] Add form & output area to the frame");

        // load order histories at the start of the program
        try {
            List<String> history = this.fileManager.loadOrderHistory();
            this.outputArea.setText("--- PAST ORDERS (" + history.size() + ") ---\n");
            for (String order : history) {
                this.outputArea.append(order + "\n");
            }
            System.out.println("[Invoice Frame Constructor] Loaded order history");
        } catch (IOException e) {
            outputArea.setText("Could not load order history.\n");
            System.out.println("[Exception] " + e);
        }

        this.setVisible(true);
        System.out.println("[Invoice Frame Constructor] Triggered visibility");
    }

    static void main(String[] args) {
        new ERPInvoiceFrame();
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        System.out.println("[Invoice Frame] Action triggered for " + event);
        this.processOrder();
    }

    private void processOrder() throws InvalidOrderException {
        final double bareboneCost = 1000;
        final double rushFee = 500;
        final double toolingSetupFee = 4000;

        try {
            String client = this.clientNameField.getText().trim();
            if (client.isEmpty()) {
                throw new InvalidOrderException("Client name cannot be empty.");
            }

            int count = Integer.parseInt(this.switchCountField.getText().trim());
            System.out.println("[Process Order] Successfully parsed switch count from field");

            double discount = Double.parseDouble(this.discountField.getText().trim());
            System.out.println("[Process Order] Successfully parsed discount percentage from field");

            String source = (String) this.switchSourceBox.getSelectedItem();
            String specs = "Feel Variant: " + this.feelVariantBox.getSelectedItem() + ", "
                    + "Pin Option: " + this.pinOptionBox.getSelectedItem() + ", "
                    + "Height Profile: " + this.heightProfileBox.getSelectedItem() + ", "
                    + "Spring Force: " + this.sprintForceBox.getSelectedItem() + ", "
                    + "Material: " + this.materialBox.getSelectedItem();

            String orderId = "ORD-" + (System.currentTimeMillis() % 10000);
            System.out.println("[Process Order] Generated Order ID based on current time");

            Order order;
            int serviceTypeSelection = serviceTypeBox.getSelectedIndex();
            if (serviceTypeSelection == 0) {
                order = new ScratchBuilderOrder(orderId, client, count, source, 30, specs, bareboneCost, true);
            } else if (serviceTypeSelection == 1) {
                order = new ClientModdingOrder(orderId, client, count, source, 30, specs, true, true);
            } else {
                order = new CustomSwitchBatchOrder(orderId, client, count, source, 15, specs, toolingSetupFee, true);
            }
            System.out.println("[Process Order] Created Corresponding Order object based on choice");

            double baseTotal = order.calculateTotal();
            double finalTotal;
            if (this.rushCheckBox.isSelected()) {
                finalTotal = order.calculateTotal(discount, rushFee);
            } else {
                finalTotal = order.calculateTotal(discount);
            }
            System.out.println("[Process Order] Calculated Final Total");

            this.fileManager.saveInvoiceRecord(order, finalTotal);
            String invoiceSummary = order.generateInvoiceSummary();
            String outputText = invoiceSummary
                    + "\nBase Total        : " + baseTotal
                    + "\nFinal Total       : " + finalTotal;
            this.outputArea.setText(outputText);
            System.out.println("[Process Order] Set generated invoice & totals in output area");

        } catch (NumberFormatException e) {
            this.outputArea.setText("Error: Enter valid numbers for switch count and discount.");
            System.out.println("[Exception] " + e);
        } catch (InvalidOrderException e) {
            this.outputArea.setText("Failed to generate invoice. " + e.getMessage());
            System.out.println("[Exception] " + e);
        } catch (Exception e) {
            this.outputArea.setText("An error occurred: " + e.getMessage());
            System.out.println("[Exception] " + e);
        }
    }
}
