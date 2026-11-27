import java.util.Scanner;

/**
 * PARENT CLASS (inheritance).
 * CustomerPortal and AdminPortal both "extend" this class, so they get all the
 * methods below for free: reading from the keyboard, checking what the user typed,
 * and printing menus/tables. We write them once instead of twice.
 */
public class Portal {

    // Lines used to draw the banners (protected = this class and its children can use them)
    protected static final String LINE = "==================================================================";
    protected static final String THIN = "------------------------------------------------------------------";

    // Symbols allowed in a password ( | is left out because it separates fields in a record)
    private static final String SYMBOLS = "!@#$%^&*()_+-=?.,";

    // One Scanner shared by the whole program (static), because two Scanners
    // reading the keyboard at the same time can lose input.
    private static Scanner scanner = new Scanner(System.in);

    // ===================== PRINTING =====================

    // Prints a title between two lines.
    public void sectionTitle(String title) {
        System.out.println();
        System.out.println(LINE);
        System.out.println("   " + title);
        System.out.println(LINE);
    }

    // Prints a menu. "String..." means we can pass any number of texts.
    // The options are numbered 1, 2, 3... and the LAST text is always option [0].
    public void showMenu(String title, String... options) {
        System.out.println();
        System.out.println("   " + title);
        System.out.println(THIN);
        for (int i = 0; i < options.length - 1; i++) {
            System.out.println("   [" + (i + 1) + "] " + options[i]);
        }
        System.out.println("   [0] " + options[options.length - 1]);
        System.out.println(THIN);
    }

    // Prints everything about ONE customer. "c" is the customer's position in the list.
    public void showCustomer(int c) {
        System.out.println(THIN);
        System.out.println("   Customer ID  : " + DataStore.getCustomer(c, DataStore.ID));
        System.out.println("   Name         : " + DataStore.getCustomer(c, DataStore.FIRST)
                + " " + DataStore.getCustomer(c, DataStore.LAST));
        System.out.println("   Phone        : " + DataStore.getCustomer(c, DataStore.PHONE));
        System.out.println("   Omang        : " + DataStore.getCustomer(c, DataStore.OMANG));
        String passport = DataStore.getCustomer(c, DataStore.PASSPORT);
        if (passport.isEmpty()) {
            passport = "(none)";
        }
        System.out.println("   Passport     : " + passport);
        String status = DataStore.getCustomer(c, DataStore.STATUS);
        System.out.println("   KYC status   : " + status);
        if (status.equals("PENDING")) {
            System.out.println("   Reviewed by  : (not yet reviewed)");
        } else {
            System.out.println("   Reviewed by  : " + DataStore.getCustomer(c, DataStore.REVIEWER));
            System.out.println("   Review date  : " + DataStore.getCustomer(c, DataStore.DATE));
        }
        String remarks = DataStore.getCustomer(c, DataStore.REMARKS);
        if (!remarks.isEmpty()) {
            System.out.println("   Remarks      : " + remarks);
        }
        System.out.println(THIN);
    }

    // Prints a table of customers. Pass "PENDING", "APPROVED" or "REJECTED" to show only
    // that status, or "" (empty text) to show everybody.
    public void showTable(String status) {
        System.out.println(THIN);
        System.out.println(String.format("   %-9s %-22s %-10s %-9s %-20s",
                "ID", "NAME", "OMANG", "STATUS", "REVIEWED BY"));
        System.out.println(THIN);
        int shown = 0;
        for (int c = 0; c < DataStore.customerCount(); c++) {
            String customerStatus = DataStore.getCustomer(c, DataStore.STATUS);
            if (status.isEmpty() || customerStatus.equals(status)) {
                String name = DataStore.getCustomer(c, DataStore.FIRST) + " " + DataStore.getCustomer(c, DataStore.LAST);
                // The reviewer is saved like "admin (Default Admin)". Show only the first word.
                String reviewer = DataStore.getCustomer(c, DataStore.REVIEWER);
                if (reviewer.isEmpty()) {
                    reviewer = "-";
                } else {
                    reviewer = reviewer.split(" ")[0];
                }
                // %-22.22s means "left-aligned and cut off after 22 characters"
                System.out.println(String.format("   %-9s %-22.22s %-10s %-9s %-20.20s",
                        DataStore.getCustomer(c, DataStore.ID), name,
                        DataStore.getCustomer(c, DataStore.OMANG), customerStatus, reviewer));
                shown++;
            }
        }
        System.out.println(THIN);
        System.out.println("   Total shown: " + shown);
    }

