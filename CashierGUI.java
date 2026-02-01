import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class CashierGUI {

    private JFrame frame;
    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private JTextField customerField, searchField;
    private ArrayList<CartItem> cart;

    private Item[] grocery = {
            new Item("Rice", 220),
            new Item("Wheat Flour", 190),
            new Item("Sugar", 250),
            new Item("Dhal", 230),
            new Item("Salt" , 200),
            new Item("Cilly Powder", 210)
    };
    private Item[] dairy = {
            new Item("Milk", 480),
            new Item("Butter", 550),
            new Item("Cheese", 600),
            new Item("Yoghurt",80),
            new Item("Curd", 300)
    };
    private Item[] snacks = {
            new Item("Bread", 90),
            new Item("Cookies", 200),
            new Item("Chips", 150),
            new Item("Jambo Peanut", 150),
            new Item("Mixtuer", 130),
            new Item("Candy", 170)
    };
    private Item[] drinks = {
            new Item("Tea", 50),
            new Item("Coffee", 120),
            new Item("Juice", 180),
            new Item("Water Bottle", 60),
    };

    public CashierGUI() {
        cart = new ArrayList<>();
        frame = new JFrame("Cashier Billing System");
        frame.setSize(1000, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());


        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(new Color(255, 230, 230));

        topPanel.add(new JLabel("Customer Name:"));
        customerField = new JTextField(15);
        topPanel.add(customerField);

        topPanel.add(new JLabel("Search Item:"));
        searchField = new JTextField(15);
        topPanel.add(searchField);

        JButton searchButton = new JButton("Search");
        searchButton.setBackground(new Color(255, 180, 180));
        searchButton.setFont(new Font("Arial", Font.BOLD, 12));
        searchButton.addActionListener(e -> searchItem());
        topPanel.add(searchButton);

        frame.add(topPanel, BorderLayout.NORTH);

        // Tabs for categories
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Grocery", createItemPanel(grocery, new Color(255, 200, 200)));
        tabs.add("Dairy", createItemPanel(dairy, new Color(200, 255, 200)));
        tabs.add("Snacks", createItemPanel(snacks, new Color(200, 200, 255)));
        tabs.add("Drinks", createItemPanel(drinks, new Color(255, 255, 180)));

        frame.add(tabs, BorderLayout.WEST);

        // Table for cart
        String[] columns = {"Item", "Quantity", "Price"};
        tableModel = new DefaultTableModel(columns, 0);
        cartTable = new JTable(tableModel);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 14));
        cartTable.setRowHeight(30);
        cartTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        JScrollPane scrollPane = new JScrollPane(cartTable);
        frame.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.setBackground(new Color(255, 230, 230));

        totalLabel = new JLabel("Total: Rs.0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(totalLabel);

        JButton removeButton = new JButton("Remove Selected");
        removeButton.setBackground(new Color(255, 150, 150));
        removeButton.addActionListener(e -> removeSelectedItem());
        bottomPanel.add(removeButton);

        JButton billButton = new JButton("Generate Bill");
        billButton.setBackground(new Color(255, 100, 100));
        billButton.addActionListener(e -> generateBill());
        bottomPanel.add(billButton);

        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    private JPanel createItemPanel(Item[] items, Color bgColor) {
        int rows = (int) Math.ceil(items.length / 2.0);
        JPanel panel = new JPanel(new GridLayout(rows, 2, 5, 5));
        panel.setBackground(bgColor);

        for (Item item : items) {
            JButton btn = new JButton(item.getName() + " - Rs." + item.getPrice());
            btn.setBackground(new Color(255, 255, 255));
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.addActionListener(e -> addItemToCart(item));
            panel.add(btn);
        }
        return panel;
    }

    private void addItemToCart(Item item) {
        String qtyStr = JOptionPane.showInputDialog(frame, "Enter quantity for " + item.getName() + ":");
        if (qtyStr != null && !qtyStr.isEmpty()) {
            int qty = Integer.parseInt(qtyStr);
            CartItem cartItem = new CartItem(item, qty);
            cart.add(cartItem);
            updateTable();
        }
    }

    private void removeSelectedItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow >= 0) {
            cart.remove(selectedRow);
            updateTable();
        } else {
            JOptionPane.showMessageDialog(frame, "Please select an item to remove.");
        }
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        int total = 0;
        for (CartItem c : cart) {
            tableModel.addRow(new Object[]{c.getItem().getName(), c.getQuantity(), c.getItemTotal()});
            total += c.getItemTotal();
        }
        totalLabel.setText("Total: Rs." + total);
    }

    private void generateBill() {
        String customer = customerField.getText().trim();
        if (customer.isEmpty()) customer = "Unknown";

        int total = 0;
        StringBuilder receipt = new StringBuilder();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String dateTime = sdf.format(new Date());

        receipt.append("===== BILL =====\n");
        receipt.append("Customer: ").append(customer).append("\n");
        receipt.append("Date: ").append(dateTime).append("\n\n");

        for (CartItem c : cart) {
            receipt.append(c.getDetails()).append("\n");
            total += c.getItemTotal();
        }

        double discount = 0;
        if (total > 500) discount = total * 0.05;

        double tax = total * 0.12;
        double finalAmount = total - discount + tax;

        receipt.append("\nDiscount: Rs.").append((int)discount).append("\n");
        receipt.append("Tax: Rs.").append((int)tax).append("\n");
        receipt.append("-------------------\n");
        receipt.append("Total Amount: Rs.").append((int)finalAmount).append("\n");

        JTextArea textArea = new JTextArea(receipt.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setEditable(false);
        JOptionPane.showMessageDialog(frame, new JScrollPane(textArea), "Final Bill", JOptionPane.INFORMATION_MESSAGE);

        try (FileWriter fw = new FileWriter("receipt_" + customer + ".txt")) {
            fw.write(receipt.toString());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Error saving receipt!");
        }

        cart.clear();
        updateTable();
        customerField.setText("");
        searchField.setText("");
    }

    
    private void searchItem() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Enter item name to search!");
            return;
        }

        ArrayList<Item> allItems = new ArrayList<>();
        for (Item i : grocery) allItems.add(i);
        for (Item i : dairy) allItems.add(i);
        for (Item i : snacks) allItems.add(i);
        for (Item i : drinks) allItems.add(i);

        ArrayList<Item> results = new ArrayList<>();
        for (Item i : allItems) {
            if (i.getName().toLowerCase().contains(query)) {
                results.add(i);
            }
        }

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No items found matching: " + query);
        } else {
            // Let user select item to add
            String[] names = results.stream()
                    .map(i -> i.getName() + " - Rs." + i.getPrice())
                    .toArray(String[]::new);
            JList<String> itemList = new JList<>(names);
            int option = JOptionPane.showConfirmDialog(frame, new JScrollPane(itemList),
                    "Select Item to Add", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                int selectedIndex = itemList.getSelectedIndex();
                if (selectedIndex >= 0) {
                    addItemToCart(results.get(selectedIndex));
                }
            }
        }
    }

    public static void main(String[] args) {
        new CashierGUI();
    }
}
