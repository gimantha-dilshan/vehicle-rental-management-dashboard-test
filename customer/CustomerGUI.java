import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Main window of the customer app. No login: browse, rent, and check your rentals.
public class CustomerGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int REFRESH_MS = 10_000;

    private final BookingManager manager;
    private final CardLayout pages = new CardLayout();
    private final JPanel pageArea = new JPanel(pages);
    private final JToggleButton browseButton = navButton("Browse vehicles");
    private final JToggleButton rentalsButton = navButton("My rentals");

    private ArrayList<Vehicle> vehicles = new ArrayList<>();
    private HashMap<String, BufferedImage> photos = new HashMap<>();
    private final JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"All types", "Car", "Van", "Motorbike", "Cargo Vehicle"});
    private final JPanel cardGrid = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JLabel browseMessage = Theme.label("Loading vehicles...", 13f, false, Theme.MUTED);

    private final JTextField nicField = new JTextField(14);
    private final JTextField phoneField = new JTextField(12);
    private final JLabel rentalsMessage = Theme.label("Enter the NIC and phone number you used when renting.",
            13f, false, Theme.MUTED);
    private final DefaultTableModel rentalTableModel = new DefaultTableModel(
            new String[]{"Order", "Vehicle", "From", "To", "Total", "Status"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable rentalTable = new JTable(rentalTableModel);
    private final JPanel billArea = Theme.card(new BorderLayout(), 4);
    private ArrayList<Rental> myRentals = new ArrayList<>();
    private String lookupNic;
    private String lookupPhone;

    public CustomerGUI(BookingManager manager) {
        this.manager = manager;
        setTitle("GD Vehicle Rentals" + (manager.isDemo() ? " (demo data, orders are not sent)" : ""));
        setSize(1060, 700);
        setMinimumSize(new Dimension(860, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        pageArea.add(createBrowsePage(), "browse");
        pageArea.add(createRentalsPage(), "rentals");
        JPanel window = new JPanel(new BorderLayout());
        window.add(createTopBar(), BorderLayout.NORTH);
        window.add(pageArea, BorderLayout.CENTER);
        setContentPane(window);

        loadVehicles();
        // Check for an accepted order or a bill without the customer pressing anything
        new Timer(REFRESH_MS, e -> {
            if (lookupNic != null && rentalsButton.isSelected()) {
                loadMyRentals(false);
            }
        }).start();
    }

    private static JToggleButton navButton(String text) {
        JToggleButton button = new JToggleButton(text);
        button.putClientProperty("FlatLaf.style", "background: #1f293b; foreground: #d5dbe5; borderWidth: 0; "
                + "selectedBackground: #2e69ad; selectedForeground: #ffffff; hoverBackground: #2c3a52; "
                + "margin: 7,16,7,16");
        return button;
    }

    private JPanel createTopBar() {
        ButtonGroup group = new ButtonGroup();
        group.add(browseButton);
        group.add(rentalsButton);
        browseButton.setSelected(true);
        browseButton.addActionListener(e -> {
            pages.show(pageArea, "browse");
            loadVehicles();
        });
        rentalsButton.addActionListener(e -> pages.show(pageArea, "rentals"));

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.setOpaque(false);
        nav.add(browseButton);
        nav.add(rentalsButton);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.NAVY);
        bar.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        bar.add(Theme.label("GD Vehicle Rentals", 20f, true, Color.WHITE), BorderLayout.WEST);
        bar.add(nav, BorderLayout.EAST);
        return bar;
    }

    // --- BROWSE PAGE ---
    private JPanel createBrowsePage() {
        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(Theme.label("Available vehicles", 22f, true, Theme.TEXT));
        heading.add(browseMessage);

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> loadVehicles());
        typeBox.addActionListener(e -> showVehicles());
        typeBox.getAccessibleContext().setAccessibleName("Vehicle type");
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        tools.setOpaque(false);
        tools.add(typeBox);
        tools.add(refresh);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(tools, BorderLayout.EAST);

        cardGrid.setOpaque(false);
        JPanel holder = new JPanel(new BorderLayout()); // keeps the cards at their natural height
        holder.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 10));
        holder.add(cardGrid, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(holder, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int columns = Math.max(2, scroll.getWidth() / 300);
                ((GridLayout) cardGrid.getLayout()).setColumns(columns);
                showVehicles();
            }
        });

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBorder(BorderFactory.createEmptyBorder(22, 24, 16, 14));
        page.add(top, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    // SwingWorker reads the database on a second thread, so the window never freezes
    private void loadVehicles() {
        browseMessage.setForeground(Theme.MUTED);
        browseMessage.setText("Loading vehicles...");
        new SwingWorker<ArrayList<Vehicle>, Void>() {
            private HashMap<String, BufferedImage> newPhotos;

            @Override
            protected ArrayList<Vehicle> doInBackground() {
                newPhotos = manager.getPhotos();
                return manager.getAvailableVehicles();
            }

            @Override
            protected void done() {
                try {
                    vehicles = get();
                    photos = newPhotos;
                    showVehicles();
                } catch (InterruptedException | ExecutionException ex) {
                    showError(browseMessage, ex);
                }
            }
        }.execute();
    }

    private void showVehicles() {
        String type = (String) typeBox.getSelectedItem();
        cardGrid.removeAll();
        int count = 0;
        for (Vehicle vehicle : vehicles) {
            if (typeBox.getSelectedIndex() == 0 || vehicle.getVehicleType().equals(type)) {
                cardGrid.add(new VehicleCard(vehicle, photos.get(vehicle.getNumberPlate()), this::rent));
                count++;
            }
        }
        // Empty cells keep a single card from stretching over the full width
        int columns = ((GridLayout) cardGrid.getLayout()).getColumns();
        for (int i = count; i < columns; i++) {
            cardGrid.add(new JLabel());
        }
        browseMessage.setForeground(Theme.MUTED);
        browseMessage.setText(count == 0 ? "Nothing available right now. Try another type or check again later."
                : count + (count == 1 ? " vehicle" : " vehicles") + " ready to rent. Prices include all daily extras.");
        cardGrid.revalidate();
        cardGrid.repaint();
    }

    private void rent(Vehicle vehicle) {
        BookingDialog dialog = new BookingDialog(this, manager, vehicle);
        dialog.setVisible(true); // waits here until the dialog is closed
        Rental rental = dialog.getResult();
        if (rental != null) {
            nicField.setText(rental.getCustomer().getNIC());
            phoneField.setText(rental.getCustomer().getPhone());
            rentalsButton.setSelected(true);
            pages.show(pageArea, "rentals");
            loadMyRentals(true);
            JOptionPane.showMessageDialog(this, "Your request " + rental.getRentalId() + " has been sent.\n"
                    + "We will call you on " + rental.getCustomer().getPhone() + " to confirm it.\n"
                    + "Your bill will appear on this page after that.",
                    "Request sent", JOptionPane.INFORMATION_MESSAGE);
        } else {
            loadVehicles();
        }
    }

    // --- MY RENTALS PAGE ---
    private JPanel createRentalsPage() {
        JButton find = Theme.primaryButton("Find my rentals");
        find.addActionListener(e -> loadMyRentals(true));
        nicField.addActionListener(e -> loadMyRentals(true));
        phoneField.addActionListener(e -> loadMyRentals(true));
        JLabel nicLabel = Theme.label("NIC", 13f, false, Theme.TEXT);
        JLabel phoneLabel = Theme.label("Phone", 13f, false, Theme.TEXT);
        nicLabel.setLabelFor(nicField);
        phoneLabel.setLabelFor(phoneField);
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        search.setOpaque(false);
        search.add(nicLabel);
        search.add(nicField);
        search.add(Box.createHorizontalStrut(8));
        search.add(phoneLabel);
        search.add(phoneField);
        search.add(Box.createHorizontalStrut(8));
        search.add(find);

        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(Theme.label("My rentals", 22f, true, Theme.TEXT));
        heading.add(rentalsMessage);
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(search, BorderLayout.CENTER);

        Theme.styleTable(rentalTable);
        int[] widths = {50, 120, 85, 85, 115, 145};
        for (int i = 0; i < widths.length; i++) {
            rentalTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        rentalTable.getSelectionModel().addListSelectionListener(e -> showBill());

        billArea.setPreferredSize(new Dimension(330, 0));
        showBill();
        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(new JScrollPane(rentalTable), BorderLayout.CENTER);
        center.add(billArea, BorderLayout.EAST);

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        page.add(top, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private void loadMyRentals(boolean askedByCustomer) {
        if (askedByCustomer) {
            lookupNic = nicField.getText().trim();
            lookupPhone = phoneField.getText().trim();
            rentalsMessage.setForeground(Theme.MUTED);
            rentalsMessage.setText("Looking for your rentals...");
        }
        String nic = lookupNic;
        String phone = lookupPhone;
        new SwingWorker<ArrayList<Rental>, Void>() {
            @Override
            protected ArrayList<Rental> doInBackground() {
                return manager.findMyRentals(nic, phone);
            }

            @Override
            protected void done() {
                if (!nic.equals(lookupNic) || !phone.equals(lookupPhone)) {
                    return; // the customer has searched for something else since then
                }
                try {
                    showMyRentals(get());
                } catch (InterruptedException | ExecutionException ex) {
                    if (ex.getCause() instanceof IllegalArgumentException) {
                        lookupNic = null;
                        showMyRentals(new ArrayList<>());
                    }
                    showError(rentalsMessage, ex);
                }
            }
        }.execute();
    }

    private void showMyRentals(ArrayList<Rental> rentals) {
        int selected = rentalTable.getSelectedRow();
        boolean newOrder = rentals.size() != myRentals.size();
        myRentals = rentals;
        rentalTableModel.setRowCount(0);
        // Newest order first
        for (int i = rentals.size() - 1; i >= 0; i--) {
            Rental rental = rentals.get(i);
            rentalTableModel.addRow(new Object[]{rental.getRentalId(),
                    rental.getVehicle().getBrand() + " " + rental.getVehicle().getModel(),
                    rental.getStartDate().format(Theme.DATE), rental.getEndDate().format(Theme.DATE),
                    Theme.money(rental.getTotalCost()), customerStatus(rental)});
        }
        if (!rentals.isEmpty()) {
            int row = newOrder || selected < 0 ? 0 : selected;
            rentalTable.setRowSelectionInterval(row, row);
        }
        rentalsMessage.setForeground(Theme.MUTED);
        rentalsMessage.setText(rentals.isEmpty() ? "You have no rentals yet."
                : "Select a rental to see its bill. This page updates by itself.");
        showBill();
    }

    private String customerStatus(Rental rental) {
        switch (rental.getStatus()) {
            case "Pending":
                return "Waiting for our call";
            case "Active":
                return "Accepted";
            default:
                return rental.getStatus();
        }
    }

    private void showBill() {
        billArea.removeAll();
        int row = rentalTable.getSelectedRow();
        Rental rental = row < 0 || row >= myRentals.size() ? null : myRentals.get(myRentals.size() - 1 - row);
        if (rental != null && rental.getBill() != null) {
            billArea.add(new BillPanel(rental), BorderLayout.NORTH);
        } else {
            String message = "Your bill will be shown here.";
            if (rental != null) {
                message = rental.getStatus().equals("Pending") ? "No bill yet. We will call you to confirm first."
                        : "This request was not accepted.";
            }
            JLabel empty = Theme.label(message, 13f, false, Theme.MUTED);
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            billArea.add(empty, BorderLayout.CENTER);
        }
        billArea.revalidate();
        billArea.repaint();
    }

    private void showError(JLabel target, Exception ex) {
        Throwable cause = ex.getCause() == null ? ex : ex.getCause();
        target.setForeground(Theme.RED);
        target.setText(String.valueOf(cause.getMessage()).split("\n")[0]);
    }
}
