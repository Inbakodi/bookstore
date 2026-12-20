package com.pageturner.bookstore.exception;

/** Wrong email or password. Deliberately generic so the API does not reveal which accounts exist. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password.");
    }
}