    // ===================== READING FROM THE KEYBOARD =====================

    // Shows the prompt and returns whatever the user typed.
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    // Keeps asking until the user types a whole number between min and max.
    public int readChoice(String prompt, int min, int max) {
        while (true) {
            try {
                int choice = Integer.parseInt(readLine(prompt).trim());
                if (choice >= min && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException e) {
                // the user typed letters instead of a number, so we fall through to the message
            }
            System.out.println("   [!] Please enter a number from " + min + " to " + max + ".");
        }
    }

    // Keeps asking until the user types yes or no. Returns true for yes.
    public boolean readYesNo(String prompt) {
        while (true) {
            String text = readLine(prompt).trim().toLowerCase();
            if (text.equals("y") || text.equals("yes")) {
                return true;
            }
            if (text.equals("n") || text.equals("no")) {
                return false;
            }
            System.out.println("   [!] Please type yes or no.");
        }
    }

    // Reads ONE value and keeps asking until it passes the right check.
    // "label" says what we are reading: "First name", "Last name", "Phone number",
    // "Omang number", "Passport number" or "Username".
    public String readValid(String prompt, String label) {
        while (true) {
            String text = readLine(prompt).trim();
            // Spaces are allowed in names only, so remove them from numbers (e.g. "7123 4567")
            if (label.equals("Phone number") || label.equals("Omang number") || label.equals("Passport number")) {
                text = text.replace(" ", "");
            }
            if (label.equals("Passport number")) {
                text = text.toUpperCase();
            }
            if (label.equals("Username")) {
                text = text.toLowerCase();
            }

            // Each check returns "" when the text is fine, or a message saying what is wrong.
            String error;
            if (label.equals("Phone number")) {
                error = checkDigits(text, label, 8);
            } else if (label.equals("Omang number")) {
                error = checkDigits(text, label, 9);
            } else if (label.equals("Passport number")) {
                error = checkPassport(text);
            } else if (label.equals("Username")) {
                error = checkUsername(text);
            } else {
                error = checkName(text, label);
            }

            if (error.isEmpty()) {
                return text;
            }
            System.out.println("   [!] " + error);
        }
    }

    // Asks for an Omang that is valid AND not used by another customer.
    // "ignore" is the position of the customer being edited (so they don't clash with
    // themselves). Use -1 when nobody should be ignored.
    public String readUniqueOmang(int ignore) {
        while (true) {
            String omang = readValid("   Omang number (9 digits): ", "Omang number");
            if (DataStore.findCustomer(DataStore.OMANG, omang, ignore) == -1) {
                return omang;
            }
            System.out.println("   [!] That Omang number is already registered. Each Omang can only be used once.");
        }
    }

    // Same idea for the passport. It is optional, so pressing Enter returns "".
    public String readUniquePassport(int ignore) {
        while (true) {
            String passport = readValid("   Passport number (press Enter to skip): ", "Passport number");
            if (passport.isEmpty() || DataStore.findCustomer(DataStore.PASSPORT, passport, ignore) == -1) {
                return passport;
            }
            System.out.println("   [!] That passport number is already registered. Each passport can only be used once.");
        }
    }

    // Asks for a new password twice and only accepts it when it is strong and both match.
    public String readNewPassword() {
        System.out.println("   Password rules: at least 8 characters, with an uppercase letter,");
        System.out.println("   a lowercase letter, a number and a symbol (" + SYMBOLS + ")");
        while (true) {
            String password = readLine("   Create password : ");
            String error = checkPassword(password);
            if (!error.isEmpty()) {
                System.out.println("   [!] " + error);
            } else if (readLine("   Confirm password: ").equals(password)) {
                return password;
            } else {
                System.out.println("   [!] The passwords do not match. Please try again.");
            }
        }
    }

    // ===================== CHECKING WHAT THE USER TYPED =====================
    // These return "" if the text is fine, otherwise a message explaining the problem.

    private String checkName(String text, String label) {
        if (text.length() < 2 || text.length() > 30) {
            return label + " must be between 2 and 30 characters.";
        }
        // \\p{L} means "any letter". So letters, spaces, hyphens and apostrophes only.
        if (!text.matches("[\\p{L} '\\-]+")) {
            return label + " can only contain letters, spaces, hyphens and apostrophes. No numbers or symbols.";
        }
        return "";
    }

    // Used for the phone number (8 digits) and the Omang (9 digits).
    private String checkDigits(String text, String label, int length) {
        if (text.isEmpty()) {
            return label + " cannot be empty.";
        }
        if (!text.matches("[0-9]+")) {
            return label + " must contain digits only (0-9).";
        }
        if (text.length() != length) {
            return label + " must be exactly " + length + " digits (you entered " + text.length() + ").";
        }
        return "";
    }

    private String checkPassport(String text) {
        if (text.isEmpty()) {
            return "";   // the passport is optional, so empty is fine
        }
        if (!text.matches("[A-Z0-9]+")) {
            return "Passport number can only contain letters and digits.";
        }
        if (text.length() < 6 || text.length() > 9) {
            return "Passport number must be 6 to 9 characters (you entered " + text.length() + ").";
        }
        return "";
    }

    private String checkUsername(String text) {
        if (text.length() < 4 || text.length() > 15) {
            return "Username must be 4 to 15 characters.";
        }
        if (!text.matches("[a-z0-9_]+")) {
            return "Username can only contain letters, digits and underscores.";
        }
        return "";
    }

    private String checkPassword(String password) {
        if (password.length() < 8) {
            return "Password is too weak: it must be at least 8 characters (you entered " + password.length() + ").";
        }
        // Look at every character and remember which kinds we have seen.
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSymbol = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (SYMBOLS.indexOf(c) >= 0) {
                hasSymbol = true;
            } else {
                return "Password contains an unsupported character '" + c + "'. Use letters, digits and these symbols: " + SYMBOLS;
            }
        }
        if (!hasUpper) {
            return "Password needs at least one UPPERCASE letter.";
        }
        if (!hasLower) {
            return "Password needs at least one lowercase letter.";
        }
        if (!hasDigit) {
            return "Password needs at least one number.";
        }
        if (!hasSymbol) {
            return "Password needs at least one symbol (" + SYMBOLS + ").";
        }
        return "";
    }

