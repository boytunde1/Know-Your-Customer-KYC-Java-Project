# Digital KYC Processing System - LinkedList Version

**Important:** nothing is saved, so all customers are lost when the program closes.
Only the default admin is recreated each run.

## How to run (IntelliJ IDEA)

1. **File > Open** and choose the `KYC_LinkedList` folder.
2. If IntelliJ says _Project SDK is not defined_, click **Setup SDK** and pick any JDK 11 or newer.
3. Open `src/Main.java` and click the green **Run** arrow next to `main`.

## Default admin login

Username `admin`, password `Admin@123`

## The 5 classes

`Main`, `Portal` (parent), `CustomerPortal` and `AdminPortal` (children), `DataStore`.
