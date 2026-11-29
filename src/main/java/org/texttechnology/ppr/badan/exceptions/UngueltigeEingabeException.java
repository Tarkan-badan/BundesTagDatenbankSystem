package org.texttechnology.ppr.badan.exceptions;

public class UngueltigeEingabeException extends Exception {
    /**
     * Creates an exception with a message.
     * @param message
     */
    public UngueltigeEingabeException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and the original cause.
     * @param message
     * @param cause
     */
    public UngueltigeEingabeException(String message, Throwable cause) {super(message, cause);}
}
