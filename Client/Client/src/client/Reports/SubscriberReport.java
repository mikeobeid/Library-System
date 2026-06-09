package client.Reports;

import java.io.Serializable;

/**
 * The {@code SubscriberReport} class represents a report of library subscriber data including active and frozen counts,
 * as well as the date of the report.
 * This class implements {@link Serializable}, allowing objects of this type to be converted to a byte stream.
 */
public class SubscriberReport implements Serializable {
    /**
     * The date the report pertains to.
     */
    private String date;

    /**
     * The number of active subscribers on the specified date.
     */
    private int activeCount;

    /**
     * The number of frozen subscribers on the specified date.
     */
    private int frozenCount;

    /**
     * Default constructor for creating an empty {@code SubscriberReport}.
     */
    public SubscriberReport() {}

    /**
     * Constructs a {@code SubscriberReport} with the specified date, active count, and frozen count.
     *
     * @param date        The date of the report.
     * @param activeCount The number of active subscribers on the date.
     * @param frozenCount The number of frozen subscribers on the date.
     */
    public SubscriberReport(String date, int activeCount, int frozenCount) {
        this.date = date;
        this.activeCount = activeCount;
        this.frozenCount = frozenCount;
    }

    /**
     * Gets the date of the report.
     *
     * @return The date of the report.
     */
    public String getDate() {
        return date;
    }

    /**
     * Sets the date of the report.
     *
     * @param date The date to set.
     */
    public void setDate(String date) {
        this.date = date;
    }

    /**
     * Gets the number of active subscribers on the specified date.
     *
     * @return The number of active subscribers.
     */
    public int getActiveCount() {
        return activeCount;
    }

    /**
     * Sets the number of active subscribers on the specified date.
     *
     * @param activeCount The number of active subscribers to set.
     */
    public void setActiveCount(int activeCount) {
        this.activeCount = activeCount;
    }

    /**
     * Gets the number of frozen subscribers on the specified date.
     *
     * @return The number of frozen subscribers.
     */
    public int getFrozenCount() {
        return frozenCount;
    }

    /**
     * Sets the number of frozen subscribers on the specified date.
     *
     * @param frozenCount The number of frozen subscribers to set.
     */
    public void setFrozenCount(int frozenCount) {
        this.frozenCount = frozenCount;
    }
}