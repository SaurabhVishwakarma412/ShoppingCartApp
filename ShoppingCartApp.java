import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class ShoppingCartApp {

    private static double totalPrice = 0.0;
    private static JLabel totalLabel;
    private static JPanel cartItemPanel;

    
    private static HashMap<String, Double> itemMap = new HashMap<>();

    private static Stack<CartItem> cartStack = new Stack<>();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ShoppingCartApp::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Shopping Cart with Undo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1400, 900);
        frame.setLayout(new BorderLayout());

        
        JPanel itemsPanel = new JPanel(new GridLayout(0, 4, 20, 30));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        
        itemMap.put("Apple", 50.0);
        itemMap.put("Banana", 10.0);
        itemMap.put("Milk", 50.0);
        itemMap.put("Bread", 25.0);
        itemMap.put("Eggs", 70.0);
        itemMap.put("Chips", 20.0);
        itemMap.put("Juice", 40.0);
        itemMap.put("Butter", 60.0);
        itemMap.put("Cheese", 80.0);
        itemMap.put("Cookies", 45.0);
        itemMap.put("Sugar", 50.0);
        itemMap.put("Salt", 20.0);
        itemMap.put("Oil", 150.0);

        
        for (Map.Entry<String, Double> entry : itemMap.entrySet()) {
            itemsPanel.add(createItemCard(new Item(entry.getKey(), entry.getValue())));
        }

        JScrollPane itemScroll = new JScrollPane(itemsPanel);
        itemScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        itemScroll.getVerticalScrollBar().setUnitIncrement(16);
        frame.add(itemScroll, BorderLayout.CENTER);

      
        JPanel cartPanel = new JPanel();
        cartPanel.setLayout(new BoxLayout(cartPanel, BoxLayout.Y_AXIS));
        cartPanel.setPreferredSize(new Dimension(300, 900));
        cartPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel cartTitle = new JLabel("🛒 Cart");
        cartTitle.setFont(new Font("Arial", Font.BOLD, 20));
        cartTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        cartItemPanel = new JPanel();
        cartItemPanel.setLayout(new BoxLayout(cartItemPanel, BoxLayout.Y_AXIS));

        JScrollPane cartScroll = new JScrollPane(cartItemPanel);

        totalLabel = new JLabel("Total: ₹0.0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkoutButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame,
                "Total amount: ₹" + totalPrice + "\nThank you for your purchase!",
                "Checkout", JOptionPane.INFORMATION_MESSAGE);
            cartItemPanel.removeAll();
            totalPrice = 0.0;
            updateTotalLabel();
            cartStack.clear();
            cartItemPanel.revalidate();
            cartItemPanel.repaint();
        });

        JButton undoButton = new JButton("Undo Last");
        undoButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        undoButton.addActionListener(e -> {
            if (!cartStack.isEmpty()) {
                CartItem lastItem = cartStack.pop();
                cartItemPanel.remove(lastItem.panel);
                totalPrice -= lastItem.cost;
                updateTotalLabel();
                cartItemPanel.revalidate();
                cartItemPanel.repaint();
            }
        });

        cartPanel.add(cartTitle);
        cartPanel.add(Box.createVerticalStrut(10));
        cartPanel.add(cartScroll);
        cartPanel.add(Box.createVerticalStrut(10));
        cartPanel.add(totalLabel);
        cartPanel.add(Box.createVerticalStrut(10));
        cartPanel.add(undoButton);
        cartPanel.add(Box.createVerticalStrut(10));
        cartPanel.add(checkoutButton);

        frame.add(cartPanel, BorderLayout.EAST);
        frame.setVisible(true);
    }

    private static JPanel createItemCard(Item item) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(200, 200));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(new Color(250, 250, 250));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLabel = new JLabel(item.name, SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel priceLabel = new JLabel("₹" + item.price, SwingConstants.CENTER);
        priceLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        Integer[] quantities = new Integer[10];
        for (int i = 0; i < 10; i++){
            quantities[i] = i + 1;
        }
        JComboBox<Integer> qtyBox = new JComboBox<>(quantities);
        qtyBox.setMaximumSize(new Dimension(80, 25));
        qtyBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton addButton = new JButton("Add to Cart");
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        addButton.addActionListener(e -> {
            int qty = (int) qtyBox.getSelectedItem();
            double cost = item.price * qty;
            String itemText = item.name + " x" + qty + " - ₹" + cost;

            JPanel itemRow = new JPanel(new BorderLayout());
            JLabel itemLabel = new JLabel(itemText);
            JButton removeButton = new JButton("❌");
            removeButton.setMargin(new Insets(2, 5, 2, 5));

            itemRow.add(itemLabel, BorderLayout.CENTER);
            itemRow.add(removeButton, BorderLayout.EAST);
            itemRow.setMaximumSize(new Dimension(290, 30));
            cartItemPanel.add(itemRow);
            cartItemPanel.revalidate();
            cartItemPanel.repaint();

            totalPrice += cost;
            updateTotalLabel();

            cartStack.push(new CartItem(itemRow, cost));

            removeButton.addActionListener(ev -> {
                cartItemPanel.remove(itemRow);
                totalPrice -= cost;
                updateTotalLabel();
                cartItemPanel.revalidate();
                cartItemPanel.repaint();
                cartStack.removeIf(ci -> ci.panel == itemRow);
            });
        });

        card.add(Box.createVerticalGlue());
        card.add(nameLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(priceLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(qtyBox);
        card.add(Box.createVerticalStrut(12));
        card.add(addButton);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private static void updateTotalLabel() {
        totalLabel.setText("Total: ₹" + totalPrice);
    }

    static class Item {
        String name;
        double price;

        Item(String name, double price) {
            this.name = name;
            this.price = price;
        }
    }

    static class CartItem {
        JPanel panel;
        double cost;

        CartItem(JPanel panel, double cost) {
            this.panel = panel;
            this.cost = cost;
        }
    }
}
