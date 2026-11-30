import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Tracks the costs of the sailing boats and coach (power) boats owned by the
 * Coconut Grove Sailing Club. On the first run the fleet is read from a .csv
 * file named on the command line; on later runs it is read from FleetData.db.
 * A menu lets the user print the fleet, add a boat, remove a boat, and
 * request to spend money on a boat, subject to the Commodore's policy. On
 * exit the fleet is saved to FleetData.db in serialized form.
 *
 * @author  Alastair W. Shen
 * @version Nov. 30 2026
 */
public class FleetManagement {

    /** Keyboard input; the only Scanner on the keyboard in the program. */
    private static final Scanner keyboard = new Scanner(System.in);

    /** Name of the file the fleet is saved to and loaded from. */
    private static final String DB_FILE_NAME = "FleetData.db";
    /** Character that separates the values in a .csv line. */
    private static final String CSV_SEPARATOR = ",";

    /** Position of the boat type in a .csv line. */
    private static final int TYPE_FIELD = 0;
    /** Position of the boat name in a .csv line. */
    private static final int NAME_FIELD = 1;
    /** Position of the year of manufacture in a .csv line. */
    private static final int YEAR_FIELD = 2;
    /** Position of the make/model in a .csv line. */
    private static final int MAKE_MODEL_FIELD = 3;
    /** Position of the length in a .csv line. */
    private static final int LENGTH_FIELD = 4;
    /** Position of the purchase price in a .csv line. */
    private static final int PRICE_FIELD = 5;

    /** Menu option to print the fleet. */
    private static final char PRINT = 'P';
    /** Menu option to add a boat. */
    private static final char ADD = 'A';
    /** Menu option to remove a boat. */
    private static final char REMOVE = 'R';
    /** Menu option to request an expense. */
    private static final char EXPENSE = 'E';
    /** Menu option to exit. */
    private static final char EXIT = 'X';

    /** Returned by findBoat when no boat has the name. */
    private static final int NOT_FOUND = -1;
    /** Format for every prompt, so all the colons line up. */
    private static final String PROMPT_FORMAT = "%-44s: ";
    /** Spaces at the start of each line of the fleet report. */
    private static final String REPORT_INDENT = "    ";
    /** Format of the totals line of the fleet report. */
    private static final String TOTAL_FORMAT = "%-49s : Paid $%9.2f : Spent $%9.2f";

    /**
     * Runs the program: loads the fleet, runs the menu until the user exits,
     * then saves the fleet.
     *
     * @param args the name of the .csv file to load the fleet from on the
     *             first run; nothing on later runs
     */
    public static void main(String[] args) {
        ArrayList<Boat> fleet;

        System.out.println("Welcome to the Fleet Management System");
        System.out.println("--------------------------------------");

        //Load from the .csv file if one was named on the command line, otherwise the .db file
        if (args.length > 0) {
            fleet = loadFleetFromCSV(args[0]);
        }
        else {
            fleet = loadFleetFromDB();
        }

        runMenu(fleet);
        saveFleetToDB(fleet);

        System.out.println();
        System.out.println("Exiting the Fleet Management System");

    }//end of main method

    /**
     * Reads the fleet from a .csv text file, one boat per line.
     *
     * @param fileName the name of the .csv file
     * @return the fleet read from the file, or an empty fleet if the file
     *         cannot be opened
     */
    private static ArrayList<Boat> loadFleetFromCSV(String fileName) {
        ArrayList<Boat> fleet;
        String csvLine;

        fleet = new ArrayList<>();

        //Both are closed automatically at the end of the try
        try (FileInputStream fileIn = new FileInputStream(fileName);
             Scanner csvFile = new Scanner(fileIn)) {
            while (csvFile.hasNextLine()) {
                csvLine = csvFile.nextLine();

                //Skip any blank lines, such as one at the end of the file
                if (!csvLine.isBlank()) {
                    fleet.add(parseBoat(csvLine));
                }
            }
        }
        catch (FileNotFoundException exception) {
            System.out.println("Cannot open " + fileName + ", starting with an empty fleet");
        }
        catch (IOException exception) {
            System.out.println("Cannot read " + fileName + ", starting with an empty fleet");
        }

        return fleet;

    }//end of loadFleetFromCSV method

