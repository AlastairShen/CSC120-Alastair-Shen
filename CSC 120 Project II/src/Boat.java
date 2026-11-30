import java.io.Serializable;

/**
 * Stores the information about one boat owned by the Coconut Grove Sailing
 * Club: its type, name, year of manufacture, make/model, length, purchase
 * price, and the expenses spent maintaining it. A boat also enforces the
 * Commodore's policy: the club may not spend more on a boat than it cost to
 * buy. Boats are Serializable, so the fleet can be saved to a file.
 *
 * @author  Alastair W. Shen
 * @version Nov. 30 2026
 */
public class Boat implements Serializable {

    /**
     * The two types of boat the club owns.
     */
    public enum BoatType {
        /** A sailing boat. */
        SAILING,
        /** A coach (power) boat. */
        POWER
    }//end of BoatType enum

    /** Version number of this class's saved form, so saved boats stay readable. */
    private static final long serialVersionUID = 1L;
    /** Format of one line of the fleet report. */
    private static final String REPORT_FORMAT =
            "%-7s %-20s %4d %-11s%3d' : Paid $%9.2f : Spent $%9.2f";
    /** Number of cents in a dollar, for comparing money in whole cents. */
    private static final int CENTS_PER_DOLLAR = 100;

    /** Type of boat, sailing or power. */
    private final BoatType type;
    /** Name of the boat. */
    private final String name;
    /** Year the boat was made. */
    private final int year;
    /** Make and model of the boat. */
    private final String makeModel;
    /** Length of the boat in feet. */
    private final int length;
    /** Price the club paid for the boat, in dollars. */
    private final double purchasePrice;
    /** Total spent maintaining the boat so far, in dollars. */
    private double expenses;

    /**
     * Creates a boat with placeholder values.
     */
    public Boat() {

        this(BoatType.SAILING, "No name yet.", 0, "No make/model yet.", 0, 0.0);

    }//end of default constructor

    /**
     * Creates a boat with the given information and no expenses yet.
     *
     * @param type          the type of boat, sailing or power
     * @param name          the name of the boat
     * @param year          the year the boat was made
     * @param makeModel     the make and model of the boat
     * @param length        the length of the boat in feet
     * @param purchasePrice the price the club paid for the boat
     */
    public Boat(BoatType type, String name, int year, String makeModel, int length,
                double purchasePrice) {

        this.type = type;
        this.name = name;
        this.year = year;
        this.makeModel = makeModel;
        this.length = length;
        this.purchasePrice = purchasePrice;
        this.expenses = 0.0;

    }//end of constructor

    /**
     * Returns the name of the boat.
     *
     * @return the name of the boat
     */
    public String getName() {

        return this.name;

    }//end of getName method

    /**
     * Returns the price the club paid for the boat.
     *
     * @return the purchase price, in dollars
     */
    public double getPurchasePrice() {

        return this.purchasePrice;

    }//end of getPurchasePrice method

    /**
     * Returns the total spent maintaining the boat so far.
     *
     * @return the expenses, in dollars
     */
    public double getExpenses() {

        return this.expenses;

    }//end of getExpenses method

    /**
     * Applies the Commodore's policy to a request to spend money on the
     * boat. The expense is allowed, and added to the boat's expenses, only
     * if the total expenses would not go over the purchase price.
     *
     * @param amount the amount to spend, in dollars
     * @return true if the expense was allowed, false if it was refused
     */
    public boolean authorizeExpense(double amount) {
        boolean authorized;
        long newTotalCents;

        //Work in whole cents, so tiny rounding errors in doubles do not matter
        newTotalCents = Math.round((this.expenses + amount) * CENTS_PER_DOLLAR);

        if (newTotalCents <= Math.round(this.purchasePrice * CENTS_PER_DOLLAR)) {
            //Store the new total as an exact number of cents
            this.expenses = (double) newTotalCents / CENTS_PER_DOLLAR;
            authorized = true;
        }
        else {
            authorized = false;
        }

        return authorized;

    }//end of authorizeExpense method

    /**
     * Returns the boat's line of the fleet report.
     *
     * @return the boat's information, formatted for the fleet report
     */
    @Override
    public String toString() {

        return String.format(REPORT_FORMAT, this.type, this.name, this.year,
                this.makeModel, this.length, this.purchasePrice, this.expenses);

    }//end of toString method

}//end of Boat class
