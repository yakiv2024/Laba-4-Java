/**
 * Власний виняток, коли об'єкт не знайдено у колекції магазину
 */
public class ObjectNotFoundException extends RuntimeException {

    public ObjectNotFoundException(String message) {
        super(message);
    }
}