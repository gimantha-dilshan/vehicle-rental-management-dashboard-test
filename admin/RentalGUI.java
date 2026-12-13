import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RentalGUI extends JFrame {
    private final RentalManager manager;

    private DefaultTableModel vehicleTableModel;
    private JTable vehicleTable;
    private DefaultTableModel customerTableModel;
    private JTable customerTable;
    private DefaultTableModel rentalTableModel;
    private JTable rentalTable;
    private DefaultTableModel recentRentalTableModel;
    private JLabel totalVehiclesValue;
    private JLabel availableVehiclesValue;
    private JLabel rentedVehiclesValue;
    private JLabel maintenanceVehiclesValue;
    private JLabel activeRentalsValue;
    private JLabel totalIncomeValue;

    public RentalGUI(RentalManager manager) {
        this.manager = manager;

        setTitle("Vehicle Rental Management System");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", createDashboardPanel());
        tabs.addTab("Vehicles", createVehiclesPanel());
        tabs.addTab("Customers", createCustomersPanel());
        tabs.addTab("Rentals", createRentalsPanel());

        JPanel window = new JPanel(new BorderLayout());
        window.add(createTopBar(), BorderLayout.NORTH);
        window.add(tabs, BorderLayout.CENTER);
        setContentPane(window);
        refreshAll();
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(31, 41, 59));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JLabel projectTitle = new JLabel("GD Vehicle Rental Management System");
        projectTitle.setForeground(Color.WHITE);
        projectTitle.setFont(projectTitle.getFont().deriveFont(Font.BOLD, 18f));
        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(new Color(190, 45, 50));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setOpaque(true);
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> logoutAction());

        topBar.add(projectTitle, BorderLayout.CENTER);
        topBar.add(logoutButton, BorderLayout.EAST);
        return topBar;
    }

    private void logoutAction() {
        int choice = JOptionPane.showConfirmDialog(this, "Log out and return to the login screen?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            new LoginGUI(manager).setVisible(true);
            dispose();
        }
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel heading = new JLabel("Rental overview");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        JLabel subtitle = new JLabel("A live summary of your vehicles, customers, rentals, and earnings.");
        subtitle.setForeground(new Color(100, 110, 125));
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(heading, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        JPanel cards = new JPanel(new GridLayout(2, 3, 12, 12));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(900, 150));
        totalVehiclesValue = addSummaryCard(cards, "Total vehicles");
        availableVehiclesValue = addSummaryCard(cards, "Available");
        rentedVehiclesValue = addSummaryCard(cards, "Currently rented");
        maintenanceVehiclesValue = addSummaryCard(cards, "Under maintenance");
        activeRentalsValue = addSummaryCard(cards, "Active rentals");
        totalIncomeValue = addSummaryCard(cards, "Total income");
        totalIncomeValue.setForeground(new Color(31, 139, 98));

        recentRentalTableModel = new DefaultTableModel(
                new String[]{"Rental ID", "Vehicle", "Customer", "Days", "Total Cost ($)", "Status"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable recentRentalsTable = new JTable(recentRentalTableModel);
        styleTable(recentRentalsTable);
        JPanel recentPanel = new JPanel(new BorderLayout(0, 8));
        recentPanel.setOpaque(false);
        JLabel recentHeading = new JLabel("Recent rentals");
        recentHeading.setFont(recentHeading.getFont().deriveFont(Font.BOLD, 16f));
        recentPanel.add(recentHeading, BorderLayout.NORTH);
        recentPanel.add(new JScrollPane(recentRentalsTable), BorderLayout.CENTER);

        JPanel summary = new JPanel(new BorderLayout(0, 8));
        summary.setOpaque(false);
        summary.add(header, BorderLayout.NORTH);
        summary.add(cards, BorderLayout.CENTER);

        panel.add(summary, BorderLayout.NORTH);
        panel.add(recentPanel, BorderLayout.CENTER);
        return panel;
    }

    private JLabel addSummaryCard(JPanel cards, String title) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 105, 173), 1),
                BorderFactory.createEmptyBorder(9, 11, 9, 11)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(new Color(96, 105, 118));
        titleLabel.setFont(titleLabel.getFont().deriveFont(11f));
        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 20f));
        valueLabel.setForeground(new Color(35, 44, 58));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        cards.add(card);
        return valueLabel;
    }

    private JPanel createVehiclesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        vehicleTableModel = new DefaultTableModel(
            new String[]{"Number Plate", "Type", "Brand", "Model", "Rate ($/day)", "Mileage (km)",
                "Engine (cc)", "Year", "Seating Capacity", "Cargo Capacity (kg)", "AC", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehicleTable = new JTable(vehicleTableModel);
        styleTable(vehicleTable);

        JButton addBtn = new JButton("Add Vehicle");
        JButton updateBtn = new JButton("Update Rate");
        JButton updateMileageBtn = new JButton("Update Mileage");
        JButton maintenanceBtn = new JButton("Mark / Clear Maintenance");
        JButton deleteBtn = new JButton("Delete Selected");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(updateMileageBtn);
        buttons.add(maintenanceBtn);
        buttons.add(deleteBtn);

        addBtn.addActionListener(e -> showAddVehicleForm());
        updateBtn.addActionListener(e -> updateVehicleAction());
        updateMileageBtn.addActionListener(e -> updateVehicleMileageAction());
        maintenanceBtn.addActionListener(e -> toggleVehicleMaintenanceAction());
        deleteBtn.addActionListener(e -> deleteVehicleAction());

        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        customerTableModel = new DefaultTableModel(
            new String[]{"NIC", "Name", "Phone", "License No"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        customerTable = new JTable(customerTableModel);
        styleTable(customerTable);

        JButton addBtn = new JButton("Add Customer");
        JButton updateBtn = new JButton("Update Phone");
        JButton deleteBtn = new JButton("Delete Selected");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);

        addBtn.addActionListener(e -> showAddCustomerForm());
        updateBtn.addActionListener(e -> updateCustomerAction());
        deleteBtn.addActionListener(e -> deleteCustomerAction());

        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRentalsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        rentalTableModel = new DefaultTableModel(
                new String[]{"Rental ID", "Vehicle", "Customer", "Days", "Total Cost ($)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rentalTable = new JTable(rentalTableModel);
        styleTable(rentalTable);

        JButton addBtn = new JButton("Add Rental");
        JButton returnBtn = new JButton("Return Selected");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addBtn);
        buttons.add(returnBtn);

        addBtn.addActionListener(e -> showAddRentalForm());
        returnBtn.addActionListener(e -> returnVehicleAction());

        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(rentalTable), BorderLayout.CENTER);
        return panel;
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
        form.add(new JLabel("Daily rate ($):"));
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

        Runnable updateTypeFields = () -> {
            String type = (String) typeBox.getSelectedItem();
            seatsField.setEnabled("Car".equals(type) || "Van".equals(type));
            cargoCapacityField.setEnabled("Van".equals(type) || "Cargo Vehicle".equals(type));
            acCheck.setEnabled("Car".equals(type) || "Van".equals(type));
        };
        typeBox.addActionListener(e -> updateTypeFields.run());
        updateTypeFields.run();

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "Add Vehicle",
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
                    return;
                }
                showValidationError("That number plate is already registered.");
            } catch (NumberFormatException ex) {
                showValidationError("Enter valid numbers for rate, mileage, engine capacity, year, and required seating/cargo details.");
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
            } catch (IllegalArgumentException ex) {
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
                    JOptionPane.showMessageDialog(this,
                            "Rental created successfully.\nTotal cost: $" + String.format("%.2f", rental.getTotalCost()));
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
        String input = JOptionPane.showInputDialog(this, "Enter new daily rate ($):");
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
            showValidationError("Only available vehicles can be deleted.");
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
            showValidationError("Cannot delete a customer with active rentals.");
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
            showValidationError("This rental has already been returned.");
        }
    }

    private void refreshAll() {
        vehicleTableModel.setRowCount(0);
        int availableCount = 0;
        int rentedCount = 0;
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
                    vehicle.getModel(), vehicle.getDailyRate(), vehicle.getMileageKm(),
                    vehicle.getEngineCapacityCC(), vehicle.getManufacturedYear(),
                    seatingCapacity, cargoCapacity, airConditioning, vehicle.getStatus()
            });
            if ("Available".equals(vehicle.getStatus())) {
                availableCount++;
            } else if ("Rented".equals(vehicle.getStatus())) {
                rentedCount++;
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
        int activeCount = 0;
        for (Rental rental : manager.getRentals()) {
            Object[] row = createRentalRow(rental);
            rentalTableModel.addRow(row);
            if ("Active".equals(rental.getStatus())) {
                activeCount++;
            }
        }

        updateDashboard(availableCount, rentedCount, maintenanceCount, activeCount);
    }

    private Object[] createRentalRow(Rental rental) {
        return new Object[]{
                rental.getRentalId(),
                rental.getVehicle().getBrand() + " " + rental.getVehicle().getModel(),
                rental.getCustomer().getName(),
                rental.getDays(),
                String.format("%.2f", rental.getTotalCost()),
                rental.getStatus()
        };
    }

    private void updateDashboard(int availableCount, int rentedCount, int maintenanceCount, int activeCount) {
        if (totalVehiclesValue == null) {
            return;
        }
        totalVehiclesValue.setText(String.valueOf(manager.getVehicles().size()));
        availableVehiclesValue.setText(String.valueOf(availableCount));
        rentedVehiclesValue.setText(String.valueOf(rentedCount));
        maintenanceVehiclesValue.setText(String.valueOf(maintenanceCount));
        activeRentalsValue.setText(String.valueOf(activeCount));
        totalIncomeValue.setText("$" + String.format("%.2f", manager.getTotalRentalEarnings()));

        recentRentalTableModel.setRowCount(0);
        for (int i = Math.max(0, manager.getRentals().size() - 5); i < manager.getRentals().size(); i++) {
            recentRentalTableModel.addRow(createRentalRow(manager.getRentals().get(i)));
        }
    }

    private void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        // Keep wide tables scrollable, but let compact tables use the full viewport width.
        table.setAutoResizeMode(table.getColumnCount() > 8
            ? JTable.AUTO_RESIZE_OFF : JTable.AUTO_RESIZE_ALL_COLUMNS);
        for (int column = 0; column < table.getColumnModel().getColumnCount(); column++) {
            String header = table.getColumnName(column);
            int width = 125;
            if (header.contains("Number Plate") || header.contains("NIC") || header.contains("Rental ID")) {
                width = 145;
            } else if (header.contains("Vehicle") || header.contains("Customer")) {
                width = 180;
            } else if (header.contains("Cargo Capacity")) {
                width = 155;
            } else if (header.equals("Status") || header.equals("Type") || header.equals("Year")) {
                width = 100;
            }
            table.getColumnModel().getColumn(column).setPreferredWidth(width);
        }
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                    boolean focused, int row, int column) {
                Component component = super.getTableCellRendererComponent(
                        source, value, selected, focused, row, column);
                setToolTipText(value == null ? null : value.toString());
                return component;
            }
        });
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Check details", JOptionPane.WARNING_MESSAGE);
    }
}