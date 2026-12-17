/**
 * Власний виняток для некоректних значень полів об'єкта
 */
public class InvalidFieldValueException extends IllegalArgumentException {

    public InvalidFieldValueException(String message) {
        super(message);
    }
}