    /**
     * Reads the fleet from FleetData.db, where it was saved as one object.
     *
     * @return the fleet read from the file, or an empty fleet if the file
     *         cannot be read
     */
    @SuppressWarnings("unchecked")
    private static ArrayList<Boat> loadFleetFromDB() {
        ArrayList<Boat> fleet;

        //Both are closed automatically at the end of the try
        try (FileInputStream fileIn = new FileInputStream(DB_FILE_NAME);
             ObjectInputStream objectIn = new ObjectInputStream(fileIn)) {
            //The whole fleet was saved as one object, so read it in one shot
            fleet = (ArrayList<Boat>) objectIn.readObject();
        }
        catch (IOException exception) {
            System.out.println("Cannot read " + DB_FILE_NAME + ", starting with an empty fleet");
            fleet = new ArrayList<>();
        }
        catch (ClassNotFoundException exception) {
            System.out.println("No fleet in " + DB_FILE_NAME + ", starting with an empty fleet");
            fleet = new ArrayList<>();
        }

        return fleet;

    }//end of loadFleetFromDB method

    /**
     * Saves the fleet to FleetData.db as one object.
     *
     * @param fleet the fleet to save
     */
    private static void saveFleetToDB(ArrayList<Boat> fleet) {

        //Both are closed automatically at the end of the try
        try (FileOutputStream fileOut = new FileOutputStream(DB_FILE_NAME);
             ObjectOutputStream objectOut = new ObjectOutputStream(fileOut)) {
            //Save the whole fleet as one object, in one shot
            objectOut.writeObject(fleet);
        }
        catch (IOException exception) {
            System.out.println("Cannot save the fleet to " + DB_FILE_NAME);
        }

    }//end of saveFleetToDB method

    /**
     * Creates a boat from one line in .csv format:
     * type,name,year,make/model,length,purchase price
     *
     * @param csvLine the boat's information in .csv format
     * @return the boat described by the line
     */
    private static Boat parseBoat(String csvLine) {
        String[] fields;
        Boat.BoatType type;
        String name;
        int year;
        String makeModel;
        int length;
        double purchasePrice;

        //Split the line at the commas, then convert each value to its data type
        fields = csvLine.split(CSV_SEPARATOR);
        type = Boat.BoatType.valueOf(fields[TYPE_FIELD].trim().toUpperCase());
        name = fields[NAME_FIELD].trim();
        year = Integer.parseInt(fields[YEAR_FIELD].trim());
        makeModel = fields[MAKE_MODEL_FIELD].trim();
        length = Integer.parseInt(fields[LENGTH_FIELD].trim());
        purchasePrice = Double.parseDouble(fields[PRICE_FIELD].trim());

        return new Boat(type, name, year, makeModel, length, purchasePrice);

    }//end of parseBoat method

    /**
     * Repeatedly offers the menu and carries out the chosen option, until
     * the user chooses to exit.
     *
     * @param fleet the club's boats
     */
    private static void runMenu(ArrayList<Boat> fleet) {
        char option;

        do {
            System.out.println();
            option = inputMenuOption();

            if (option == PRINT) {
                printFleet(fleet);
            }
            else if (option == ADD) {
                addBoat(fleet);
            }
            else if (option == REMOVE) {
                removeBoat(fleet);
            }
            else if (option == EXPENSE) {
                requestExpense(fleet);
            }
            //EXIT needs no action here; the loop condition ends the menu
        } while (option != EXIT);

    }//end of runMenu method

