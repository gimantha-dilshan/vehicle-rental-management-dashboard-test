import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.ExecutionException;

public class RentalGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final int REFRESH_MS = 10_000;
    private final RentalManager manager;
    private final CardLayout pages = new CardLayout();
    private final JPanel pageArea = new JPanel(pages);
    private final ButtonGroup navGroup = new ButtonGroup();
    private JToggleButton requestsButton;
    private final JLabel connectionLabel = Theme.label(" ", 12f, false, new Color(190, 198, 210));
    // Photo of the selected vehicle, below the vehicle table
    private final VehiclePhoto vehiclePhoto = new VehiclePhoto(null, "Car");
    private final JLabel photoTitle = Theme.label(" ", 17f, true, Theme.TEXT);
    private final JLabel photoDetails = Theme.label(" ", 13f, false, Theme.MUTED);
    private final JLabel photoMessage = Theme.label(" ", 13f, false, Theme.MUTED);
    private String shownPlate; // vehicle whose photo is on the screen
    private File photoFolder; // last folder used for photos
    private final Timer refreshTimer = new Timer(REFRESH_MS, e -> refreshInBackground());
    private SwingWorker<RentalManager.RentalData, Void> refreshWorker;

    private DefaultTableModel requestTableModel;
    private JTable requestTable;
    private DefaultTableModel vehicleTableModel;
    private JTable vehicleTable;
    private DefaultTableModel customerTableModel;
    private JTable customerTable;
    private DefaultTableModel rentalTableModel;
    private JTable rentalTable;
    private DefaultTableModel recentRentalTableModel;
    private JLabel totalVehiclesValue;
    private JLabel availableVehiclesValue;
    private JLabel pendingRequestsValue;
    private JLabel maintenanceVehiclesValue;
    private JLabel activeRentalsValue;
    private JLabel totalIncomeValue;

    public RentalGUI(RentalManager manager) {
        this.manager = manager;

        setTitle("Vehicle Rental Management System"
                + (manager.isDemo() ? " (demo data, nothing is saved)" : ""));
        setSize(1180, 720);
        setMinimumSize(new Dimension(980, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 6));
        nav.setOpaque(false);
        addPage(nav, "Dashboard", createDashboardPanel());
        requestsButton = addPage(nav, "Requests", createRequestsPanel());
        addPage(nav, "Vehicles", createVehiclesPanel());
        addPage(nav, "Customers", createCustomersPanel());
        addPage(nav, "Rentals", createRentalsPanel());
        navGroup.getElements().nextElement().setSelected(true);

        JPanel window = new JPanel(new BorderLayout());
        window.add(createSidebar(nav), BorderLayout.WEST);
        window.add(pageArea, BorderLayout.CENTER);
        setContentPane(window);
        refreshAll();
        refreshTimer.start();
    }

    private JToggleButton addPage(JPanel nav, String name, JPanel page) {
        pageArea.add(page, name);
        JToggleButton button = new JToggleButton(name);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.putClientProperty("FlatLaf.style", "background: #1f293b; foreground: #d5dbe5; borderWidth: 0; "
                + "selectedBackground: #2e69ad; selectedForeground: #ffffff; hoverBackground: #2c3a52; "
                + "margin: 9,14,9,14");
        button.addActionListener(e -> pages.show(pageArea, name));
        navGroup.add(button);
        nav.add(button);
        return button;
    }

    private JPanel createSidebar(JPanel nav) {
        JPanel title = new JPanel(new GridLayout(0, 1));
        title.setOpaque(false);
        title.setBorder(BorderFactory.createEmptyBorder(0, 6, 22, 0));
        title.add(Theme.label("GD Vehicle Rentals", 17f, true, Color.WHITE));
        title.add(Theme.label("Admin", 13f, false, new Color(190, 198, 210)));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(nav, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logoutAction());
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(connectionLabel, BorderLayout.NORTH);
        bottom.add(logoutButton, BorderLayout.SOUTH);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    // Looks for new orders on a second thread, so the window never freezes
    private void refreshInBackground() {
        if (refreshWorker != null && !refreshWorker.isDone()) {
            return;
        }
        refreshWorker = new SwingWorker<RentalManager.RentalData, Void>() {
            @Override
            protected RentalManager.RentalData doInBackground() {
                return manager.loadLatest();
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return; // the admin changed something meanwhile, so this copy is old
                }
                try {
                    manager.useData(get());
                    refreshAll();
                } catch (InterruptedException | ExecutionException ex) {
                    connectionLabel.setText("Offline, trying again...");
                }
            }
        };
        refreshWorker.execute();
    }

    // Every button goes through here, so a database problem is always shown to the user
    private void runAction(Runnable action) {
        try {
            action.run();
        } catch (StorageException ex) {
            showValidationError(ex.getMessage());
        }
    }

    // A white page with a heading, a row of buttons and a table
    private JPanel createTablePage(String title, JTable table, JButton... buttons) {
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.setOpaque(false);
        buttonRow.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, 0));
        for (JButton button : buttons) {
            buttonRow.add(button);
        }
        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(Theme.label(title, 22f, true, Theme.TEXT), BorderLayout.NORTH);
        top.add(buttonRow, BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void logoutAction() {
        int choice = JOptionPane.showConfirmDialog(this, "Log out and return to the login screen?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            refreshTimer.stop();
            new LoginGUI(manager).setVisible(true);
            dispose();
        }
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 22));
        panel.setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));

        JLabel heading = Theme.label("Rental overview", 22f, true, Theme.TEXT);
        JLabel subtitle = Theme.label("New orders appear here by themselves every few seconds.",
                13f, false, Theme.MUTED);
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(heading, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        JPanel cards = new JPanel(new GridLayout(2, 3, 12, 12));
        cards.setOpaque(false);
        pendingRequestsValue = addSummaryCard(cards, "Requests waiting");
        activeRentalsValue = addSummaryCard(cards, "Active rentals");
        totalIncomeValue = addSummaryCard(cards, "Total income");
        availableVehiclesValue = addSummaryCard(cards, "Available vehicles");
        maintenanceVehiclesValue = addSummaryCard(cards, "Under maintenance");
        totalVehiclesValue = addSummaryCard(cards, "Total vehicles");
        pendingRequestsValue.setForeground(Theme.AMBER);
        totalIncomeValue.setForeground(Theme.GREEN);

        recentRentalTableModel = new DefaultTableModel(
                new String[]{"Rental ID", "Vehicle", "Customer", "From", "To", "Days", "Total Cost (Rs.)", "Status"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable recentRentalsTable = new JTable(recentRentalTableModel);
        styleTable(recentRentalsTable);
        JPanel recentPanel = new JPanel(new BorderLayout(0, 8));
        recentPanel.setOpaque(false);
        JLabel recentHeading = Theme.label("Recent rentals", 16f, true, Theme.TEXT);
        recentPanel.add(recentHeading, BorderLayout.NORTH);
        recentPanel.add(new JScrollPane(recentRentalsTable), BorderLayout.CENTER);

        JPanel summary = new JPanel(new BorderLayout(0, 18));
        summary.setOpaque(false);
        summary.add(header, BorderLayout.NORTH);
        summary.add(cards, BorderLayout.CENTER);

        panel.add(summary, BorderLayout.NORTH);
        panel.add(recentPanel, BorderLayout.CENTER);
        return panel;
    }

    private JLabel addSummaryCard(JPanel cards, String title) {
        JPanel card = Theme.card(new BorderLayout(0, 6), 14);
        JLabel titleLabel = Theme.label(title, 13f, false, Theme.MUTED);
        JLabel valueLabel = Theme.label("0", 24f, true, Theme.TEXT);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        cards.add(card);
        return valueLabel;
    }

    private JPanel createVehiclesPanel() {
        vehicleTableModel = new DefaultTableModel(
            new String[]{"Number Plate", "Type", "Brand", "Model", "Rate (Rs.)", "Mileage (km)",
                "Engine (cc)", "Year", "Seats", "Cargo (kg)", "AC", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehicleTable = new JTable(vehicleTableModel);
        styleTable(vehicleTable);
        int[] widths = {110, 100, 75, 75, 85, 95, 85, 55, 50, 80, 45, 95}; // all 12 columns fit without scrolling
        for (int i = 0; i < widths.length; i++) {
            vehicleTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JButton addBtn = Theme.primaryButton("Add Vehicle");
        JButton updateBtn = new JButton("Update Rate");
        JButton updateMileageBtn = new JButton("Update Mileage");
        JButton photoBtn = new JButton("Change Photo");
        JButton maintenanceBtn = new JButton("Mark / Clear Maintenance");
        JButton deleteBtn = Theme.dangerButton("Delete Selected");
        addBtn.addActionListener(e -> runAction(this::showAddVehicleForm));
        updateBtn.addActionListener(e -> runAction(this::updateVehicleAction));
        updateMileageBtn.addActionListener(e -> runAction(this::updateVehicleMileageAction));
        photoBtn.addActionListener(e -> runAction(this::changePhotoAction));
        maintenanceBtn.addActionListener(e -> runAction(this::toggleVehicleMaintenanceAction));
        deleteBtn.addActionListener(e -> runAction(this::deleteVehicleAction));

        // During a refresh the selection is empty for a moment, so only react to a real selection
        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && vehicleTable.getSelectedRow() >= 0) {
                showSelectedVehicle();
            }
        });
        JPanel page = createTablePage("Vehicles", vehicleTable, addBtn, updateBtn, updateMileageBtn, photoBtn,
                maintenanceBtn, deleteBtn);
        page.add(createPhotoPanel(), BorderLayout.SOUTH);
        return page;
    }

    private JPanel createPhotoPanel() {
        JPanel text = new JPanel(new GridLayout(0, 1, 0, 6));
        text.setOpaque(false);
        text.add(photoTitle);
        text.add(photoDetails);
        text.add(photoMessage);
        JPanel textHolder = new JPanel(new BorderLayout()); // keeps the text at the top
        textHolder.setOpaque(false);
        textHolder.add(text, BorderLayout.NORTH);

        vehiclePhoto.setPreferredSize(new Dimension(300, 180));
        JPanel panel = Theme.card(new BorderLayout(20, 0), 14);
        panel.add(vehiclePhoto, BorderLayout.WEST);
        panel.add(textHolder, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(0, 210));
        return panel;
    }

    private void showSelectedVehicle() {
        String numberPlate = selectedId(vehicleTable);
        Vehicle vehicle = numberPlate == null ? null : manager.searchVehicle(numberPlate);
        vehiclePhoto.setVisible(vehicle != null);
        if (vehicle == null) {
            shownPlate = null;
            photoTitle.setText("Select a vehicle to see its photo");
            photoDetails.setText(" ");
            photoMessage.setText(" ");
            return;
        }
        photoTitle.setText(vehicle.getBrand() + " " + vehicle.getModel());
        photoDetails.setText(vehicle.getNumberPlate() + ", " + vehicle.getVehicleType());
        vehiclePhoto.setVehicleType(vehicle.getVehicleType());
        if (!numberPlate.equals(shownPlate)) {
            loadVehiclePhoto(numberPlate);
        }
    }

    // Reads the photo on a second thread, so the window never freezes
    private void loadVehiclePhoto(String numberPlate) {
        shownPlate = numberPlate;
        vehiclePhoto.setPhoto(null);
        photoMessage.setText("Loading photo...");
        new SwingWorker<BufferedImage, Void>() {
            @Override
            protected BufferedImage doInBackground() {
                return manager.getVehiclePhoto(numberPlate);
            }

            @Override
            protected void done() {
                if (!numberPlate.equals(shownPlate)) {
                    return; // another vehicle was selected meanwhile
                }
                try {
                    BufferedImage photo = get();
                    vehiclePhoto.setPhoto(photo);
                    photoMessage.setText(photo == null ? "No photo yet. Press Change Photo to add one." : " ");
                } catch (InterruptedException | ExecutionException ex) {
                    shownPlate = null; // try again at the next refresh
                    photoMessage.setText("The photo could not be loaded.");
                }
            }
        }.execute();
    }

    private JPanel createCustomersPanel() {
        customerTableModel = new DefaultTableModel(
            new String[]{"NIC", "Name", "Phone", "License No"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        customerTable = new JTable(customerTableModel);
        styleTable(customerTable);

        JButton addBtn = Theme.primaryButton("Add Customer");
        JButton updateBtn = new JButton("Update Phone");
        JButton deleteBtn = Theme.dangerButton("Delete Selected");
        addBtn.addActionListener(e -> runAction(this::showAddCustomerForm));
        updateBtn.addActionListener(e -> runAction(this::updateCustomerAction));
        deleteBtn.addActionListener(e -> runAction(this::deleteCustomerAction));

        return createTablePage("Customers", customerTable, addBtn, updateBtn, deleteBtn);
    }

    private JPanel createRentalsPanel() {
        rentalTableModel = new DefaultTableModel(
                new String[]{"Rental ID", "Vehicle", "Customer", "From", "To", "Days", "Total Cost (Rs.)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rentalTable = new JTable(rentalTableModel);
        styleTable(rentalTable);

        JButton addBtn = Theme.primaryButton("Add Rental");
        JButton returnBtn = new JButton("Return Selected");
        addBtn.addActionListener(e -> runAction(this::showAddRentalForm));
        returnBtn.addActionListener(e -> runAction(this::returnVehicleAction));

        JButton billBtn = new JButton("View Bill");
        billBtn.addActionListener(e -> viewBillAction());
        return createTablePage("Rentals", rentalTable, addBtn, returnBtn, billBtn);
    }

    private JPanel createRequestsPanel() {
        requestTableModel = new DefaultTableModel(
                new String[]{"Rental ID", "Customer", "Phone", "Vehicle", "From", "To", "Days", "Total Cost (Rs.)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestTable = new JTable(requestTableModel);
        styleTable(requestTable);

        JButton acceptBtn = Theme.primaryButton("Accept & Issue Bill");
        JButton rejectBtn = Theme.dangerButton("Reject");
        acceptBtn.addActionListener(e -> runAction(this::acceptRequestAction));
        rejectBtn.addActionListener(e -> runAction(this::rejectRequestAction));
        return createTablePage("Rental requests", requestTable, acceptBtn, rejectBtn);
    }

    private void acceptRequestAction() {
        Rental request = selectedRental(requestTable);
        if (request == null) {
            showValidationError("Select a request first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Call " + request.getCustomer().getName() + " on " + request.getCustomer().getPhone() + " first.\n\n"
                + describe(request) + "\n\nHas the customer confirmed? Accepting will issue the bill.",
                "Accept " + request.getRentalId(), JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        Rental accepted = manager.acceptRental(request.getRentalId());
        refreshAll();
        if (accepted == null) {
            showValidationError("This request cannot be accepted. The vehicle is rented or in maintenance,\n"
                    + "or the request has already been answered.");
        } else {
            showBill(accepted);
        }
    }

    private void rejectRequestAction() {
        Rental request = selectedRental(requestTable);
        if (request == null) {
            showValidationError("Select a request first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Reject this request?\n\n" + describe(request),
                "Reject " + request.getRentalId(), JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            boolean rejected = manager.rejectRental(request.getRentalId());
            refreshAll();
            if (!rejected) {
                showValidationError("This request has already been answered.");
            }
        }
    }

    private String describe(Rental rental) {
        return rental.getVehicle().getBrand() + " " + rental.getVehicle().getModel() + " ("
                + rental.getVehicle().getNumberPlate() + ")\n" + rental.getStartDate().format(Theme.DATE) + " to "
                + rental.getEndDate().format(Theme.DATE) + ", total " + Theme.money(rental.getTotalCost());
    }

    private void viewBillAction() {
        Rental rental = selectedRental(rentalTable);
        if (rental == null) {
            showValidationError("Select a rental row first.");
        } else if (rental.getBill() == null) {
            showValidationError("This rental has no bill, because it has not been accepted.");
        } else {
            showBill(rental);
        }
    }

    private void showBill(Rental rental) {
        JOptionPane.showMessageDialog(this, new BillPanel(rental), "Bill " + rental.getBill().getBillNo(),
                JOptionPane.PLAIN_MESSAGE);
    }

    private Rental selectedRental(JTable table) {
        String id = selectedId(table);
        return id == null ? null : manager.searchRental(id);
    }

    // The first column of every table is the ID
    private String selectedId(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? null : (String) table.getModel().getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void selectId(JTable table, String id) {
        for (int row = 0; id != null && row < table.getRowCount(); row++) {
            if (id.equals(table.getModel().getValueAt(table.convertRowIndexToModel(row), 0))) {
                table.setRowSelectionInterval(row, row);
                return;
            }
        }
    }

    private void showAddVehicleForm() {
        JTextField plateField = new JTextField(16);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Car", "Van", "Motorbike", "Cargo Vehicle"});
        JTextField brandField = new JTextField(16);
        JTextField modelField = new JTextField(16);
        JTextField rateField = new JTextField(16);
        JTextField mileageField = new JTextField(16);
        JTextField engineCapacityField = new JTextField(16);
        JTextField yearField = new JTextField(16);
        JTextField seatsField = new JTextField(16);
        JTextField cargoCapacityField = new JTextField(16);
        JCheckBox acCheck = new JCheckBox("Has air conditioning", true);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        form.add(new JLabel("Number plate:"));
        form.add(plateField);
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("Brand:"));
        form.add(brandField);
        form.add(new JLabel("Model:"));
        form.add(modelField);
        form.add(new JLabel("Daily rate (Rs.):"));
        form.add(rateField);
        form.add(new JLabel("Mileage (km):"));
        form.add(mileageField);
        form.add(new JLabel("Engine capacity (cc):"));
        form.add(engineCapacityField);
        form.add(new JLabel("Manufactured year:"));
        form.add(yearField);
        form.add(new JLabel("Seating capacity:"));
        form.add(seatsField);
        form.add(new JLabel("Cargo capacity (kg):"));
        form.add(cargoCapacityField);
        form.add(new JLabel("Air conditioning:"));
        form.add(acCheck);

        // The photo is optional. It sits next to the form with a preview.
        byte[][] photo = new byte[1][]; // an array, so the button below can change it
        VehiclePhoto preview = new VehiclePhoto(null, (String) typeBox.getSelectedItem());
        JButton photoBtn = new JButton("Choose photo...");
        photoBtn.addActionListener(e -> {
            byte[] chosen = choosePhoto();
            if (chosen != null) {
                photo[0] = chosen;
                preview.setPhoto(PhotoFile.read(chosen));
            }
        });
        JPanel photoPanel = new JPanel(new BorderLayout(0, 8));
        photoPanel.add(Theme.label("Photo (optional)", 13f, false, Theme.MUTED), BorderLayout.NORTH);
        photoPanel.add(preview, BorderLayout.CENTER);
        photoPanel.add(photoBtn, BorderLayout.SOUTH);
        JPanel photoHolder = new JPanel(new BorderLayout());
        photoHolder.add(photoPanel, BorderLayout.NORTH);
        JPanel content = new JPanel(new BorderLayout(20, 0));
        content.add(form, BorderLayout.CENTER);
        content.add(photoHolder, BorderLayout.EAST);

        Runnable updateTypeFields = () -> {
            String type = (String) typeBox.getSelectedItem();
            seatsField.setEnabled("Car".equals(type) || "Van".equals(type));
            cargoCapacityField.setEnabled("Van".equals(type) || "Cargo Vehicle".equals(type));
            acCheck.setEnabled("Car".equals(type) || "Van".equals(type));
            preview.setVehicleType(type);
        };
        typeBox.addActionListener(e -> updateTypeFields.run());
        updateTypeFields.run();

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, content, "Add Vehicle",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String numberPlate = plateField.getText().trim();
            String type = (String) typeBox.getSelectedItem();
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            try {
                double rate = Double.parseDouble(rateField.getText().trim());
                double mileage = Double.parseDouble(mileageField.getText().trim());
                int engineCapacity = Integer.parseInt(engineCapacityField.getText().trim());
                int manufacturedYear = Integer.parseInt(yearField.getText().trim());
                boolean needsSeats = "Car".equals(type) || "Van".equals(type);
                boolean needsCargoCapacity = "Van".equals(type) || "Cargo Vehicle".equals(type);
                int seats = needsSeats ? Integer.parseInt(seatsField.getText().trim()) : 0;
                double cargoCapacity = needsCargoCapacity
                        ? Double.parseDouble(cargoCapacityField.getText().trim()) : 0;
                if (numberPlate.isEmpty() || brand.isEmpty() || model.isEmpty() || rate <= 0 || mileage < 0
                        || engineCapacity <= 0 || manufacturedYear <= 0 || (needsSeats && seats <= 0)
                        || (needsCargoCapacity && cargoCapacity <= 0)) {
                    showValidationError("Enter a number plate, brand, model, positive rate, valid mileage, engine capacity and year, plus required seating/cargo details.");
                    continue;
                }

                Vehicle vehicle;
                if ("Car".equals(type)) {
                    vehicle = new Car(numberPlate, brand, model, rate, mileage, engineCapacity,
                            manufacturedYear, seats, acCheck.isSelected());
                } else if ("Van".equals(type)) {
                    vehicle = new Van(numberPlate, brand, model, rate, mileage, engineCapacity,
                            manufacturedYear, seats, cargoCapacity, acCheck.isSelected());
                } else if ("Motorbike".equals(type)) {
                    vehicle = new Motorbike(numberPlate, brand, model, rate, mileage, engineCapacity, manufacturedYear);
                } else {
                    vehicle = new CargoVehicle(numberPlate, brand, model, rate, mileage, engineCapacity,
                            manufacturedYear, cargoCapacity);
                }

                if (manager.addVehicle(vehicle)) {
                    refreshAll();
                    selectId(vehicleTable, numberPlate);
                    if (photo[0] != null) {
                        savePhoto(numberPlate, photo[0], "The vehicle was added, but its photo was not saved.\n");
                    }
                    return;
                }
                showValidationError("That number plate is already registered.");
            } catch (NumberFormatException ex) {
                showValidationError("Enter valid numbers for rate, mileage, engine capacity, year, and required seating/cargo details.");
            } catch (StorageException ex) {
                showValidationError(ex.getMessage());
            }
        }
    }

    private void showAddCustomerForm() {
        JTextField idField = new JTextField(16);
        JTextField nameField = new JTextField(16);
        JTextField phoneField = new JTextField(16);
        JTextField licenseField = new JTextField(16);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("NIC:"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("License number:"));
        form.add(licenseField);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Add Customer",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String license = licenseField.getText().trim();
            if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || license.isEmpty()) {
                showValidationError("Please complete all customer fields.");
                continue;
            }
            try {
                if (manager.addCustomer(new Customer(id, name, phone, license))) {
                    refreshAll();
                    return;
                }
                showValidationError("That NIC is already registered.");
            } catch (IllegalArgumentException | StorageException ex) {
                showValidationError(ex.getMessage());
            }
        }
    }

    private void showAddRentalForm() {
        if (manager.getVehicles().stream().noneMatch(v -> "Available".equals(v.getStatus()))) {
            showValidationError("There are no available vehicles to rent.");
            return;
        }
        if (manager.getCustomers().isEmpty()) {
            showValidationError("Add a customer before creating a rental.");
            return;
        }

        JComboBox<Vehicle> vehicleBox = new JComboBox<>();
        for (Vehicle vehicle : manager.getVehicles()) {
            if ("Available".equals(vehicle.getStatus())) {
                vehicleBox.addItem(vehicle);
            }
        }
        JComboBox<Customer> customerBox = new JComboBox<>();
        for (Customer customer : manager.getCustomers()) {
            customerBox.addItem(customer);
        }
        JTextField daysField = new JTextField("3", 12);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Available vehicle:"));
        form.add(vehicleBox);
        form.add(new JLabel("Customer:"));
        form.add(customerBox);
        form.add(new JLabel("Rental days:"));
        form.add(daysField);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Add Rental",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                int days = Integer.parseInt(daysField.getText().trim());
                Vehicle vehicle = (Vehicle) vehicleBox.getSelectedItem();
                Customer customer = (Customer) customerBox.getSelectedItem();
                if (days <= 0 || vehicle == null || customer == null) {
                    showValidationError("Choose a vehicle and customer and enter a positive number of days.");
                    continue;
                }
                Rental rental = manager.rentVehicle(vehicle.getNumberPlate(), customer.getNIC(), days);
                if (rental != null) {
                    refreshAll();
                    showBill(rental);
                    return;
                }
                showValidationError("Rental could not be created. Check vehicle availability and rental days.");
                return;
            } catch (NumberFormatException ex) {
                showValidationError("Rental days must be a whole number.");
            }
        }
    }

    private void updateVehicleAction() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            showValidationError("Select a vehicle row first.");
            return;
        }
        String id = (String) vehicleTableModel.getValueAt(vehicleTable.convertRowIndexToModel(row), 0);
        String input = JOptionPane.showInputDialog(this, "Enter new daily rate (Rs.):");
        if (input != null) {
            try {
                double newRate = Double.parseDouble(input.trim());
                Vehicle vehicle = manager.searchVehicle(id);
                if (vehicle != null && newRate > 0) {
                    manager.updateVehicleRate(id, newRate);
                    refreshAll();
                } else {
                    showValidationError("Rate must be greater than zero.");
                }
            } catch (NumberFormatException ex) {
                showValidationError("Enter a valid number.");
            }
        }
    }

    private void updateVehicleMileageAction() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            showValidationError("Select a vehicle row first.");
            return;
        }
        String numberPlate = (String) vehicleTableModel.getValueAt(vehicleTable.convertRowIndexToModel(row), 0);
        Vehicle vehicle = manager.searchVehicle(numberPlate);
        if (vehicle == null) {
            showValidationError("The selected vehicle could not be found.");
            return;
        }

        String input = JOptionPane.showInputDialog(this, "Enter updated mileage (km):", vehicle.getMileageKm());
        if (input == null) {
            return;
        }
        try {
            double mileage = Double.parseDouble(input.trim());
            if (mileage < 0) {
                showValidationError("Mileage cannot be negative.");
                return;
            }
            manager.updateVehicleMileage(numberPlate, mileage);
            refreshAll();
        } catch (NumberFormatException ex) {
            showValidationError("Enter a valid mileage number.");
        }
    }

    private void changePhotoAction() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            showValidationError("Select a vehicle row first.");
            return;
        }
        String numberPlate = (String) vehicleTableModel.getValueAt(vehicleTable.convertRowIndexToModel(row), 0);
        byte[] photo = choosePhoto();
        if (photo != null && savePhoto(numberPlate, photo, "The photo was not saved.\n")) {
            JOptionPane.showMessageDialog(this, "The photo of " + numberPlate + " has been saved.",
                    "Photo saved", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Returns null if the admin cancels or the file is not a picture
    private byte[] choosePhoto() {
        JFileChooser chooser = new JFileChooser(photoFolder);
        chooser.setDialogTitle("Choose a vehicle photo");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Photos (JPG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        photoFolder = chooser.getCurrentDirectory(); // open the same folder next time
        try {
            return PhotoFile.prepare(chooser.getSelectedFile());
        } catch (IllegalArgumentException ex) {
            showValidationError(ex.getMessage());
            return null;
        }
    }

    private boolean savePhoto(String numberPlate, byte[] photo, String problem) {
        try {
            if (manager.saveVehiclePhoto(numberPlate, photo)) {
                shownPlate = null; // show the new photo instead of the old one
                showSelectedVehicle();
                return true;
            }
            showValidationError(problem + "The vehicle could not be found.");
        } catch (StorageException ex) {
            showValidationError(problem + ex.getMessage());
        }
        return false;
    }

    private void deleteVehicleAction() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            showValidationError("Select a vehicle row first.");
            return;
        }
        String id = (String) vehicleTableModel.getValueAt(vehicleTable.convertRowIndexToModel(row), 0);
        if (manager.deleteVehicle(id)) {
            refreshAll();
        } else {
            showValidationError("Only available vehicles without any rental history can be deleted.");
        }
    }

    private void toggleVehicleMaintenanceAction() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            showValidationError("Select a vehicle row first.");
            return;
        }
        String numberPlate = (String) vehicleTableModel.getValueAt(vehicleTable.convertRowIndexToModel(row), 0);
        Vehicle vehicle = manager.searchVehicle(numberPlate);
        if (vehicle == null) {
            showValidationError("The selected vehicle could not be found.");
            return;
        }
        if ("Rented".equals(vehicle.getStatus())) {
            showValidationError("A rented vehicle cannot be moved into or out of maintenance.");
            return;
        }

        boolean markForMaintenance = !"Maintenance".equals(vehicle.getStatus());
        if (manager.setVehicleMaintenance(numberPlate, markForMaintenance)) {
            refreshAll();
        } else {
            showValidationError("The vehicle maintenance status could not be updated.");
        }
    }

    private void updateCustomerAction() {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            showValidationError("Select a customer row first.");
            return;
        }
        String id = (String) customerTableModel.getValueAt(customerTable.convertRowIndexToModel(row), 0);
        String newPhone = JOptionPane.showInputDialog(this, "Enter new phone number:");
        if (newPhone == null) {
            return;
        }
        if (newPhone.trim().isEmpty()) {
            showValidationError("Phone number cannot be empty.");
            return;
        }
        try {
            if (manager.updateCustomerPhone(id, newPhone)) {
                refreshAll();
            } else {
                showValidationError("The selected customer could not be found.");
            }
        } catch (IllegalArgumentException ex) {
            showValidationError(ex.getMessage());
        }
    }

    private void deleteCustomerAction() {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            showValidationError("Select a customer row first.");
            return;
        }
        String id = (String) customerTableModel.getValueAt(customerTable.convertRowIndexToModel(row), 0);
        if (manager.deleteCustomer(id)) {
            refreshAll();
        } else {
            showValidationError("Customers with rental history cannot be deleted, because their bills need them.");
        }
    }

    private void returnVehicleAction() {
        int row = rentalTable.getSelectedRow();
        if (row < 0) {
            showValidationError("Select a rental row first.");
            return;
        }
        String rentalId = (String) rentalTableModel.getValueAt(rentalTable.convertRowIndexToModel(row), 0);
        if (manager.returnVehicle(rentalId)) {
            refreshAll();
            JOptionPane.showMessageDialog(this, "Vehicle returned and marked available.");
        } else {
            showValidationError("Only an active rental can be returned.");
        }
    }

    private void refreshAll() {
        if (refreshWorker != null) {
            refreshWorker.cancel(false);
        }
        connectionLabel.setText(manager.isDemo() ? "Demo data" : "Connected");
        String selectedVehicle = selectedId(vehicleTable);
        String selectedCustomer = selectedId(customerTable);
        String selectedRental = selectedId(rentalTable);
        String selectedRequest = selectedId(requestTable);
        vehicleTableModel.setRowCount(0);
        int availableCount = 0;
        int maintenanceCount = 0;
        for (Vehicle vehicle : manager.getVehicles()) {
            Object seatingCapacity = "—";
            Object cargoCapacity = "—";
            Object airConditioning = "—";
            if (vehicle instanceof Car) {
                Car car = (Car) vehicle;
                seatingCapacity = car.getSeats();
                airConditioning = car.isHasAC() ? "Yes" : "No";
            } else if (vehicle instanceof Van) {
                Van van = (Van) vehicle;
                seatingCapacity = van.getSeats();
                cargoCapacity = van.getCargoCapacityKg();
                airConditioning = van.isHasAC() ? "Yes" : "No";
            } else if (vehicle instanceof CargoVehicle) {
                cargoCapacity = ((CargoVehicle) vehicle).getCargoCapacityKg();
            }
            vehicleTableModel.addRow(new Object[]{
                    vehicle.getNumberPlate(), vehicle.getVehicleType(), vehicle.getBrand(),
                    vehicle.getModel(), String.format("%,.2f", vehicle.getDailyRate()), vehicle.getMileageKm(),
                    vehicle.getEngineCapacityCC(), vehicle.getManufacturedYear(),
                    seatingCapacity, cargoCapacity, airConditioning, vehicle.getStatus()
            });
            if ("Available".equals(vehicle.getStatus())) {
                availableCount++;
            } else if ("Maintenance".equals(vehicle.getStatus())) {
                maintenanceCount++;
            }
        }

        customerTableModel.setRowCount(0);
        for (Customer customer : manager.getCustomers()) {
            customerTableModel.addRow(new Object[]{
                    customer.getNIC(), customer.getName(), customer.getPhone(), customer.getLicenseNo()
            });
        }

        rentalTableModel.setRowCount(0);
        requestTableModel.setRowCount(0);
        int activeCount = 0;
        int pendingCount = 0;
        for (Rental rental : manager.getRentals()) {
            if ("Pending".equals(rental.getStatus())) {
                requestTableModel.addRow(createRequestRow(rental));
                pendingCount++;
                continue; // waiting orders are only shown on the Requests page
            }
            rentalTableModel.addRow(createRentalRow(rental));
            if ("Active".equals(rental.getStatus())) {
                activeCount++;
            }
        }
        requestsButton.setText(pendingCount == 0 ? "Requests" : "Requests (" + pendingCount + ")");

        selectId(vehicleTable, selectedVehicle);
        selectId(customerTable, selectedCustomer);
        selectId(rentalTable, selectedRental);
        selectId(requestTable, selectedRequest);
        showSelectedVehicle();
        updateDashboard(availableCount, pendingCount, maintenanceCount, activeCount);
    }

    private Object[] createRentalRow(Rental rental) {
        return new Object[]{
                rental.getRentalId(),
                rental.getVehicle().getBrand() + " " + rental.getVehicle().getModel(),
                rental.getCustomer().getName(),
                rental.getStartDate().format(Theme.DATE),
                rental.getEndDate().format(Theme.DATE),
                rental.getDays(),
                String.format("%,.2f", rental.getTotalCost()),
                rental.getStatus()
        };
    }

    private Object[] createRequestRow(Rental rental) {
        return new Object[]{
                rental.getRentalId(),
                rental.getCustomer().getName(),
                rental.getCustomer().getPhone(),
                rental.getVehicle().getBrand() + " " + rental.getVehicle().getModel(),
                rental.getStartDate().format(Theme.DATE),
                rental.getEndDate().format(Theme.DATE),
                rental.getDays(),
                String.format("%,.2f", rental.getTotalCost())
        };
    }

    private void updateDashboard(int availableCount, int pendingCount, int maintenanceCount, int activeCount) {
        if (totalVehiclesValue == null) {
            return;
        }
        totalVehiclesValue.setText(String.valueOf(manager.getVehicles().size()));
        availableVehiclesValue.setText(String.valueOf(availableCount));
        pendingRequestsValue.setText(String.valueOf(pendingCount));
        maintenanceVehiclesValue.setText(String.valueOf(maintenanceCount));
        activeRentalsValue.setText(String.valueOf(activeCount));
        totalIncomeValue.setText(Theme.money(manager.getTotalRentalEarnings()));

        recentRentalTableModel.setRowCount(0);
        for (int i = Math.max(0, manager.getRentals().size() - 5); i < manager.getRentals().size(); i++) {
            recentRentalTableModel.addRow(createRentalRow(manager.getRentals().get(i)));
        }
    }

    private void styleTable(JTable table) {
        Theme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        for (int column = 0; column < table.getColumnModel().getColumnCount(); column++) {
            String header = table.getColumnName(column);
            int width = 125;
            if (header.contains("Number Plate") || header.contains("NIC") || header.contains("Rental ID")) {
                width = 145;
            } else if (header.contains("Vehicle") || header.contains("Customer")) {
                width = 180;
            } else if (header.equals("Status") || header.equals("Type") || header.equals("Year")) {
                width = 100;
            }
            table.getColumnModel().getColumn(column).setPreferredWidth(width);
        }
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Check details", JOptionPane.WARNING_MESSAGE);
    }
}