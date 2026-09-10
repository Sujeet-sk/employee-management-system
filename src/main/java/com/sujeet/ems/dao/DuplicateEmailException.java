package com.sujeet.ems.dao;


public class DuplicateEmailException extends DataAccessException {

    public DuplicateEmailException(String message, Throwable cause) {
        super(message, cause);
    }
}
