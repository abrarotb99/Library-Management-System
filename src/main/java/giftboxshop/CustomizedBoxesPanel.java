package giftboxshop;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class CustomizedBoxesPanel extends JPanel {
    private static final Color CREAM = new Color(250, 248, 245);
    private static final Color PLUM_DARK = new Color(73, 40, 75);
    private static final Color PLUM = new Color(103, 60, 99);
    private static final Color MUTED = new Color(119, 108, 119);
    private static final Color BORDER_COLOR = new Color(225, 213, 222);
    public interface CartCallback {
        void onAddToCart(Product product, int quantity);
    }

    private CartCallback cartCallback;
    private final Map<String, JLabel> stockLabels = new HashMap<>();
    private final Map<String, JButton> addButtons = new HashMap<>();
    private final Map<String, JSpinner> spinners = new HashMap<>();
    private final Map<String, Product> productsMap = new HashMap<>();

    public CustomizedBoxesPanel(CartCallback cartCallback) {
        this.cartCallback = cartCallback;
        initUI();
    }

    public CustomizedBoxesPanel() {
        this(null);
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 15));
        setBackground(CREAM);
        setBorder(new EmptyBorder(20, 25, 25, 25));
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = new JLabel("Customized Gift Boxes");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(PLUM_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Choose custom items to build your personal gift box.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);
        add(header, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(1, 3, 20, 0));
        grid.setOpaque(false);
        Product mug = new Product("CUST_01", "Custom Mug", 25.00, 8, "mug.png");
        Product keychain = new Product("CUST_02", "Custom Keychain", 15.00, 10, "keychain.png");
        Product tshirt = new Product("CUST_03", "Custom T-Shirt", 40.00, 5, "tshirt.png");
        grid.add(createCard(mug));
        grid.add(createCard(keychain));
        grid.add(createCard(tshirt));
        add(new JScrollPane(grid), BorderLayout.CENTER);
    }

    private JPanel createCard(Product item) {
        productsMap.put(item.getId(), item);
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDER_COLOR, 1, true), new EmptyBorder(15, 15, 15, 15)));
        JLabel imgLabel = new JLabel();
        imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        imgLabel.setPreferredSize(new Dimension(100, 100));
        imgLabel.setMaximumSize(new Dimension(100, 100));
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        ImageIcon icon = null;
        String rawPath = item.getImagePath();
        String[] possibleNames = {
            "images/" + rawPath, rawPath, "src/" + rawPath
        };
        for (String p : possibleNames) {
            File f = new File(p);
            if (f.exists() && !f.isDirectory()) {
                icon = new ImageIcon(f.getAbsolutePath());
                break;
            }
        }
        if (icon != null && icon.getIconWidth() > 0) {
            Image scaled = icon.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
            imgLabel.setIcon(new ImageIcon(scaled));
        } else {
            imgLabel.setText("[ " + item.getName() + " ]");
            imgLabel.setBorder(new LineBorder(BORDER_COLOR));
            imgLabel.setForeground(MUTED);
            System.out.println("DEBUG: Looking in -> " + new File(".").getAbsolutePath());
        }
        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        nameLabel.setForeground(PLUM_DARK);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel priceLabel = new JLabel(String.format("%.2f SAR", item.getPrice()));
        priceLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        priceLabel.setForeground(PLUM);
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel stockLabel = new JLabel("Stock: " + item.getStock());
        stockLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        stockLabel.setForeground(MUTED);
        stockLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        stockLabels.put(item.getId(), stockLabel);
        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        qtyPanel.setOpaque(false);
        qtyPanel.add(new JLabel("Qty:"));
        int maxStock = Math.max(1, item.getStock());
        SpinnerNumberModel model = new SpinnerNumberModel(1, 1, maxStock, 1);
        JSpinner spinner = new JSpinner(model);
        spinners.put(item.getId(), spinner);
        qtyPanel.add(spinner);
        JButton addButton = new JButton("Add to Cart");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        addButton.setForeground(Color.WHITE);
        addButton.setBackground(PLUM);
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addButtons.put(item.getId(), addButton);
        if (item.getStock() <= 0) {
            addButton.setEnabled(false);
            spinner.setEnabled(false);
            stockLabel.setText("Out of Stock");
            stockLabel.setForeground(Color.RED);
        }
        addButton.addActionListener(e -> {
            int qty = (Integer) spinner.getValue();
            if (qty > item.getStock()) {
                JOptionPane.showMessageDialog(this, "Not enough stock!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (cartCallback == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Shopping cart is not connected.",
                    "Cart Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                cartCallback.onAddToCart(item, qty);
                JOptionPane.showMessageDialog(this, "Added " + qty + " x " + item.getName() + " to cart!");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cart Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        card.add(imgLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(nameLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(priceLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(stockLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(qtyPanel);
        card.add(Box.createVerticalStrut(10));
        card.add(addButton);
        return card;
    }

    public void updateStock(String itemId, int newStock) {
        Product p = productsMap.get(itemId);
        JLabel sLabel = stockLabels.get(itemId);
        JButton btn = addButtons.get(itemId);
        JSpinner spn = spinners.get(itemId);
        if (p != null && sLabel != null && btn != null && spn != null) {
            p.setStock(newStock);
            if (newStock <= 0) {
                sLabel.setText("Out of Stock");
                sLabel.setForeground(Color.RED);
                btn.setEnabled(false);
                spn.setEnabled(false);
            } else {
                sLabel.setText("Stock: " + newStock);
                sLabel.setForeground(MUTED);
                btn.setEnabled(true);
                spn.setEnabled(true);
                SpinnerNumberModel model = (SpinnerNumberModel) spn.getModel();
                model.setMaximum(newStock);
                if ((Integer) spn.getValue() > newStock) {
                    spn.setValue(newStock);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Customized Gift Boxes Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(850, 480);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new CustomizedBoxesPanel());
            frame.setVisible(true);
        });
    }
}
