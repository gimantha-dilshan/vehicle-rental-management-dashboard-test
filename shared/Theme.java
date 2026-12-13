import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

// Colours, fonts and small helpers used by both apps, so they look the same
public class Theme {
    public static final Color NAVY = new Color(31, 41, 59);
    public static final Color BLUE = new Color(46, 105, 173);
    public static final Color BACKGROUND = new Color(244, 246, 249);
    public static final Color LINE = new Color(221, 226, 233);
    public static final Color TEXT = new Color(35, 44, 58);
    public static final Color MUTED = new Color(91, 101, 116);
    public static final Color GREEN = new Color(24, 118, 82);
    public static final Color AMBER = new Color(153, 92, 0);
    public static final Color RED = new Color(179, 38, 43);

    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public static void install() {
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Button.margin", new Insets(6, 14, 6, 14));
        UIManager.put("TextField.margin", new Insets(6, 8, 6, 8));
        UIManager.put("PasswordField.margin", new Insets(6, 8, 6, 8));
        UIManager.put("ComboBox.padding", new Insets(6, 8, 6, 8));
        UIManager.put("Component.accentColor", BLUE);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("Table.selectionBackground", new Color(214, 228, 244));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.selectionInactiveBackground", new Color(228, 235, 243));
        UIManager.put("TableHeader.background", Color.WHITE);
        UIManager.put("TableHeader.cellMargins", new Insets(2, 10, 2, 10));
        UIManager.put("TableHeader.foreground", MUTED);
        FlatLightLaf.setup();
    }

    // Every price in both apps is written here: Sri Lankan rupees
    public static String money(double amount) {
        return (amount < 0 ? "-Rs. " : "Rs. ") + String.format("%,.2f", Math.abs(amount));
    }

    public static JLabel label(String text, float size, boolean bold, Color color) {
        JLabel label = new JLabel(text) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                Dimension size = super.getPreferredSize();
                size.width += 3; // stops the last letter from being cut off
                return size;
            }
        };
        label.setFont(label.getFont().deriveFont(bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    public static JButton primaryButton(String text) {
        return colorButton(text, BLUE);
    }

    public static JButton dangerButton(String text) {
        return colorButton(text, RED);
    }

    private static JButton colorButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.putClientProperty("JButton.buttonType", "default");
        button.putClientProperty("FlatLaf.style", "default.background: " + hex(color)
                + "; default.foreground: #ffffff; default.hoverBackground: darken(" + hex(color) + ",6%)"
                + "; default.pressedBackground: darken(" + hex(color) + ",10%); default.borderWidth: 0");
        return button;
    }

    private static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }

    /** Same look for every table in both apps. */
    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new StatusRenderer());
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        ((JLabel) table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
    }

    /** A white panel with a thin rounded border. */
    public static JPanel card(LayoutManager layout, int padding) {
        JPanel card = new JPanel(layout);
        card.setBackground(Color.WHITE);
        card.setBorder(new FlatLineBorder(new Insets(padding, padding, padding, padding), LINE, 1, 12));
        return card;
    }

    public static Color statusColor(String status) {
        switch (status) {
            case "Available":
            case "Active":
            case "Accepted":
                return GREEN;
            case "Pending":
            case "Waiting for our call":
            case "Maintenance":
                return AMBER;
            case "Rejected":
                return RED;
            case "Rented":
                return BLUE;
            default:
                return MUTED;
        }
    }
}
