
package client.Reports;

import java.io.Serializable;

/**
 * Represents a report of loaned items categorized by loan category.
 * This class implements {@link Serializable} to allow the object to be serialized.
 */
public class LoanReport implements Serializable {
    /**
     * The category of the loaned items.
     */
    private String loanCategory; // Previously 'bookTitle'

    /**
     * The number of loans in the respective category.
     */
    private int loanCount;

    /**
     * Default constructor for creating an empty {@code LoanReport}.
     */
    public LoanReport() {
    }

    /**
     * Parameterized constructor for creating a {@code LoanReport} with specific attributes.
     *
     * @param loanCategory the category of the loaned items
     * @param loanCount    the number of loans in the respective category
     */
    public LoanReport(String loanCategory, int loanCount) {
        this.loanCategory = loanCategory;
        this.loanCount = loanCount;
    }

    /**
     * Gets the loan category.
     *
     * @return the category of the loaned items
     */
    public String getLoanCategory() {
        return loanCategory;
    }

    /**
     * Sets the loan category.
     *
     * @param loanCategory the category of the loaned items
     */
    public void setLoanCategory(String loanCategory) {
        this.loanCategory = loanCategory;
    }

    /**
     * Gets the loan count.
     *
     * @return the number of loans in the respective category
     */
    public int getLoanCount() {
        return loanCount;
    }

    /**
     * Sets the loan count.
     *
     * @param loanCount the number of loans in the respective category
     */
    public void setLoanCount(int loanCount) {
        this.loanCount = loanCount;
    }
}
