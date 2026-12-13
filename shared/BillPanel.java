import java.awt.*;
import javax.swing.*;

// Inheritance: a JPanel that shows the bill of one rental. Used by both apps.
public class BillPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public BillPanel(Rental rental) {
        super(new BorderLayout(0, 14));
        Bill bill = rental.getBill();
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 2));
        heading.setOpaque(false);
        heading.add(Theme.label("GD Vehicle Rentals", 18f, true, Theme.TEXT));
        heading.add(Theme.label("Bill " + bill.getBillNo() + ", issued " + bill.getIssuedOn().format(Theme.DATE),
                13f, false, Theme.MUTED));
        add(heading, BorderLayout.NORTH);

        JPanel rows = new JPanel(new GridBagLayout());
        rows.setOpaque(false);
        Vehicle vehicle = rental.getVehicle();
        addRow(rows, "Customer", rental.getCustomer().getName(), false);
        addRow(rows, "Vehicle", vehicle.getBrand() + " " + vehicle.getModel(), false);
        addRow(rows, "Number plate", vehicle.getNumberPlate(), false);
        addRow(rows, "From", rental.getStartDate().format(Theme.DATE), false);
        addRow(rows, "To", rental.getEndDate().format(Theme.DATE), false);
        addLine(rows);
        addRow(rows, rental.getDays() + (rental.getDays() == 1 ? " day" : " days") + " at "
                + Theme.money(bill.getBaseCost() / rental.getDays()), Theme.money(bill.getBaseCost()), false);
        if (bill.getAdjustment() != 0) {
            addRow(rows, bill.getAdjustmentLabel(), Theme.money(bill.getAdjustment()), false);
        }
        addLine(rows);
        addRow(rows, "Total", Theme.money(bill.getTotalCost()), true);
        add(rows, BorderLayout.CENTER);
    }

    private void addRow(JPanel rows, String name, String value, boolean total) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = rows.getComponentCount();
        c.insets = new Insets(4, 0, 4, 24);
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1;
        rows.add(Theme.label(name, total ? 16f : 13f, total, total ? Theme.TEXT : Theme.MUTED), c);
        c.insets = new Insets(4, 0, 4, 0);
        c.anchor = GridBagConstraints.EAST;
        c.weightx = 0;
        c.gridx = 1;
        rows.add(Theme.label(value, total ? 16f : 13f, total, Theme.TEXT), c);
    }

    private void addLine(JPanel rows) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = rows.getComponentCount();
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        rows.add(new JSeparator(), c);
    }
}
