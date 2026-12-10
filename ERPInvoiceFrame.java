import exceptions.InvalidOrderException;
import model.ClientModdingOrder;
import model.Order;
import model.ScratchBuilderOrder;
import util.FileManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;


@SuppressWarnings("GrazieInspection")
public class ERPInvoiceFrame extends JFrame {
    private final FileManager fileManager;
    private JComboBox<String> serviceTypeBox;
    private JTextField clientNameField;
    private JTextField switchCountField;
    private JComboBox<String> switchSourceBox;
    private JComboBox<String> feelVariantBox;
    private JComboBox<String> pinOptionBox;
    private JComboBox<String> heightProfileBox;
    private JComboBox<String> sprintForceBox;
    private JComboBox<String> materialBox;
    private JTextField discountField;
    private JCheckBox rushCheckBox;
    private JTextArea outputArea;
    private JButton generateButton;

    public ERPInvoiceFrame() {
        this.fileManager = new FileManager();
        this.setupUI();

        // load order histories at the start of the program
        try {
            List<String> history = this.fileManager.loadOrderHistory();
            this.outputArea.setText("--- PAST ORDERS (" + history.size() + ") ---\n");
            for (String order : history) {
                this.outputArea.append(order + "\n");
            }
        } catch (java.io.IOException ex) {
            outputArea.setText("Could not load order history.\n");
        }
    }

    public static void main(String[] args) {
        ERPInvoiceFrame frame = new ERPInvoiceFrame();
        frame.setVisible(true);
    }

    private void setupUI() {
        this.setTitle("ERP Invoice Management System");
        this.setSize(750, 500);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(243, 243, 243));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        this.setContentPane(panel);

        // layout - populating following css properties
        // grid-template-columns: 1fr 1fr;
        // gap: 5px;
        JPanel form = new JPanel(new GridLayout(1, 2, 5, 5));

        final String[] serviceTypes = { "Scratch Build", "Client Modding" },
                switchSources = { "In-House Custom", "Cherry MX", "Gateron", "Kailh" },
                feelVariants = { "Linear", "Tactile", "Clicky" },
                pinOptions = { "5-Pin", "3-Pin" },
                heightProfiles = { "Standard MX", "Low-Profile", "Long-Pole" },
                sprintForceOptions = { "45g", "55g", "62g", "67g" },
                materials = { "Nylon", "Polycarbonate", "POM" };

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

        this.rushCheckBox = new JCheckBox("Rush Order (+2000)");
        this.generateButton = new JButton("Generate Invoice");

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

        this.outputArea = new JTextArea();
        this.outputArea.setEditable(false);

        this.add(form, BorderLayout.WEST);
        rushCheckBox.setBackground(new Color(243, 243, 243));
        generateButton.setBackground(new Color(0, 103, 192));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFocusPainted(false);

        outputArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        this.add(new JScrollPane(this.outputArea), BorderLayout.CENTER);

        class EventListener implements ActionListener {
            @Override
            public void actionPerformed(ActionEvent e) {
                processOrder();
            }
        }

        this.generateButton.addActionListener(new EventListener());
    }

    private void processOrder() throws InvalidOrderException {
        final double bareboneCost = 1200;
        final int baseUnitPrice = 100;

        try {
            String client = this.clientNameField.getText().trim();
            if (client.isEmpty()) {
                throw new InvalidOrderException("Client name cannot be empty.");
            }

            int count = Integer.parseInt(this.switchCountField.getText().trim());
            double discount = Double.parseDouble(this.discountField.getText().trim());
            String source = (String) this.switchSourceBox.getSelectedItem();
            String specs = "Feel Variant: " + this.feelVariantBox.getSelectedItem() + ", "
                    + "Pin Option: " + this.pinOptionBox.getSelectedItem() + ", "
                    + "Height Profile: " + this.heightProfileBox.getSelectedItem() + ", "
                    + "Spring Force: " + this.sprintForceBox.getSelectedItem() + ", "
                    + "Material: " + this.materialBox.getSelectedItem();

            String orderId = "ORD-" + (System.currentTimeMillis() % 10000);
            Order order;

            // business logic:
            // if index 0 is selected, that means 'Scratch Build' Order.
            // And for index 1, it will be 'Client Modding' Order.
            // As we just have two types of orders, we are not bound checking for other
            // indexes.
            if (this.serviceTypeBox.getSelectedIndex() == 0) {
                order = new ScratchBuilderOrder(orderId, client, count, source, baseUnitPrice, specs, bareboneCost, true);
            } else {
                order = new ClientModdingOrder(orderId, client, count, source, baseUnitPrice, specs, true, true);
            }

            double baseTotal = order.calculateTotal();
            double finalTotal;
            if (this.rushCheckBox.isSelected()) {
                finalTotal = order.calculateTotal(discount, 2000);
            } else {
                finalTotal = order.calculateTotal(discount);
            }

            this.fileManager.saveInvoiceRecord(order, finalTotal);
            this.outputArea.setText(order.generateInvoiceSummary()
                    + "\nBase Total: " + baseTotal
                    + "\nFinal Total: " + finalTotal);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter valid numbers for count and discount.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (InvalidOrderException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Order", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e){
            JOptionPane.showMessageDialog(this, e.getMessage(), "Exception", JOptionPane.ERROR_MESSAGE);
        }
    }
}
