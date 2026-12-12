# GD Vehicle Rental Management System

A Java Swing desktop application for managing vehicles, customers, rentals, maintenance, and rental income. The application uses object-oriented programming concepts and Java object serialization for permanent local storage.

## Features

### Login

- A Swing login screen titled **GD Vehicle Rentals**.
- Default credentials:
  - Username: `admin`
  - Password: `1234`
- Logging out opens the login screen again while preserving the current in-memory and saved manager data.

### Dashboard

The dashboard displays:

- Total vehicles
- Available vehicles
- Rented vehicles
- Vehicles under maintenance
- Active rentals
- Total rental income
- The five most recent rental records

### Vehicle Management

The Vehicles tab supports:

- Adding a Car, Van, Motorbike, or Cargo Vehicle
- Number plate-based identification
- Brand, model, daily rate, mileage, engine capacity, and manufactured year
- Car seating capacity and AC
- Van seating capacity, cargo capacity, and AC
- Cargo Vehicle cargo capacity
- Daily rental-rate updates
- Mileage updates
- Maintenance status updates
- Deleting available vehicles
- Viewing records in a scrollable table

A Maintenance vehicle cannot be rented or deleted. A Rented vehicle cannot be placed in maintenance.

### Customer Management

The Customers tab supports:

- Adding a customer using NIC as the customer identifier
- Name, phone number, and license number
- Phone-number updates
- Deleting a customer who has no active rental
- Viewing records in a scrollable table

### Rental Management

The Rentals tab supports:

- Renting an available vehicle to a registered customer
- Entering the number of rental days
- Calculating vehicle-specific rental costs
- Returning rented vehicles
- Viewing rental IDs, vehicle, customer, days, total cost, and status

## Vehicle Pricing

Each vehicle type implements its own `calculateRentalCost(int days)` method.

- **Car:** daily rate multiplied by days plus `$5` per day when AC is enabled.
- **Van:** daily rate plus `$10` insurance fee, multiplied by days.
- **Motorbike:** standard cost, with a 5% discount for rentals of five or more days.
- **Cargo Vehicle:** daily rate multiplied by days.

This uses Java polymorphism: `Rental` calls `vehicle.calculateRentalCost(days)` without needing to inspect the exact vehicle class.

## Project Structure

| File | Responsibility |
|---|---|
| `Main.java` | Application entry point; starts the login interface on the Swing event thread. |
| `LoginGUI.java` | Login window and authentication. |
| `RentalGUI.java` | Dashboard, tabs, tables, forms, buttons, and user interactions. |
| `RentalManager.java` | Keeps the live ArrayLists and manages add, search, update, delete, rental, return, maintenance, and earning operations. |
| `DataStore.java` | Saves and restores application data using Java serialization. |
| `Vehicle.java` | Abstract base class for all vehicle types. |
| `Car.java` | Car subclass with seats and AC. |
| `Van.java` | Van subclass with seats, cargo capacity, and AC. |
| `Motorbike.java` | Motorbike subclass with the motorbike pricing rule. |
| `CargoVehicle.java` | Cargo-only subclass with cargo capacity. |
| `Customer.java` | Stores customer identity and contact information. |
| `Rental.java` | Associates a vehicle and customer with rental days, cost, and status. |

## How the Software Works

### Startup Flow

1. `Main.main()` starts the application.
2. `Main` creates a `LoginGUI`.
3. After successful login, `LoginGUI` creates or reuses a `RentalManager`.
4. `RentalManager` asks `DataStore` to load `vehicle_rental.dat`.
5. If saved data exists, it restores the vehicles, customers, rentals, and rental counter.
6. If no valid file exists, `RentalManager` creates sample records and saves them.
7. `RentalGUI` is created and calls `refreshAll()` to populate the tables and dashboard.

### Runtime Flow

```text
Main
  -> LoginGUI
  -> RentalManager
  -> RentalGUI
  -> User action
  -> RentalManager changes data
  -> DataStore saves data
  -> RentalGUI refreshes tables and dashboard
```

The GUI does not normally edit the ArrayLists directly. It calls a `RentalManager` method, and the manager performs the rule check and updates the relevant object. The GUI then refreshes the visible data.

### Object-Oriented Design

