/**
 * The admin side of the system. Needs a username and password.
 * Like CustomerPortal, it "extends Portal", so it inherits all the shared methods.
 */
public class AdminPortal extends Portal {

    // Admin login. They get 3 attempts.
    public void start() {
        sectionTitle("ADMIN LOGIN");
        int attempts = 0;
        while (attempts < 3) {
            String username = readLine("   Username: ").trim();
            String password = readLine("   Password: ");
            int a = DataStore.findAdmin(username);
            if (a != -1 && DataStore.getAdmin(a, DataStore.A_PASSWORD).equals(password)) {
                dashboard(a);
                return;
            }
            attempts++;
            System.out.println("   [!] Incorrect username or password. Attempts left: " + (3 - attempts));
        }
        System.out.println("   Too many failed attempts. Returning to the main menu.");
    }

    // The menu an admin sees after logging in. "a" is the admin's position in the admin list.
    private void dashboard(int a) {
        String firstName = DataStore.getAdmin(a, DataStore.A_FIRST);
        boolean loggedIn = true;
        while (loggedIn) {
            showMenu("ADMIN DASHBOARD - Logged in as " + firstName + " " + DataStore.getAdmin(a, DataStore.A_LAST)
                            + " (" + DataStore.getAdmin(a, DataStore.A_USER) + ")",
                    "Review pending applications (approve / reject)", "View all customers",
                    "Search for a customer by Omang", "Update a customer record",
                    "Delete a customer record", "Add a new admin", "KYC summary report", "Log out");
            int choice = readChoice("   Enter your choice: ", 0, 7);
            switch (choice) {
                case 1:
                    reviewPending(a);
                    break;
                case 2:
                    sectionTitle("ALL CUSTOMERS");
                    showTable("");
                    break;
                case 3:
                    sectionTitle("SEARCH CUSTOMER");
                    int found = askForCustomer();
                    if (found != -1) {
                        showCustomer(found);
                    }
                    break;
                case 4:
                    sectionTitle("UPDATE CUSTOMER RECORD");
                    int toUpdate = askForCustomer();
                    if (toUpdate != -1) {
                        editCustomer(toUpdate, false);   // false = an admin is editing, not the customer
                    }
                    break;
                case 5:
                    deleteCustomer();
                    break;
                case 6:
                    addAdmin();
                    break;
                case 7:
                    showSummary();
                    break;
                case 0:
                    loggedIn = false;
                    System.out.println("   Logged out. Goodbye, " + firstName + "!");
                    break;
            }
        }
    }

    // Shows the pending applications and lets the admin pick one to review.
    private void reviewPending(int a) {
        while (true) {
            sectionTitle("PENDING APPLICATIONS");
            if (DataStore.countStatus("PENDING") == 0) {
                System.out.println("   No pending applications. You are all caught up!");
                return;
            }
            showTable("PENDING");
            String id = readLine("   Enter a Customer ID to review (or press Enter to go back): ").trim();
            if (id.isEmpty()) {
                return;
            }
            int c = DataStore.findCustomer(DataStore.ID, id, -1);
            if (c == -1 || !DataStore.getCustomer(c, DataStore.STATUS).equals("PENDING")) {
                System.out.println("   [!] No pending application with that ID.");
            } else {
                reviewOne(c, a);
            }
        }
    }

    // Approve or reject ONE customer. The admin's username and name are saved with the
    // decision so we always know WHO decided.
    private void reviewOne(int c, int a) {
        showCustomer(c);
        String reviewer = DataStore.getAdmin(a, DataStore.A_USER) + " ("
                + DataStore.getAdmin(a, DataStore.A_FIRST) + " " + DataStore.getAdmin(a, DataStore.A_LAST) + ")";
        String name = DataStore.getCustomer(c, DataStore.FIRST) + " " + DataStore.getCustomer(c, DataStore.LAST);
        showMenu("Decision", "Approve", "Reject", "Cancel");
        int choice = readChoice("   Enter your choice: ", 0, 2);
        if (choice == 1) {
            DataStore.review(c, "APPROVED", reviewer, "");
            System.out.println("   [OK] " + name + " approved by " + DataStore.getAdmin(a, DataStore.A_USER) + ".");
        } else if (choice == 2) {
            String reason = readLine("   Reason for rejection: ").trim();
            DataStore.review(c, "REJECTED", reviewer, reason);
            System.out.println("   [OK] " + name + " rejected by " + DataStore.getAdmin(a, DataStore.A_USER) + ".");
        }
    }

    // Asks for an Omang number and returns that customer's position, or -1 if not found.
    private int askForCustomer() {
        String omang = readLine("   Customer's Omang number: ").trim();
        int c = DataStore.findCustomer(DataStore.OMANG, omang, -1);
        if (c == -1) {
            System.out.println("   [!] No customer found with that Omang number.");
        }
        return c;
    }

    private void deleteCustomer() {
        sectionTitle("DELETE CUSTOMER RECORD");
        int c = askForCustomer();
        if (c != -1) {
            showCustomer(c);
            if (readYesNo("   Permanently delete this record? (yes/no): ")) {
                DataStore.deleteCustomer(c);
                System.out.println("   [OK] Record deleted.");
            } else {
                System.out.println("   Cancelled. Nothing was deleted.");
            }
        }
    }

    private void addAdmin() {
        sectionTitle("ADD A NEW ADMIN");
        String username = readValid("   New username (4-15 letters/digits/_): ", "Username");
        if (DataStore.findAdmin(username) != -1) {
            System.out.println("   [!] That username is already taken.");
            return;
        }
        String firstName = readValid("   First name: ", "First name");
        String lastName = readValid("   Last name : ", "Last name");
        String password = readNewPassword();
        DataStore.addAdmin(username, firstName, lastName, password);
        System.out.println("   [OK] Admin '" + username + "' created.");
    }

    // Counts the customers by status and prints the approval rate.
    private void showSummary() {
        sectionTitle("KYC SUMMARY REPORT");
        int approved = DataStore.countStatus("APPROVED");
        int rejected = DataStore.countStatus("REJECTED");
        System.out.println("   Total customers : " + DataStore.customerCount());
        System.out.println("   Pending         : " + DataStore.countStatus("PENDING"));
        System.out.println("   Approved        : " + approved);
        System.out.println("   Rejected        : " + rejected);
        if (approved + rejected > 0) {
            double rate = approved * 100.0 / (approved + rejected);
            System.out.println("   Approval rate   : " + String.format("%.1f", rate) + "% of reviewed applications");
        } else {
            System.out.println("   Approval rate   : n/a (nothing reviewed yet)");
        }
    }
}
