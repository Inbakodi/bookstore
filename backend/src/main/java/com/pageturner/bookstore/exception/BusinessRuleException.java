package com.pageturner.bookstore.exception;

/** A request that is well-formed but breaks a business rule (out of stock, not cancellable, too many points...). */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
