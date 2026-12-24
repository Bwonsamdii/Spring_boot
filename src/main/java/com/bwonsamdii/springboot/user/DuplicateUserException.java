package com.bwonsamdii.springboot.user;

public class DuplicateUserException extends RuntimeException {

    public DuplicateUserException(String field) {
        super("A user with this " + field + " already exists");
    }
}
