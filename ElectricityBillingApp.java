import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ElectricityBillingApp {

    // ==================== DATA MODELS ====================

    static class User {
        int id;
        String username;
        String password;
        String fullName;
        String email;
        String phone;
        String role; // ADMIN or CUSTOMER
        LocalDate createdAt;

        User(int id, String username, String password, String fullName,
             String email, String phone, String role) {
            this.id = id;
            this.username = username;
            this.password = password;
            this.fullName = fullName;
            this.email = email;
            this.phone = phone;
            this.role = role;
            this.createdAt = LocalDate.now();
        }
    }

    static class Customer {
        int id;
        String name;
        String meterNumber;
        String address;
        String phone;
        String email;
        String connectionType; // DOMESTIC, COMMERCIAL, INDUSTRIAL
        int userId;
        LocalDate createdAt;

        Customer(int id, String name, String meterNumber, String address,
                 String phone, String email, String connectionType, int userId) {
            this.id = id;
            this.name = name;
            this.meterNumber = meterNumber;
            this.address = address;
            this.phone = phone;
            this.email = email;
            this.connectionType = connectionType;
            this.userId = userId;
            this.createdAt = LocalDate.now();
        }
    }

    static class Bill {
        int id;
        String billNumber;
        int customerId;
        int unitsConsumed;
        double unitCharges;
        double fixedCharges;
        double totalAmount;
        LocalDate billDate;
        LocalDate dueDate;
        String billingMonth;
        int billingYear;
        String status; // PENDING, PAID, OVERDUE
        LocalDate paymentDate;

        Bill(int id, String billNumber, int customerId, int unitsConsumed,
             double unitCharges, double fixedCharges, double totalAmount,
             LocalDate billDate, LocalDate dueDate, String billingMonth, int billingYear) {
            this.id = id;
            this.billNumber = billNumber;
            this.customerId = customerId;
            this.unitsConsumed = unitsConsumed;
            this.unitCharges = unitCharges;
            this.fixedCharges = fixedCharges;
            this.totalAmount = totalAmount;
            this.billDate = billDate;
            this.dueDate = dueDate;
            this.billingMonth = billingMonth;
            this.billingYear = billingYear;
            this.status = "PENDING";
        }
    }

    // ==================== DATA STORAGE ====================

    static List<User> users = new ArrayList<>();
    static List<Customer> customers = new ArrayList<>();
    static List<Bill> bills = new ArrayList<>();
    static int userIdCounter = 1;
    static int customerIdCounter = 1;
    static int billIdCounter = 1;
    static int billNumberCounter = 1001;
    static User loggedInUser = null;
    static Scanner scanner = new Scanner(System.in);

    // ==================== MAIN METHOD ====================

    public static void main(String[] args) {
        initializeData();
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║   ELECTRICITY BILL MANAGEMENT SYSTEM     ║");
        System.out.println("║            Welcome!                      ║");
        System.out.println("╚══════════════════════════════════════════╝");

        while (true) {
            if (loggedInUser == null) {
                showAuthMenu();
            } else if (loggedInUser.role.equals("ADMIN")) {
                showAdminMenu();
            } else {
                showCustomerMenu();
            }
        }
    }

    // ==================== INITIALIZE SAMPLE DATA ====================

    static void initializeData() {
        // Admin user
        users.add(new User(userIdCounter++, "admin", "admin123",
                "System Administrator", "admin@ebms.com", "9999999999", "ADMIN"));

        // Sample customer user
        users.add(new User(userIdCounter++, "kaviya", "kaviya123",
                "Kaviya G", "kaviya@gmail.com", "8754287395", "CUSTOMER"));

        // Sample customer
        customers.add(new Customer(customerIdCounter++, "Kaviya G",
                "MTR-001", "Coimbatore, TN", "8754287395",
                "kaviya@gmail.com", "DOMESTIC", 2));

        // Sample bill
        double[] charges = calculateTariff(150, "DOMESTIC");
        bills.add(new Bill(billIdCounter++, "BILL-" + billNumberCounter++,
                1, 150, charges[0], charges[1], charges[2],
                LocalDate.now(), LocalDate.now().plusDays(30),
                "May", 2026));
    }

    // ==================== AUTH MENU ====================

    static void showAuthMenu() {
        System.out.println("\n┌─────────────────────────┐");
        System.out.println("│        MAIN MENU        │");
        System.out.println("├─────────────────────────┤");
        System.out.println("│  1. Login               │");
        System.out.println("│  2. Register            │");
        System.out.println("│  3. Exit                │");
        System.out.println("└─────────────────────────┘");
        System.out.print("Enter choice: ");

        int choice = getIntInput();
        switch (choice) {
            case 1: login(); break;
            case 2: register(); break;
            case 3:
                System.out.println("\nThank you! Goodbye! 👋");
                System.exit(0);
            default:
                System.out.println("❌ Invalid choice!");
        }
    }

    static void login() {
        System.out.println("\n═══════ LOGIN ═══════");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        for (User user : users) {
            if (user.username.equals(username) && user.password.equals(password)) {
                loggedInUser = user;
                System.out.println("\n✅ Login successful! Welcome, " + user.fullName + "!");
                System.out.println("Role: " + user.role);
                return;
            }
        }
        System.out.println("❌ Invalid username or password!");
    }

    static void register() {
        System.out.println("\n═══════ REGISTER ═══════");
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        // Check duplicate username
        for (User u : users) {
            if (u.username.equals(username)) {
                System.out.println("❌ Username already exists!");
                return;
            }
        }

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        User newUser = new User(userIdCounter++, username, password,
                fullName, email, phone, "CUSTOMER");
        users.add(newUser);
        System.out.println("✅ Registration successful! Please login.");
    }

    // ==================== ADMIN MENU ====================

    static void showAdminMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         ADMIN DASHBOARD              ║");
        System.out.println("║  Logged in as: " + loggedInUser.username + "              ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. View Dashboard Statistics        ║");
        System.out.println("║  2. Manage Customers                 ║");
        System.out.println("║  3. Manage Bills                     ║");
        System.out.println("║  4. Manage Users                     ║");
        System.out.println("║  5. Logout                           ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("Enter choice: ");

        int choice = getIntInput();
        switch (choice) {
            case 1: showDashboardStats(); break;
            case 2: manageCustomers(); break;
            case 3: manageBills(); break;
            case 4: manageUsers(); break;
            case 5:
                System.out.println("✅ Logged out successfully!");
                loggedInUser = null;
                break;
            default:
                System.out.println("❌ Invalid choice!");
        }
    }

    // ==================== DASHBOARD STATS ====================

    static void showDashboardStats() {
        long totalBills = bills.size();
        long paidBills = bills.stream().filter(b -> b.status.equals("PAID")).count();
        long pendingBills = bills.stream().filter(b -> b.status.equals("PENDING")).count();
        long overdueBills = bills.stream().filter(b -> b.status.equals("OVERDUE")).count();
        double totalRevenue = bills.stream()
                .filter(b -> b.status.equals("PAID"))
                .mapToDouble(b -> b.totalAmount).sum();

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         DASHBOARD STATISTICS         ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║  Total Users     : %-18d║%n", users.size());
        System.out.printf("║  Total Customers : %-18d║%n", customers.size());
        System.out.printf("║  Total Bills     : %-18d║%n", totalBills);
        System.out.printf("║  Paid Bills      : %-18d║%n", paidBills);
        System.out.printf("║  Pending Bills   : %-18d║%n", pendingBills);
        System.out.printf("║  Overdue Bills   : %-18d║%n", overdueBills);
        System.out.printf("║  Total Revenue   : Rs.%-15.2f║%n", totalRevenue);
        System.out.println("╚══════════════════════════════════════╝");
    }

    // ==================== CUSTOMER MANAGEMENT ====================

    static void manageCustomers() {
        while (true) {
            System.out.println("\n─── CUSTOMER MANAGEMENT ───");
            System.out.println("1. View All Customers");
            System.out.println("2. Add New Customer");
            System.out.println("3. Delete Customer");
            System.out.println("4. Back");
            System.out.print("Choice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1: viewAllCustomers(); break;
                case 2: addCustomer(); break;
                case 3: deleteCustomer(); break;
                case 4: return;
                default: System.out.println("❌ Invalid choice!");
            }
        }
    }

    static void viewAllCustomers() {
        if (customers.isEmpty()) {
            System.out.println("⚠️  No customers found!");
            return;
        }
        System.out.println("\n══════════════════════════════════════════════════════════════");
        System.out.printf("%-5s %-15s %-12s %-12s %-15s%n",
                "ID", "Name", "Meter No", "Type", "Phone");
        System.out.println("──────────────────────────────────────────────────────────────");
        for (Customer c : customers) {
            System.out.printf("%-5d %-15s %-12s %-12s %-15s%n",
                    c.id, c.name, c.meterNumber, c.connectionType, c.phone);
        }
        System.out.println("══════════════════════════════════════════════════════════════");
    }

    static void addCustomer() {
        System.out.println("\n─── ADD NEW CUSTOMER ───");
        System.out.print("Customer Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Meter Number: ");
        String meterNumber = scanner.nextLine().trim();
        System.out.print("Address: ");
        String address = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.println("Connection Type:");
        System.out.println("1. DOMESTIC");
        System.out.println("2. COMMERCIAL");
        System.out.println("3. INDUSTRIAL");
        System.out.print("Choice: ");
        int typeChoice = getIntInput();
        String connectionType = typeChoice == 1 ? "DOMESTIC" :
                typeChoice == 2 ? "COMMERCIAL" : "INDUSTRIAL";

        System.out.print("Owner User ID: ");
        int userId = getIntInput();

        Customer newCustomer = new Customer(customerIdCounter++, name,
                meterNumber, address, phone, email, connectionType, userId);
        customers.add(newCustomer);
        System.out.println("✅ Customer added successfully! ID: " + newCustomer.id);
    }

    static void deleteCustomer() {
        viewAllCustomers();
        System.out.print("Enter Customer ID to delete: ");
        int id = getIntInput();

        boolean removed = customers.removeIf(c -> c.id == id);
        if (removed) {
            System.out.println("✅ Customer deleted successfully!");
        } else {
            System.out.println("❌ Customer not found!");
        }
    }

    // ==================== BILL MANAGEMENT ====================

    static void manageBills() {
        while (true) {
            System.out.println("\n─── BILL MANAGEMENT ───");
            System.out.println("1. View All Bills");
            System.out.println("2. Generate New Bill");
            System.out.println("3. Mark Bill as Paid");
            System.out.println("4. View Bill Details");
            System.out.println("5. Delete Bill");
            System.out.println("6. Back");
            System.out.print("Choice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1: viewAllBills(); break;
                case 2: generateBill(); break;
                case 3: markBillPaid(); break;
                case 4: viewBillDetails(); break;
                case 5: deleteBill(); break;
                case 6: return;
                default: System.out.println("❌ Invalid choice!");
            }
        }
    }

    static void viewAllBills() {
        if (bills.isEmpty()) {
            System.out.println("⚠️  No bills found!");
            return;
        }
        System.out.println("\n════════════════════════════════════════════════════════════════════");
        System.out.printf("%-5s %-12s %-12s %-8s %-10s %-10s %-10s%n",
                "ID", "Bill No", "Customer", "Units", "Total(Rs)", "Due Date", "Status");
        System.out.println("────────────────────────────────────────────────────────────────────");
        for (Bill b : bills) {
            Customer c = findCustomerById(b.customerId);
            String custName = c != null ? c.name : "Unknown";
            System.out.printf("%-5d %-12s %-12s %-8d %-10.2f %-10s %-10s%n",
                    b.id, b.billNumber, custName, b.unitsConsumed,
                    b.totalAmount, b.dueDate, b.status);
        }
        System.out.println("════════════════════════════════════════════════════════════════════");
    }

    static void generateBill() {
        System.out.println("\n─── GENERATE NEW BILL ───");
        viewAllCustomers();
        System.out.print("Enter Customer ID: ");
        int customerId = getIntInput();

        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            System.out.println("❌ Customer not found!");
            return;
        }

        System.out.print("Units Consumed (kWh): ");
        int units = getIntInput();
        System.out.print("Billing Month (e.g. January): ");
        String month = scanner.nextLine().trim();
        System.out.print("Billing Year: ");
        int year = getIntInput();

        double[] charges = calculateTariff(units, customer.connectionType);
        LocalDate billDate = LocalDate.now();
        LocalDate dueDate = billDate.plusDays(30);

        Bill newBill = new Bill(billIdCounter++, "BILL-" + billNumberCounter++,
                customerId, units, charges[0], charges[1], charges[2],
                billDate, dueDate, month, year);
        bills.add(newBill);

        System.out.println("\n✅ Bill Generated Successfully!");
        printBillReceipt(newBill, customer);
    }

    static double[] calculateTariff(int units, String connectionType) {
        double unitCharges = 0;
        double fixedCharges = 50.0;

        if (connectionType.equals("DOMESTIC")) {
            if (units <= 100) {
                unitCharges = units * 1.50;
            } else if (units <= 300) {
                unitCharges = (100 * 1.50) + ((units - 100) * 3.00);
            } else {
                unitCharges = (100 * 1.50) + (200 * 3.00) + ((units - 300) * 5.00);
            }
        } else if (connectionType.equals("COMMERCIAL")) {
            unitCharges = units * 6.00;
            fixedCharges = 100.0;
        } else { // INDUSTRIAL
            unitCharges = units * 8.00;
            fixedCharges = 200.0;
        }

        double totalAmount = unitCharges + fixedCharges;
        return new double[]{unitCharges, fixedCharges, totalAmount};
    }

    static void printBillReceipt(Bill bill, Customer customer) {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║        ELECTRICITY BILL RECEIPT        ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.printf("║  Bill No     : %-23s║%n", bill.billNumber);
        System.out.printf("║  Customer    : %-23s║%n", customer.name);
        System.out.printf("║  Meter No    : %-23s║%n", customer.meterNumber);
        System.out.printf("║  Connection  : %-23s║%n", customer.connectionType);
        System.out.printf("║  Month       : %-23s║%n", bill.billingMonth + " " + bill.billingYear);
        System.out.println("╠════════════════════════════════════════╣");
        System.out.printf("║  Units Used  : %-23d║%n", bill.unitsConsumed);
        System.out.printf("║  Unit Charges: Rs.%-20.2f║%n", bill.unitCharges);
        System.out.printf("║  Fixed Charge: Rs.%-20.2f║%n", bill.fixedCharges);
        System.out.println("╠════════════════════════════════════════╣");
        System.out.printf("║  TOTAL AMOUNT: Rs.%-20.2f║%n", bill.totalAmount);
        System.out.printf("║  Due Date    : %-23s║%n", bill.dueDate);
        System.out.printf("║  Status      : %-23s║%n", bill.status);
        System.out.println("╚════════════════════════════════════════╝");
    }

    static void markBillPaid() {
        viewAllBills();
        System.out.print("Enter Bill ID to mark as paid: ");
        int id = getIntInput();

        for (Bill b : bills) {
            if (b.id == id) {
                if (b.status.equals("PAID")) {
                    System.out.println("⚠️  Bill already paid!");
                    return;
                }
                b.status = "PAID";
                b.paymentDate = LocalDate.now();
                System.out.println("✅ Bill marked as PAID!");
                System.out.println("   Payment Date: " + b.paymentDate);
                System.out.println("   Amount Paid : Rs." + b.totalAmount);
                return;
            }
        }
        System.out.println("❌ Bill not found!");
    }

    static void viewBillDetails() {
        System.out.print("Enter Bill ID: ");
        int id = getIntInput();

        for (Bill b : bills) {
            if (b.id == id) {
                Customer c = findCustomerById(b.customerId);
                if (c != null) {
                    printBillReceipt(b, c);
                }
                return;
            }
        }
        System.out.println("❌ Bill not found!");
    }

    static void deleteBill() {
        viewAllBills();
        System.out.print("Enter Bill ID to delete: ");
        int id = getIntInput();

        boolean removed = bills.removeIf(b -> b.id == id);
        if (removed) {
            System.out.println("✅ Bill deleted successfully!");
        } else {
            System.out.println("❌ Bill not found!");
        }
    }

    // ==================== USER MANAGEMENT ====================

    static void manageUsers() {
        while (true) {
            System.out.println("\n─── USER MANAGEMENT ───");
            System.out.println("1. View All Users");
            System.out.println("2. Add New User");
            System.out.println("3. Delete User");
            System.out.println("4. Back");
            System.out.print("Choice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1: viewAllUsers(); break;
                case 2: addUser(); break;
                case 3: deleteUser(); break;
                case 4: return;
                default: System.out.println("❌ Invalid choice!");
            }
        }
    }

    static void viewAllUsers() {
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.printf("%-5s %-15s %-20s %-10s%n",
                "ID", "Username", "Email", "Role");
        System.out.println("──────────────────────────────────────────────────────");
        for (User u : users) {
            System.out.printf("%-5d %-15s %-20s %-10s%n",
                    u.id, u.username, u.email, u.role);
        }
        System.out.println("══════════════════════════════════════════════════════");
    }

    static void addUser() {
        System.out.println("\n─── ADD NEW USER ───");
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        System.out.println("Role: 1.ADMIN  2.CUSTOMER");
        System.out.print("Choice: ");
        int roleChoice = getIntInput();
        String role = roleChoice == 1 ? "ADMIN" : "CUSTOMER";

        User newUser = new User(userIdCounter++, username, password,
                fullName, email, phone, role);
        users.add(newUser);
        System.out.println("✅ User added successfully! ID: " + newUser.id);
    }

    static void deleteUser() {
        viewAllUsers();
        System.out.print("Enter User ID to delete: ");
        int id = getIntInput();

        if (loggedInUser.id == id) {
            System.out.println("❌ Cannot delete your own account!");
            return;
        }

        boolean removed = users.removeIf(u -> u.id == id);
        if (removed) {
            System.out.println("✅ User deleted successfully!");
        } else {
            System.out.println("❌ User not found!");
        }
    }

    // ==================== CUSTOMER MENU ====================

    static void showCustomerMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         CUSTOMER DASHBOARD           ║");
        System.out.println("║  Welcome: " + loggedInUser.fullName + "          ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. View My Bills                    ║");
        System.out.println("║  2. View Bill Details                ║");
        System.out.println("║  3. View My Profile                  ║");
        System.out.println("║  4. Logout                           ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("Enter choice: ");

        int choice = getIntInput();
        switch (choice) {
            case 1: viewMyBills(); break;
            case 2: viewMyBillDetails(); break;
            case 3: viewMyProfile(); break;
            case 4:
                System.out.println("✅ Logged out successfully!");
                loggedInUser = null;
                break;
            default:
                System.out.println("❌ Invalid choice!");
        }
    }

    static void viewMyBills() {
        // Find customer linked to this user
        Customer myCustomer = null;
        for (Customer c : customers) {
            if (c.userId == loggedInUser.id) {
                myCustomer = c;
                break;
            }
        }

        if (myCustomer == null) {
            System.out.println("⚠️  No customer record found for your account!");
            return;
        }

        List<Bill> myBills = new ArrayList<>();
        for (Bill b : bills) {
            if (b.customerId == myCustomer.id) {
                myBills.add(b);
            }
        }

        if (myBills.isEmpty()) {
            System.out.println("⚠️  No bills found!");
            return;
        }

        // Stats
        long paid = myBills.stream().filter(b -> b.status.equals("PAID")).count();
        long pending = myBills.stream().filter(b -> b.status.equals("PENDING")).count();
        double totalPaid = myBills.stream()
                .filter(b -> b.status.equals("PAID"))
                .mapToDouble(b -> b.totalAmount).sum();

        System.out.println("\n─── MY BILL SUMMARY ───");
        System.out.println("Total Bills : " + myBills.size());
        System.out.println("Paid Bills  : " + paid);
        System.out.println("Pending     : " + pending);
        System.out.printf("Amount Paid : Rs.%.2f%n", totalPaid);

        System.out.println("\n════════════════════════════════════════════════════");
        System.out.printf("%-5s %-12s %-12s %-10s %-10s %-10s%n",
                "ID", "Bill No", "Month", "Units", "Amount", "Status");
        System.out.println("────────────────────────────────────────────────────");
        for (Bill b : myBills) {
            System.out.printf("%-5d %-12s %-12s %-10d %-10.2f %-10s%n",
                    b.id, b.billNumber,
                    b.billingMonth + " " + b.billingYear,
                    b.unitsConsumed, b.totalAmount, b.status);
        }
        System.out.println("════════════════════════════════════════════════════");
    }

    static void viewMyBillDetails() {
        viewMyBills();
        System.out.print("Enter Bill ID to view details: ");
        int id = getIntInput();

        for (Bill b : bills) {
            if (b.id == id) {
                Customer c = findCustomerById(b.customerId);
                if (c != null && c.userId == loggedInUser.id) {
                    printBillReceipt(b, c);
                    return;
                } else {
                    System.out.println("❌ Access denied!");
                    return;
                }
            }
        }
        System.out.println("❌ Bill not found!");
    }

    static void viewMyProfile() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║            MY PROFILE                ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║  Name      : %-23s║%n", loggedInUser.fullName);
        System.out.printf("║  Username  : %-23s║%n", loggedInUser.username);
        System.out.printf("║  Email     : %-23s║%n", loggedInUser.email);
        System.out.printf("║  Phone     : %-23s║%n", loggedInUser.phone);
        System.out.printf("║  Role      : %-23s║%n", loggedInUser.role);
        System.out.printf("║  Member Since: %-21s║%n", loggedInUser.createdAt);
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║         METER CONNECTIONS            ║");
        System.out.println("╠══════════════════════════════════════╣");
        boolean found = false;
        for (Customer c : customers) {
            if (c.userId == loggedInUser.id) {
                System.out.printf("║  Meter No  : %-23s║%n", c.meterNumber);
                System.out.printf("║  Address   : %-23s║%n", c.address);
                System.out.printf("║  Type      : %-23s║%n", c.connectionType);
                found = true;
            }
        }
        if (!found) {
            System.out.println("║  No meter connections found         ║");
        }
        System.out.println("╚══════════════════════════════════════╝");
    }

    // ==================== HELPER METHODS ====================

    static Customer findCustomerById(int id) {
        for (Customer c : customers) {
            if (c.id == id) return c;
        }
        return null;
    }

    static int getIntInput() {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("⚠️  Please enter a valid number: ");
            }
        }
    }
}
