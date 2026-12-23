package technicalservices;

public class DatabaseException extends RuntimeException {
    public DatabaseException(Exception cause) {
        super("Cannot connect to the database. Please start MySQL in XAMPP.", cause);
    }
}
