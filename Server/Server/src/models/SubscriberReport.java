package models;

import java.io.Serializable;

/**
 * Represents a report with subscriber activity details.
 * This class encapsulates data about the number of active and frozen subscribers on a specific date.
 * Implements {@link Serializable} to allow object serialization.
 */
public class SubscriberReport implements Serializable {

    /**
     * The date for which the report is generated.
     */
    private String date;

    /**
     * The number of active subscribers on the given date.
     */
    private int activeCount;

    /**
     * The number of frozen subscribers on the given date.
     */
    private int frozenCount;

    /**
     * Constructor to initialize the subscriber report with specified details.
     *
     * @param date        the date for the report
     * @param activeCount the number of active subscribers
     * @param frozenCount the number of frozen subscribers
     */
    public SubscriberReport(String date, int activeCount, int frozenCount) {
        this.date = date;
        this.activeCount = activeCount;
        this.frozenCount = frozenCount;
    }

    /**
     * Retrieves the date of the report.
     *
     * @return the date of the report
     */
    public String getDate() {
        return date;
    }

    /**
     * Sets the date of the report.
     *
     * @param date the date to be set for the report
     */
    public void setDate(String date) {
        this.date = date;
    }

    /**
     * Retrieves the number of active subscribers.
     *
     * @return the count of active subscribers
     */
    public int getActiveCount() {
        return activeCount;
    }

    /**
     * Sets the number of active subscribers.
     *
     * @param activeCount the number of active subscribers to set
     */
    public void setActiveCount(int activeCount) {
        this.activeCount = activeCount;
    }

    /**
     * Retrieves the number of frozen subscribers.
     *
     * @return the count of frozen subscribers
     */
    public int getFrozenCount() {
        return frozenCount;
    }

    /**
     * Sets the number of frozen subscribers.
     *
     * @param frozenCount the number of frozen subscribers to set
     */
    public void setFrozenCount(int frozenCount) {
        this.frozenCount = frozenCount;
    }
}