    // ===================== UPDATING A CUSTOMER =====================

    // The "update details" screen. Both the customer (their own record) and the admin
    // (any record) use it, so it lives in the parent class.
    // customerEditing = true when a customer edits their own record: changing their
    // name, Omang or passport then sends the application back to PENDING.
    public void editCustomer(int c, boolean customerEditing) {
        boolean done = false;
        while (!done) {
            sectionTitle("UPDATE DETAILS");
            showCustomer(c);
            showMenu("What would you like to change?", "First name", "Last name", "Phone number",
                    "Omang number", "Passport number", "Password", "Done");
            int choice = readChoice("   Enter your choice: ", 0, 6);
            boolean identityChanged = false;

            switch (choice) {
                case 1:
                    DataStore.setCustomer(c, DataStore.FIRST, readValid("   New first name: ", "First name"));
                    identityChanged = true;
                    break;
                case 2:
                    DataStore.setCustomer(c, DataStore.LAST, readValid("   New last name: ", "Last name"));
                    identityChanged = true;
                    break;
                case 3:
                    DataStore.setCustomer(c, DataStore.PHONE, readValid("   New phone number (8 digits): ", "Phone number"));
                    break;
                case 4:
                    DataStore.setCustomer(c, DataStore.OMANG, readUniqueOmang(c));
                    identityChanged = true;
                    break;
                case 5:
                    DataStore.setCustomer(c, DataStore.PASSPORT, readUniquePassport(c));
                    identityChanged = true;
                    break;
                case 6:
                    DataStore.setCustomer(c, DataStore.PASSWORD, readNewPassword());
                    break;
                case 0:
                    done = true;
                    break;
            }

            if (choice != 0) {
                if (identityChanged && customerEditing && !DataStore.getCustomer(c, DataStore.STATUS).equals("PENDING")) {
                    DataStore.review(c, "PENDING", "", "");
                    System.out.println("   [i] Identity details changed, so your application is back to PENDING for re-approval.");
                }
                System.out.println("   [OK] Details updated.");
            }
        }
    }
}
