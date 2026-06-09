package models;

import java.io.Serializable;
/**
 * The {@code LoanReport} class represents a loan status report in a library system.
 * It is {@link Serializable} for persistence and data transfer.
 */
public class LoanReport implements Serializable {
    /**
     * The category of the loan associated with a subscriber or item.
     * This may represent different loan types (e.g., "Short-term", "Long-term", "Reference-only").
     */
    private final String loanCategory;

    /**
     * The number of loans associated with the category or subscriber.
     * This value can change as loans are added or removed.
     */
    private int loanCount;

    /**
     * Constructs a {@code LoanReport} object with a specified loan category and loan count.
     *
     * @param loanCategory the category of the loan (e.g., books, magazines)
     * @param loanCount    the number of loans in the specified category
     */
    public LoanReport(String loanCategory, int loanCount) {
        this.loanCategory = loanCategory;
        this.loanCount = loanCount;
    }

    /**
     * Gets the loan category.
     *
     * @return the loan category
     */
    public String getLoanCategory() {
        return loanCategory;
    }


    /**
     * Sets the loan category.
     *
     * @param loanCategory the loan category to set
     */
    public void setLoanCategory(String loanCategory) {
    }

    /**
     * Gets the loan count.
     *
     * @return the loan count
     */
    public int getLoanCount() {
        return loanCount;
    }

    /**
     * Sets the loan count.
     *
     * @param loanCount the loan count to set
     */
    public void setLoanCount(int loanCount) {
        this.loanCount = loanCount;

    }
}
