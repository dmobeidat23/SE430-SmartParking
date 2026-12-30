package com.smartparking.rules;

/** Thrown when an input breaks a business rule. The message is shown to the user. */
public class RuleException extends RuntimeException {
    public RuleException(String message) {
        super(message);
    }

    static void require(boolean condition, String message) {
        if (!condition) {
            throw new RuleException(message);
        }
    }
}
