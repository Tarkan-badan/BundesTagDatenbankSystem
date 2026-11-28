package org.texttechnology.ppr.badan.exceptions;

/**
 * Thrown when input data cannot be read or parsed.
 */
public class ImportException extends Exception{
    /**
     * Creates an exception
     * @param message description of the problem
     */
    public ImportException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and the original cause.
     * @param message description of the problem
     * @param cause   the exception that caused this one
     */
    public ImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
