import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

/**
 * Тести UUID та пошуку товару за UUID
 */
public class UuidTest {
    private Store store;
    private Pants pants;
    private Shoes shoes;

    /**
     * Створює магазин з двома товарами перед кожним тестом
     */
    @BeforeEach
    void setUp() {
        store = new Store("Shop", "м. Суми");
        pants = new Pants("Levi's 501", "32", 2100, 1, "Slim");
        shoes = new Shoes("Puma Suede", "42", 2500, 1, "Гума", true);
        store.addNewClothes(pants, 2);
        store.addNewClothes(shoes, 1);
    }

    /**
     * UUID створюється автоматично і є унікальним для кожного об'єкта
     */
    @Test
    void testUuidIsCreatedAndUnique() {
        assertNotNull(pants.getUuid());
        assertNotEquals(pants.getUuid(), shoes.getUuid());
        assertTrue(pants instanceof Identifiable);
    }

    /**
     * Копія об'єкта має власний UUID, хоча поля однакові
     */
    @Test
    void testCopyHasNewUuid() {
        Pants copy = new Pants(pants);

        assertEquals(pants, copy);
        assertNotEquals(pants.getUuid(), copy.getUuid());
    }

    /**
     * UUID видно у toString і в короткому описі
     */
    @Test
    void testUuidInOutput() {
        String uuid = pants.getUuid().toString();

        assertTrue(pants.toString().contains(uuid));
        assertEquals("Pants: Levi's 501 | UUID: " + uuid, pants.getShortInfo());
    }

    /**
     * Пошук за UUID (об'єктом і рядком) знаходить потрібний товар
     */
    @Test
    void testFindByUuid() {
        assertSame(shoes, store.findByUuid(shoes.getUuid()));
        assertSame(pants, store.findByUuid(pants.getUuid().toString()));
        assertSame(pants, store.findByUuid("  " + pants.getUuid() + "  "));
    }

    /**
     * Неіснуючий UUID дає null
     */
    @Test
    void testFindByUuidNotFound() {
        assertNull(store.findByUuid(UUID.randomUUID()));
        assertNull(store.findByUuid("00000000-0000-0000-0000-000000000000"));
    }

    /**
     * Некоректний або порожній рядок викликає IllegalArgumentException
     */
    @Test
    void testInvalidUuidString() {
        assertThrows(IllegalArgumentException.class, () -> store.findByUuid("abc"));
        assertThrows(IllegalArgumentException.class, () -> store.findByUuid(" "));
    }

    /**
     * Додавання такого самого товару не створює новий UUID у магазині
     */
    @Test
    void testSameItemKeepsUuid() {
        Pants same = new Pants("Levi's 501", "32", 2100, 1, "Slim");
        store.addNewClothes(same, 3);

        assertNull(store.findByUuid(same.getUuid()));
        assertEquals(5, store.findByUuid(pants.getUuid()).getQuantity());
    }
}