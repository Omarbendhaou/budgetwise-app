package com.budgetwise.rule;

import com.budgetwise.model.Alert;

/**
 * Observer interface for listening to real-time financial alerts and anomaly notifications.
 * Demonstrates the Gang-of-Four Observer Design Pattern.
 */
@FunctionalInterface
public interface AlertListener {

    /**
     * Callback invoked whenever a spending rule triggers an alert.
     *
     * @param alert the triggered alert object
     */
    void onAlertTriggered(Alert alert);
}
