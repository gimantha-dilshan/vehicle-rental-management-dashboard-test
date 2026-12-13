import java.awt.*;
import javax.swing.*;

// Inheritance: a JDialog where the customer chooses dates and enters their details
public class BookingDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private final BookingManager manager;
    private final Vehicle vehicle;
    private final DateRangePicker calendar = new DateRangePicker(this::updatePrice);
    private final JTextField nameField = new JTextField(20);
    private final JTextField nicField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField licenseField = new JTextField(20);
    private final JLabel periodLabel = Theme.label(" ", 13f, false, Theme.MUTED);
    private final JLabel priceLabel = Theme.label(" ", 22f, true, Theme.TEXT);
    private final JTextArea errorText = new JTextArea(2, 20);
    private Rental result; // stays null if the customer cancels

    public BookingDialog(JFrame owner, BookingManager manager, Vehicle vehicle) {
        super(owner, "Rent " + vehicle.getBrand() + " " + vehicle.getModel(), true);
        this.manager = manager;
        this.vehicle = vehicle;

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(Theme.label("1. Choose your dates", 15f, true, Theme.TEXT), BorderLayout.NORTH);
        left.add(calendar, BorderLayout.CENTER);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        right.add(Theme.label("2. Enter your details", 15f, true, Theme.TEXT), c);
        addField(right, c, "Full name", nameField);
        addField(right, c, "NIC number", nicField);
        addField(right, c, "Phone number (we will call you)", phoneField);
        addField(right, c, "Driving license number", licenseField);
        c.weighty = 1;
        right.add(new JLabel(), c);

        JPanel columns = new JPanel(new GridLayout(1, 2, 32, 0));
        columns.setOpaque(false);
        columns.add(left);
        columns.add(right);

        errorText.setEditable(false);
        errorText.setFocusable(false);
        errorText.setLineWrap(true);
        errorText.setWrapStyleWord(true);
        errorText.setOpaque(false);
        errorText.setBorder(null);
        errorText.setForeground(Theme.RED);

        JPanel price = new JPanel(new GridLayout(0, 1, 0, 2));
        price.setOpaque(false);
        price.add(periodLabel);
        price.add(priceLabel);

        JButton cancel = new JButton("Cancel");
        JButton order = Theme.primaryButton("Send rental request");
        cancel.addActionListener(e -> dispose());
        order.addActionListener(e -> sendRequest());
        getRootPane().setDefaultButton(order);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(order);
        JPanel buttonHolder = new JPanel(new BorderLayout());
        buttonHolder.setOpaque(false);
        buttonHolder.add(buttons, BorderLayout.SOUTH);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(errorText, BorderLayout.NORTH);
        bottom.add(price, BorderLayout.CENTER);
        bottom.add(buttonHolder, BorderLayout.EAST);

        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 2));
        heading.setOpaque(false);
        heading.add(Theme.label(vehicle.getBrand() + " " + vehicle.getModel(), 20f, true, Theme.TEXT));
        // Polymorphism: each vehicle type describes itself. A motorbike's details are just its type.
        String details = vehicle.getDetails().equals(vehicle.getVehicleType())
                ? vehicle.getVehicleType() : vehicle.getVehicleType() + ", " + vehicle.getDetails();
        heading.add(Theme.label(details + ", " + Theme.money(vehicle.calculateRentalCost(1)) + " per day",
                13f, false, Theme.MUTED));

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        content.add(heading, BorderLayout.NORTH);
        content.add(columns, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);
        updatePrice();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void addField(JPanel panel, GridBagConstraints c, String name, JTextField field) {
        JLabel label = Theme.label(name, 13f, false, Theme.MUTED);
        label.setLabelFor(field);
        c.insets = new Insets(0, 0, 4, 0);
        panel.add(label, c);
        c.insets = new Insets(0, 0, 12, 0);
        field.setPreferredSize(new Dimension(260, 34));
        panel.add(field, c);
    }

    private void updatePrice() {
        if (calendar.getStartDate() == null) {
            periodLabel.setText("Click a start date, then a return date");
            priceLabel.setText(" ");
        } else if (calendar.getEndDate() == null) {
            periodLabel.setText("From " + calendar.getStartDate().format(Theme.DATE) + ". Now click a return date");
            priceLabel.setText(" ");
        } else {
            int days = Rental.countDays(calendar.getStartDate(), calendar.getEndDate());
            periodLabel.setText(calendar.getStartDate().format(Theme.DATE) + " to "
                    + calendar.getEndDate().format(Theme.DATE) + " (" + days + (days == 1 ? " day)" : " days)"));
            // Polymorphism: the price rule depends on the real vehicle type
            priceLabel.setText("Total " + Theme.money(vehicle.calculateRentalCost(days)));
        }
    }

    private void sendRequest() {
        errorText.setText("");
        try {
            result = manager.requestRental(vehicle, nicField.getText().trim(), nameField.getText().trim(),
                    phoneField.getText().trim(), licenseField.getText().trim(),
                    calendar.getStartDate(), calendar.getEndDate());
            dispose();
        } catch (IllegalArgumentException | StorageException ex) {
            errorText.setText(ex.getMessage());
        }
    }

    public Rental getResult() {
        return result;
    }
}
