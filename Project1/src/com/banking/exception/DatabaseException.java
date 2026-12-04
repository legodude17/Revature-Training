package com.banking.exception;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.SQLException;

public class DatabaseException extends RuntimeException {
    public DatabaseException(FileNotFoundException ex) {
        super(ex);
    }

    public DatabaseException(IOException ex) {
        super(ex);
    }

    public DatabaseException(SQLException ex) {
        super(ex);
    }

    public DatabaseException(String message) {
        super(message);
    }
}
