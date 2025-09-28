import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class InventoryManagementSystemGUI {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/inventory_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    private static Connection conn;
    private static JFrame frame;
    private static JPanel mainPanel;
    private static JTextField usernameField;
    private static JPasswordField passwordField;
    private static JTextArea displayArea;

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            initializeGUI();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void initializeGUI() {
        frame = new JFrame("Inventory Management System");
        frame.setSize(700, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        mainPanel = new JPanel();
        mainPanel.setLayout(new CardLayout());

        // Login Screen
        JPanel loginPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JLabel usernameLabel = new JLabel("Username:");
        JLabel passwordLabel = new JLabel("Password:");
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> authenticateUser());

        loginPanel.add(usernameLabel);
        loginPanel.add(usernameField);
        loginPanel.add(passwordLabel);
        loginPanel.add(passwordField);
        loginPanel.add(new JLabel());
        loginPanel.add(loginButton);

        // Menu Screen
        JPanel menuPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        JButton addItemButton = new JButton("Add Item");
        JButton updateItemButton = new JButton("Update Item");
        JButton deleteItemButton = new JButton("Delete Item");
        JButton viewItemsButton = new JButton("View Items");
        JButton searchItemButton = new JButton("Search Item");
        JButton addSupplierButton = new JButton("Add Supplier");
        JButton viewSuppliersButton = new JButton("View Suppliers"); // NEW BUTTON
        JButton recordPurchaseButton = new JButton("Record Purchase");
        JButton recordSaleButton = new JButton("Record Sale");
        JButton salesReportButton = new JButton("Sales Report");
        JButton logoutButton = new JButton("Logout");

        // Add action listeners
        addItemButton.addActionListener(e -> addItem());
        updateItemButton.addActionListener(e -> updateItem());
        deleteItemButton.addActionListener(e -> deleteItem());
        viewItemsButton.addActionListener(e -> viewItems());
        searchItemButton.addActionListener(e -> searchItem());
        addSupplierButton.addActionListener(e -> addSupplier());
        viewSuppliersButton.addActionListener(e -> viewSuppliers()); // NEW LISTENER
        recordPurchaseButton.addActionListener(e -> recordPurchase());
        recordSaleButton.addActionListener(e -> recordSale());
        salesReportButton.addActionListener(e -> salesReport());
        logoutButton.addActionListener(e -> logout());

        // Add buttons to panel
        menuPanel.add(addItemButton);
        menuPanel.add(updateItemButton);
        menuPanel.add(deleteItemButton);
        menuPanel.add(viewItemsButton);
        menuPanel.add(searchItemButton);
        menuPanel.add(addSupplierButton);
        menuPanel.add(viewSuppliersButton); // ADDING NEW BUTTON
        menuPanel.add(recordPurchaseButton);
        menuPanel.add(recordSaleButton);
        menuPanel.add(salesReportButton);
        menuPanel.add(new JLabel());
        menuPanel.add(logoutButton);

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setPreferredSize(new Dimension(700, 200));

        mainPanel.add(loginPanel, "Login");
        mainPanel.add(menuPanel, "Menu");

        frame.add(mainPanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private static void authenticateUser() {
        String username = usernameField.getText();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);

        try {
            if (authenticateUserInDB(username, password)) {
                ((CardLayout) mainPanel.getLayout()).show(mainPanel, "Menu");
                displayArea.setText("Login successful.\n");
            } else {
                displayArea.setText("Invalid username or password.\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error during authentication.\n");
        }
    }

    private static boolean authenticateUserInDB(String username, String password) throws SQLException {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void addItem() {
        String name = JOptionPane.showInputDialog("Enter item name:");
        int qty = Integer.parseInt(JOptionPane.showInputDialog("Enter quantity:"));
        double price = Double.parseDouble(JOptionPane.showInputDialog("Enter price:"));

        String query = "INSERT INTO items (name, quantity, price) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            stmt.setInt(2, qty);
            stmt.setDouble(3, price);
            stmt.executeUpdate();
            displayArea.setText("Item added successfully.\n");
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error adding item.\n");
        }
    }

    private static void updateItem() {
        int id = Integer.parseInt(JOptionPane.showInputDialog("Enter item ID to update:"));
        String name = JOptionPane.showInputDialog("Enter new name:");
        int qty = Integer.parseInt(JOptionPane.showInputDialog("Enter new quantity:"));
        double price = Double.parseDouble(JOptionPane.showInputDialog("Enter new price:"));

        String query = "UPDATE items SET name = ?, quantity = ?, price = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            stmt.setInt(2, qty);
            stmt.setDouble(3, price);
            stmt.setInt(4, id);
            int rows = stmt.executeUpdate();
            displayArea.setText(rows > 0 ? "Item updated." : "Item not found.\n");
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error updating item.\n");
        }
    }

    private static void deleteItem() {
        int id = Integer.parseInt(JOptionPane.showInputDialog("Enter item ID to delete:"));
        String query = "DELETE FROM items WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            displayArea.setText(rows > 0 ? "Item deleted." : "Item not found.\n");
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error deleting item.\n");
        }
    }

    private static void viewItems() {
        String query = "SELECT * FROM items";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            StringBuilder sb = new StringBuilder("Items:\n");
            while (rs.next()) {
                sb.append(String.format("ID: %d, Name: %s, Quantity: %d, Price: %.2f%n",
                        rs.getInt("id"), rs.getString("name"),
                        rs.getInt("quantity"), rs.getDouble("price")));
            }
            displayArea.setText(sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error viewing items.\n");
        }
    }

    private static void searchItem() {
        String name = JOptionPane.showInputDialog("Enter item name to search:");
        String query = "SELECT * FROM items WHERE name LIKE ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, "%" + name + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                StringBuilder sb = new StringBuilder("Search Results:\n");
                while (rs.next()) {
                    sb.append(String.format("ID: %d, Name: %s, Quantity: %d, Price: %.2f%n",
                            rs.getInt("id"), rs.getString("name"),
                            rs.getInt("quantity"), rs.getDouble("price")));
                }
                displayArea.setText(sb.toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error searching item.\n");
        }
    }

    private static void addSupplier() {
        String name = JOptionPane.showInputDialog("Enter supplier name:");
        String contact = JOptionPane.showInputDialog("Enter contact info:");
        String query = "INSERT INTO suppliers (name, contact) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, name);
            stmt.setString(2, contact);
            stmt.executeUpdate();
            displayArea.setText("Supplier added successfully.\n");
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error adding supplier.\n");
        }
    }

    private static void viewSuppliers() {
        String query = "SELECT * FROM suppliers";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            StringBuilder sb = new StringBuilder("Suppliers:\n");
            while (rs.next()) {
                sb.append(String.format("ID: %d, Name: %s, Contact: %s%n",
                        rs.getInt("id"), rs.getString("name"), rs.getString("contact")));
            }
            displayArea.setText(sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error viewing suppliers.\n");
        }
    }

    private static void recordPurchase() {
        int itemId = Integer.parseInt(JOptionPane.showInputDialog("Enter item ID:"));
        int qty = Integer.parseInt(JOptionPane.showInputDialog("Enter quantity purchased:"));
        String query = "INSERT INTO purchases (item_id, quantity, purchase_date) VALUES (?, ?, CURRENT_DATE)";
        String update = "UPDATE items SET quantity = quantity + ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query);
             PreparedStatement stmt2 = conn.prepareStatement(update)) {
            stmt.setInt(1, itemId);
            stmt.setInt(2, qty);
            stmt.executeUpdate();

            stmt2.setInt(1, qty);
            stmt2.setInt(2, itemId);
            stmt2.executeUpdate();
            displayArea.setText("Purchase recorded and stock updated.\n");
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error recording purchase.\n");
        }
    }

    private static void recordSale() {
        int itemId = Integer.parseInt(JOptionPane.showInputDialog("Enter item ID:"));
        int qty = Integer.parseInt(JOptionPane.showInputDialog("Enter quantity sold:"));

        String check = "SELECT quantity FROM items WHERE id = ?";
        String insert = "INSERT INTO sales (item_id, quantity, sale_date) VALUES (?, ?, CURRENT_DATE)";
        String update = "UPDATE items SET quantity = quantity - ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(check);
             PreparedStatement insertStmt = conn.prepareStatement(insert);
             PreparedStatement updateStmt = conn.prepareStatement(update)) {

            stmt.setInt(1, itemId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int available = rs.getInt("quantity");
                if (available >= qty) {
                    insertStmt.setInt(1, itemId);
                    insertStmt.setInt(2, qty);
                    insertStmt.executeUpdate();

                    updateStmt.setInt(1, qty);
                    updateStmt.setInt(2, itemId);
                    updateStmt.executeUpdate();

                    displayArea.setText("Sale recorded and stock updated.\n");
                } else {
                    displayArea.setText("Not enough stock available.\n");
                }
            } else {
                displayArea.setText("Item not found.\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error recording sale.\n");
        }
    }

    private static void salesReport() {
        String query = "SELECT s.id, i.name, s.quantity, s.sale_date FROM sales s JOIN items i ON s.item_id = i.id ORDER BY s.sale_date DESC";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            StringBuilder sb = new StringBuilder("Sales Report:\n");
            while (rs.next()) {
                sb.append(String.format("ID: %d, Name: %s, Quantity: %d, Date: %s%n",
                        rs.getInt("id"), rs.getString("name"), rs.getInt("quantity"), rs.getDate("sale_date")));
            }
            displayArea.setText(sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            displayArea.setText("Error generating sales report.\n");
        }
    }

    private static void logout() {
        ((CardLayout) mainPanel.getLayout()).show(mainPanel, "Login");
        displayArea.setText("Logged out successfully.\n");
    }
}


