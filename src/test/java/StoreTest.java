import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * Тести класу Store
 */
public class StoreTest {
    private Store store;

    /**
     * Створює магазин з товарами перед кожним тестом
     */
    @BeforeEach
    void setUp() {
        store = new Store("Clothes Shop", "м. Суми");
        store.addNewClothes(new Clothes("Basic Hoodie", "L", 950, 1, ClothingCategory.JACKET), 3);
        store.addNewClothes(new Pants("Nike Pants", "M", 1200, 1, "Slim"), 2);
        store.addNewClothes(new Shirts("Oxford Shirt", "M", 800, 1, "Long"), 1);
        store.addNewClothes(new Jacket("Columbia", "XL", 3500, 1, "Зима", true), 1);
        store.addNewClothes(new Shoes("Nike Air", "42", 2500, 1, "Гума", true), 4);
    }

    /**
     * Новий товар додається з переданою кількістю
     */
    @Test
    void testAddNewItem() {
        boolean added = store.addNewClothes(
                new Pants("Levi's", "32", 2100, 1, "Regular"), 5);

        assertTrue(added);
        assertEquals(6, store.getItemCount());
        assertEquals(5, store.searchByName("Levi's").get(0).getQuantity());
    }

    /**
     * Такий самий товар не додається вдруге, а збільшує кількість
     */
    @Test
    void testAddExistingItemIncreasesQuantity() {
        boolean added = store.addNewClothes(
                new Pants("Nike Pants", "M", 1200, 1, "Slim"), 3);

        assertFalse(added);
        assertEquals(5, store.getItemCount());
        assertEquals(5, store.searchByName("Nike Pants").get(0).getQuantity());
    }

    /**
     * Товар з іншим власним полем вважається іншим товаром
     */
    @Test
    void testDifferentSubclassFieldIsNewItem() {
        boolean added = store.addNewClothes(
                new Pants("Nike Pants", "M", 1200, 1, "Wide"), 1);

        assertTrue(added);
        assertEquals(6, store.getItemCount());
    }

    /**
     * Однакові назва і ціна, але інший клас - це інший товар
     */
    @Test
    void testDifferentClassIsNewItem() {
        boolean added = store.addNewClothes(
                new Clothes("Nike Pants", "M", 1200, 1, ClothingCategory.PANTS), 1);

        assertTrue(added);
        assertEquals(6, store.getItemCount());
    }

    /**
     * Некоректна кількість або порожній товар викликають помилку
     */
    @Test
    void testAddInvalid() {
        assertThrows(IllegalArgumentException.class, () -> {
            store.addNewClothes(new Pants("A", "M", 100, 1, "Slim"), 0);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            store.addNewClothes(null, 1);
        });
        assertEquals(5, store.getItemCount());
    }

    /**
     * Загальна кількість одиниць товару
     */
    @Test
    void testTotalQuantity() {
        assertEquals(11, store.getTotalQuantity());

        store.addNewClothes(new Shoes("Nike Air", "42", 2500, 1, "Гума", true), 2);

        assertEquals(13, store.getTotalQuantity());
    }

    /**
     * Пошук за назвою, типом, ціною та розміром
     */
    @Test
    void testSearchMethods() {
        assertEquals(2, store.searchByName("nike").size());
        assertEquals(1, store.searchByType("Jacket").size());
        assertEquals(1, store.searchByType("Clothes").size());
        assertEquals(3, store.searchByPriceRange(800, 1200).size());
        assertEquals(2, store.searchBySize("m").size());
        assertTrue(store.searchByName("Gucci").isEmpty());
    }

    /**
     * Пошук не змінює колекцію магазину
     */
    @Test
    void testSearchDoesNotChangeStore() {
        ArrayList<Clothes> before = store.getItems();

        store.searchByName("nike");
        store.searchByType("Shoes");
        store.searchByPriceRange(0, 1000);
        store.searchBySize("M");

        ArrayList<Clothes> after = store.getItems();
        assertEquals(before.size(), after.size());
        for (int i = 0; i < before.size(); i++) {
            assertSame(before.get(i), after.get(i));
        }
    }

    /**
     * getItems повертає копію: зміна копії не впливає на магазин
     */
    @Test
    void testGetItemsReturnsCopy() {
        ArrayList<Clothes> copy = store.getItems();
        copy.clear();

        assertEquals(5, store.getItemCount());
    }

    /**
     * Магазин не можна створити без назви
     */
    @Test
    void testInvalidStoreName() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Store("", "м. Суми");
        });
    }
}
