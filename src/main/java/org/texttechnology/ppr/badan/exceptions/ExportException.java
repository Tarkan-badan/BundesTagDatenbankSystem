package org.texttechnology.ppr.badan.exceptions;

public class ExportException extends Exception {

    /**
     * Creates an exception with a message
     * @param message
     */
    public ExportException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and the original cause
     * @param message
     * @param cause
     */
    public ExportException(String message, Throwable cause) {
        super(message, cause);
    }
}
