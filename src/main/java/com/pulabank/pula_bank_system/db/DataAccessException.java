package com.pulabank.pula_bank_system.db;

//Unchecked wrapper for SQLException so controllers do not depend on JDBC
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