    /**
     * Reads a menu option, asking again until it is P, A, R, E, or X (in
     * either case).
     *
     * @return the menu option, in upper case
     */
    private static char inputMenuOption() {
        char option;

        System.out.printf(PROMPT_FORMAT, "(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it");
        option = Character.toUpperCase(keyboard.next().charAt(0));
        //Discard the rest of the line, so the next nextLine() starts fresh
        keyboard.nextLine();

        while (option != PRINT && option != ADD && option != REMOVE && option != EXPENSE
                && option != EXIT) {
            System.out.println("Invalid menu option, try again");
            System.out.printf(PROMPT_FORMAT, "(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it");
            option = Character.toUpperCase(keyboard.next().charAt(0));
            keyboard.nextLine();
        }

        return option;

    }//end of inputMenuOption method

    /**
     * Prints the fleet report: one line per boat, then the totals.
     *
     * @param fleet the club's boats
     */
    private static void printFleet(ArrayList<Boat> fleet) {
        double totalPaid;
        double totalSpent;
        int index;

        totalPaid = 0.0;
        totalSpent = 0.0;

        System.out.println();
        System.out.println("Fleet report:");

        //Print each boat, adding up the totals along the way
        for (index = 0; index < fleet.size(); index++) {
            System.out.println(REPORT_INDENT + fleet.get(index));
            totalPaid = totalPaid + fleet.get(index).getPurchasePrice();
            totalSpent = totalSpent + fleet.get(index).getExpenses();
        }

        System.out.println(REPORT_INDENT + String.format(TOTAL_FORMAT, "Total", totalPaid,
                totalSpent));

    }//end of printFleet method

    /**
     * Reads a new boat in .csv format and adds it to the fleet.
     *
     * @param fleet the club's boats
     */
    private static void addBoat(ArrayList<Boat> fleet) {
        String csvLine;

        System.out.printf(PROMPT_FORMAT, "Please enter the new boat CSV data");
        csvLine = keyboard.nextLine();
        fleet.add(parseBoat(csvLine));

    }//end of addBoat method

    /**
     * Reads a boat name and removes that boat from the fleet.
     *
     * @param fleet the club's boats
     */
    private static void removeBoat(ArrayList<Boat> fleet) {
        String name;
        int index;

        System.out.printf(PROMPT_FORMAT, "Which boat do you want to remove?");
        name = keyboard.nextLine().trim();
        index = findBoat(fleet, name);

        if (index == NOT_FOUND) {
            System.out.println("Cannot find boat " + name);
        }
        else {
            fleet.remove(index);
        }

    }//end of removeBoat method

    /**
     * Reads a boat name and an amount, and asks the boat to authorize the
     * expense under the Commodore's policy.
     *
     * @param fleet the club's boats
     */
    private static void requestExpense(ArrayList<Boat> fleet) {
        String name;
        int index;
        Boat boat;
        double amount;

        System.out.printf(PROMPT_FORMAT, "Which boat do you want to spend on?");
        name = keyboard.nextLine().trim();
        index = findBoat(fleet, name);

        if (index == NOT_FOUND) {
            System.out.println("Cannot find boat " + name);
        }
        else {
            boat = fleet.get(index);
            System.out.printf(PROMPT_FORMAT, "How much do you want to spend?");
            amount = keyboard.nextDouble();
            keyboard.nextLine();

            //The boat decides, following the Commodore's policy
            if (boat.authorizeExpense(amount)) {
                System.out.printf("Expense authorized, $%.2f spent.%n", boat.getExpenses());
            }
            else {
                System.out.printf("Expense not permitted, only $%.2f left to spend.%n",
                        boat.getPurchasePrice() - boat.getExpenses());
            }
        }

    }//end of requestExpense method

    /**
     * Finds the boat with the given name, ignoring case.
     *
     * @param fleet the club's boats
     * @param name  the name to look for
     * @return the position of the boat in the fleet, or NOT_FOUND if no boat
     *         has that name
     */
    private static int findBoat(ArrayList<Boat> fleet, String name) {
        int foundIndex;
        int index;

        //Stop at the first boat whose name matches
        foundIndex = NOT_FOUND;
        for (index = 0; index < fleet.size() && foundIndex == NOT_FOUND; index++) {
            if (fleet.get(index).getName().equalsIgnoreCase(name)) {
                foundIndex = index;
            }
        }

        return foundIndex;

    }//end of findBoat method

}//end of FleetManagement class
