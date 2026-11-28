package org.texttechnology.ppr.badan.exceptions;

/**
 * Thrown when the database cannot be reached or an operation fails.
 */
public class DatenbankException extends Exception {

    /**
     * Creates an exception.
     * @param notification description of the problem A message is included.
     */

    public DatenbankException(String notification) {
        super(notification);
    }

    /**
     * Creates an exception and its original cause.
     * @param notificationss description of the problem. A message is included.
     * @param cause   the exception that caused this one
     */
    public DatenbankException(String notifications, Throwable cause) {
        super(notifications, cause);
    }
}