- **Encapsulation:** Vehicle and customer fields are private and accessed through getters/setters.
- **Inheritance:** `Car`, `Van`, `Motorbike`, and `CargoVehicle` inherit from `Vehicle`.
- **Abstraction:** `Vehicle` is abstract and requires each subclass to implement vehicle type, details, and pricing behavior.
- **Polymorphism:** Rental cost calculation dispatches to the selected vehicle subtype.
- **Association/Aggregation:** `Rental` contains references to a `Vehicle` and a `Customer`.
- **Method Overloading:** `RentalManager` provides overloaded `searchVehicle()` methods.
- **Collections:** `ArrayList` stores live vehicle, customer, and rental records.
- **Exception Handling:** forms catch `NumberFormatException` and report invalid user input.

## Permanent Data Storage

The application stores data in:

```text
vehicle_rental.dat
```

This file is created in the application working directory. Java serialization is used instead of a SQL database, so no database server or SQL setup is required.

`DataStore` creates one `RentalData` object containing:

- Vehicle ArrayList
- Customer ArrayList
- Rental ArrayList
- Rental counter

All data is written together using `ObjectOutputStream` and restored using `ObjectInputStream`.

The domain classes implement `Serializable`:

- `Vehicle`
- `Customer`
- `Rental`
- All vehicle subclasses through inheritance from `Vehicle`

Saving occurs after:

- Adding or deleting a vehicle
- Updating a vehicle rate or mileage
- Changing maintenance status
- Adding or deleting a customer
- Updating a customer phone number
- Creating a rental
- Returning a rental

## Important Status Rules

| Status | Meaning | Can Rent? | Can Enter Maintenance? |
|---|---|---:|---:|
| Available | Ready for rental | Yes | Yes |
| Rented | Assigned to an active rental | No | No |
| Maintenance | Temporarily unavailable | No | Clearing returns it to Available |

| Rental Status | Meaning |
|---|---|
| Active | The vehicle is currently rented. |
| Returned | The rental is complete and the vehicle is Available. |

## Compilation and Execution

This is a standard Java application with no external library requirements.

### Compile

From the project directory:

```powershell
javac -d "$env:TEMP\vehicle-rental-build" *.java
```

A simpler compile command, where class files are placed in the project directory, is:

```powershell
javac *.java
```

### Run

```powershell
java Main
```

If the application is running through VS Code, open `Main.java` and run its `main` method.

## Using the Application

1. Start the application.
2. Log in using `admin` and `1234`.
3. Open **Vehicles** to add or maintain vehicles.
4. Open **Customers** to register customers.
5. Open **Rentals** to create a rental by selecting an available vehicle and customer.
6. Select a rental and choose **Return Selected** when the vehicle is returned.
7. Return to **Dashboard** to review fleet status and income.

## Validation and Update Behavior

- Double-clicking table cells does not edit the underlying data because table cells are read-only.
- Daily rental rates must be greater than zero.
- Mileage must not be negative.
- Vehicle number plates must be unique.
- Customer NIC values must be unique.
- Seating, cargo, engine capacity, year, and other numeric fields are validated when the vehicle form is submitted.
- Rental days must be positive whole numbers.
- Rented vehicles cannot be deleted.
- Customers with active rentals cannot be deleted.

## Permanent-Storage Notes

- Data is stored locally on the computer that runs the application.
- It is not synchronized across different computers.
- The data file is binary and is not intended to be edited manually.
- Deleting `vehicle_rental.dat` removes the stored application data and recreates sample data on the next startup.
- A corrupted or unreadable file causes the application to ignore the file and use sample data as a safe fallback.

## Possible Viva Explanations

### Why is `Vehicle` abstract?

It represents a general vehicle but should not be instantiated on its own. Subclasses provide the concrete vehicle type and rental cost behavior.

### Why is `RentalManager` used?

It separates business operations and ArrayLists from the Swing interface. It searches, validates, updates, deletes, rents, returns, and persists records.

### Why is `DataStore` separate?

It keeps file-input/output code separate from rental business logic. This makes the project easier to read and follow.

### Why are ArrayLists stored inside `RentalManager`?

They provide the live application data while the program is running. `DataStore` saves and restores those lists, but does not replace the manager's responsibility for managing them.

### How does polymorphism work here?

`Rental` stores a `Vehicle` reference. Java calls the overridden `calculateRentalCost()` implementation from the actual subtype, such as `Car`, `Van`, or `Motorbike`, at runtime.

### How is total income calculated?

`RentalManager` loops through all rental records and adds every stored `totalCost`. It includes both active and returned rentals, because income represents rental costs created rather than only current active rentals.

### How are rented and available statuses kept consistent?

A rental sets the vehicle status to `Rented`. Returning the rental sets the rental status to `Returned` and the vehicle status to `Available`. Maintenance uses a separate status and prevents rental operations.
