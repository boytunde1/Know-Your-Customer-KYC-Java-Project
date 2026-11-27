import java.time.LocalDate;
import java.util.LinkedList;

/**
 * Keeps ALL the data of the system.
 * LINKED LIST VERSION: every customer and admin is stored as ONE line of text
 * (fields separated by |) inside a LinkedList of Strings, in memory only.
 * Nothing is saved to a file, so all customers are lost when the program closes.
 *
 * Because everything is just Strings and ints, the other classes never need
 * Customer or Admin objects. They ask for a customer by its POSITION (an int) in the list.
 *
 * A customer line looks like:
 *   KYC-0001|Neo|Kgosi|71234567|123456789|A1234567|Pass@123|PENDING|||
 */
public class DataStore {

    // Where each piece of a CUSTOMER line sits (0 = first piece)
    public static final int ID = 0;
    public static final int FIRST = 1;
    public static final int LAST = 2;
    public static final int PHONE = 3;
    public static final int OMANG = 4;
    public static final int PASSPORT = 5;
    public static final int PASSWORD = 6;
    public static final int STATUS = 7;      // PENDING, APPROVED or REJECTED
    public static final int REVIEWER = 8;    // which admin approved or rejected
    public static final int DATE = 9;        // the day it was reviewed
    public static final int REMARKS = 10;    // the reason given when rejected

    // Where each piece of an ADMIN line sits
    public static final int A_USER = 0;
    public static final int A_FIRST = 1;
    public static final int A_LAST = 2;
    public static final int A_PASSWORD = 3;

    // private = nobody outside this class can touch the lists directly (encapsulation)
    private static LinkedList<String> customers = new LinkedList<>();
    private static LinkedList<String> admins = new LinkedList<>();
    private static int nextNumber = 1;           // the number the next customer ID will use

    // ===================== START =====================

    // Called once when the program starts: makes the default admin account.
    public static void start() {
        addAdmin("admin", "Default", "Admin", "Admin@123");
    }

    // ===================== CUSTOMERS =====================

    public static int customerCount() {
        return customers.size();
    }

    // Gets ONE piece of a customer, e.g. getCustomer(0, OMANG) is the first customer's Omang.
    // split("\\|", -1) cuts the line at every | (the -1 keeps empty pieces at the end).
    public static String getCustomer(int index, int field) {
        return customers.get(index).split("\\|", -1)[field];
    }

    // Changes ONE piece of a customer.
    public static void setCustomer(int index, int field, String value) {
        String[] pieces = customers.get(index).split("\\|", -1);
        pieces[field] = value;
        customers.set(index, String.join("|", pieces));
    }

    // Searches for the customer whose piece "field" equals "value".
    // Returns their position, or -1 if nobody matches. "ignore" is a position to skip
    // (used when a customer edits their own Omang). Use -1 to skip nobody.
    public static int findCustomer(int field, String value, int ignore) {
        for (int i = 0; i < customers.size(); i++) {
            if (i != ignore && getCustomer(i, field).equalsIgnoreCase(value)) {
                return i;
            }
        }
        return -1;
    }

    // Adds a new PENDING customer to the end of the list and returns the new customer ID.
    public static String addCustomer(String first, String last, String phone,
                                     String omang, String passport, String password) {
        String id = String.format("KYC-%04d", nextNumber);   // e.g. KYC-0001
        nextNumber++;
        customers.addLast(String.join("|", id, first, last, phone, omang, passport, password, "PENDING", "", "", ""));
        return id;
    }

    // A linked list simply re-links the nodes around the one we remove.
    public static void deleteCustomer(int index) {
        customers.remove(index);
    }

    // Counts how many customers have the given status.
    public static int countStatus(String status) {
        int count = 0;
        for (int i = 0; i < customers.size(); i++) {
            if (getCustomer(i, STATUS).equals(status)) {
                count++;
            }
        }
        return count;
    }

    // Records a decision: status is "APPROVED", "REJECTED" or "PENDING" (to reset).
    // The review date is today's date, except when resetting to PENDING.
    public static void review(int index, String status, String reviewer, String remarks) {
        String date = "";
        if (!status.equals("PENDING")) {
            date = LocalDate.now().toString();
        }
        setCustomer(index, STATUS, status);
        setCustomer(index, REVIEWER, reviewer);
        setCustomer(index, DATE, date);
        // The | symbol separates the pieces of a line, so keep it out of the remarks.
        setCustomer(index, REMARKS, remarks.replace("|", "-"));
    }

    // ===================== ADMINS =====================

    public static String getAdmin(int index, int field) {
        return admins.get(index).split("\\|", -1)[field];
    }

    // Returns the position of the admin with this username (ignoring capitals), or -1.
    public static int findAdmin(String username) {
        for (int i = 0; i < admins.size(); i++) {
            if (getAdmin(i, A_USER).equalsIgnoreCase(username)) {
                return i;
            }
        }
        return -1;
    }

    public static void addAdmin(String username, String first, String last, String password) {
        admins.addLast(String.join("|", username, first, last, password));
    }
}
