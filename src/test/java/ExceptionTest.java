import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Автотести для перевірки власних винятків
 */
public class ExceptionTest {
    private Store store;
    private Pants pants;
    private Shirts shirt;

    @BeforeEach
    void setUp() {
        store = new Store("Clothes Shop", "м. Суми");
        pants = new Pants("Nike", "L", 1200, 2, "Slim");
        shirt = new Shirts("Adidas", "M", 800, 1, "Long");
    }

    @Test
    void shouldThrowObjectNotFoundExceptionWhenDeletingNonExistingObject() {
        assertThrows(ObjectNotFoundException.class, () -> {
            store.delete(pants);
        });
    }

    @Test
    void shouldThrowObjectNotFoundExceptionWhenUpdatingNonExistingObject() {
        store.addNewClothes(pants, 2);

        assertThrows(ObjectNotFoundException.class, () -> {
            store.update(shirt, new Shirts("Puma", "S", 900, 1, "Short"));
        });
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionWhenPriceIsNegative() {
        assertThrows(InvalidFieldValueException.class, () -> {
            pants.setPrice(-100);
        });
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionWhenNameIsEmpty() {
        assertThrows(InvalidFieldValueException.class, () -> {
            shirt.setName("   ");
        });
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionWhenUpdatingWithNull() {
        store.addNewClothes(pants, 2);

        assertThrows(InvalidFieldValueException.class, () -> {
            store.update(pants, null);
        });
    }

    @Test
    void shouldThrowInvalidFieldValueExceptionWhenDeletingNull() {
        assertThrows(InvalidFieldValueException.class, () -> {
            store.delete(null);
        });
    }
}