/**
 * Starting point of the Digital KYC Processing System.
 */
public class Main {

    public static void main(String[] args) {
        DataStore.start();   // create the default admin account

        // A plain Portal object is only used here for its menu and keyboard methods.
        Portal portal = new Portal();
        CustomerPortal customerPortal = new CustomerPortal();
        AdminPortal adminPortal = new AdminPortal();

        System.out.println();
        System.out.println("==================================================================");
        System.out.println("      WELCOME TO THE DIGITAL KYC PROCESSING SYSTEM");
        System.out.println("      Know Your Customer  |  Fast  |  Secure  |  Simple");
        System.out.println("==================================================================");

        boolean running = true;
        while (running) {
            portal.showMenu("MAIN MENU", "Customer Portal   (apply for KYC / check my status)",
                    "Admin Portal      (staff login required)", "Exit");
            int choice = portal.readChoice("   Enter your choice: ", 0, 2);
            if (choice == 1) {
                customerPortal.start();
            } else if (choice == 2) {
                adminPortal.start();
            } else {
                running = false;
            }
        }

        System.out.println();
        System.out.println("      Thank you for using the KYC system. Goodbye!");
    }
}
