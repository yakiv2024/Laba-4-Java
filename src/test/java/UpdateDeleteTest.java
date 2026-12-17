import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Тести модифікації (update) та видалення (delete) об'єктів у магазині
 */
public class UpdateDeleteTest {
    private Store store;
    private Pants pants;
    private Shirts shirt;

    @BeforeEach
    void setUp() {
        store = new Store("Clothes Shop", "м. Суми");
        pants = new Pants("Nike", "L", 1200, 2, "Slim");
        shirt = new Shirts("Adidas", "M", 800, 1, "Long");
    }

    /**
     * Перевіряє успішне оновлення існуючого об'єкта
     */
    @Test
    void testUpdateExistingObject() {
        store.addNewClothes(pants, 2);
        Pants updated = new Pants("Nike Pro", "XL", 1500, 3, "Regular");

        boolean result = store.update(pants, updated);

        assertTrue(result);
        assertEquals(1, store.getItemCount());
        assertEquals("Nike Pro", store.getItems().get(0).getName());
        assertEquals("XL", store.getItems().get(0).getSize());
        assertEquals(1500.0, store.getItems().get(0).getPrice());
        assertEquals(3, store.getItems().get(0).getQuantity());
    }

    /**
     * Перевіряє, що update повертає false, якщо об'єкт не знайдено
     */
    @Test
    void testUpdateMissingObject() {
        store.addNewClothes(pants, 2);
        Shirts updatedShirt = new Shirts("Puma", "S", 900, 1, "Short");

        assertFalse(store.update(shirt, updatedShirt));
        assertEquals(1, store.getItemCount());
    }

    /**
     * Перевіряє роботу update на порожньому магазині
     */
    @Test
    void testUpdateOnEmptyStore() {
        Pants updated = new Pants("Nike Pro", "L", 1300, 2, "Slim");

        assertFalse(store.update(pants, updated));
        assertEquals(0, store.getItemCount());
    }

    /**
     * Перевіряє, що update кидає виняток при передачі null
     */
    @Test
    void testUpdateWithNullThrowsException() {
        store.addNewClothes(pants, 2);

        assertThrows(IllegalArgumentException.class, () -> store.update(null, shirt));
        assertThrows(IllegalArgumentException.class, () -> store.update(pants, null));
    }

    /**
     * Перевіряє успішне видалення існуючого об'єкта
     */
    @Test
    void testDeleteExistingObject() {
        store.addNewClothes(pants, 2);
        store.addNewClothes(shirt, 1);

        boolean result = store.delete(pants);

        assertTrue(result);
        assertEquals(1, store.getItemCount());
        assertEquals(shirt, store.getItems().get(0));
    }

    /**
     * Перевіряє, що delete повертає false, якщо об'єкт не знайдено
     */
    @Test
    void testDeleteMissingObject() {
        store.addNewClothes(pants, 2);

        assertFalse(store.delete(shirt));
        assertEquals(1, store.getItemCount());
    }

    /**
     * Перевіряє роботу delete на порожньому магазині
     */
    @Test
    void testDeleteOnEmptyStore() {
        assertFalse(store.delete(pants));
        assertEquals(0, store.getItemCount());
    }

    /**
     * Перевіряє, що delete кидає виняток при передачі null
     */
    @Test
    void testDeleteWithNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> store.delete(null));
    }
}