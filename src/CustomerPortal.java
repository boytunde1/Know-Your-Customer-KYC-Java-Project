/**
 * The customer side of the system: apply, log in, view, update, delete.
 * "extends Portal" = this class is a CHILD of Portal (inheritance), so it can use
 * readLine(), showMenu(), showCustomer(), editCustomer() and the others directly.
 */
public class CustomerPortal extends Portal {

    // Shows the welcome menu until the customer chooses to go back.
    public void start() {
        boolean back = false;
        while (!back) {
            showMenu("CUSTOMER PORTAL - Welcome!", "Apply for KYC (new customer)",
                    "Log in to check my application", "Back to main menu");
            int choice = readChoice("   Enter your choice: ", 0, 2);
            if (choice == 1) {
                apply();
            } else if (choice == 2) {
                login();
            } else {
                back = true;
            }
        }
    }

    // A new customer fills in their details. Every answer is checked as they type it.
    private void apply() {
        sectionTitle("KYC APPLICATION");
        System.out.println("   Please enter your details. Every field is checked as you type.");
        System.out.println();

        String firstName = readValid("   First name: ", "First name");
        String lastName = readValid("   Last name : ", "Last name");
        String phone = readValid("   Phone number (8 digits): ", "Phone number");
        String omang = readUniqueOmang(-1);          // -1 = nobody to ignore, it is a new customer
        String passport = readUniquePassport(-1);
        String password = readNewPassword();

        String id = DataStore.addCustomer(firstName, lastName, phone, omang, passport, password);
        System.out.println();
        System.out.println("   [OK] Application submitted successfully!");
        System.out.println("   Your Customer ID is " + id + ". Log in with your Omang number");
        System.out.println("   and password to check whether you have been approved.");
    }

    // Customers log in with their Omang number and password. They get 3 attempts.
    private void login() {
        sectionTitle("CUSTOMER LOGIN");
        int attempts = 0;
        while (attempts < 3) {
            String omang = readLine("   Omang number: ").trim();
            String password = readLine("   Password    : ");
            int c = DataStore.findCustomer(DataStore.OMANG, omang, -1);
            if (c != -1 && DataStore.getCustomer(c, DataStore.PASSWORD).equals(password)) {
                dashboard(c);
                return;
            }
            attempts++;
            System.out.println("   [!] Incorrect Omang or password. Attempts left: " + (3 - attempts));
        }
        System.out.println("   Too many failed attempts. Returning to the menu.");
    }

    // The menu a customer sees after logging in. "c" is their position in the list.
    private void dashboard(int c) {
        boolean loggedIn = true;
        while (loggedIn) {
            showMenu("Hello, " + DataStore.getCustomer(c, DataStore.FIRST) + "! What would you like to do?",
                    "View my profile and KYC status", "Update my details", "Delete my account", "Log out");
            int choice = readChoice("   Enter your choice: ", 0, 3);
            if (choice == 1) {
                sectionTitle("MY PROFILE");
                showCustomer(c);
                showStatusMessage(c);
            } else if (choice == 2) {
                editCustomer(c, true);
            } else if (choice == 3) {
                loggedIn = !deleteOwnAccount(c);     // if the account was deleted, we log out
            } else {
                loggedIn = false;
                System.out.println("   You have been logged out. See you soon!");
            }
        }
    }

    // Tells the customer in plain words what their status means.
    private void showStatusMessage(int c) {
        String status = DataStore.getCustomer(c, DataStore.STATUS);
        System.out.println();
        if (status.equals("APPROVED")) {
            System.out.println("   >> GOOD NEWS! Your KYC application has been APPROVED by "
                    + DataStore.getCustomer(c, DataStore.REVIEWER) + ".");
        } else if (status.equals("REJECTED")) {
            System.out.println("   >> Your KYC application was NOT approved. Please check the remarks");
            System.out.println("      above, update your details and your application will be reviewed again.");
        } else {
            System.out.println("   >> Your application is PENDING. An admin will review it soon.");
        }
    }

    // Asks for the password and a yes/no before deleting. Returns true if it was deleted.
    private boolean deleteOwnAccount(int c) {
        System.out.println("   [!] This will permanently delete your KYC record.");
        String password = readLine("   Enter your password to confirm: ");
        if (!password.equals(DataStore.getCustomer(c, DataStore.PASSWORD))) {
            System.out.println("   [!] Wrong password. Nothing was deleted.");
            return false;
        }
        if (readYesNo("   Are you sure? (yes/no): ")) {
            DataStore.deleteCustomer(c);
            System.out.println("   [OK] Your account has been deleted.");
            return true;
        }
        System.out.println("   Cancelled. Your account is safe.");
        return false;
    }
}
