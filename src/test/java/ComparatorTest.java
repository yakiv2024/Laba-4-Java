import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Тести критеріїв сортування (лямбда-вирази Comparator)
 */
public class ComparatorTest {
    private Store store;

    /**
     * Створює магазин з товарами різних типів, цін і кількостей
     */
    @BeforeEach
    void setUp() {
        store = new Store("Shop", "м. Суми");
        store.addNewClothes(new Shoes("Puma", "42", 2500, 1, "Гума", true), 2);
        store.addNewClothes(new Jacket("Columbia", "XL", 3500, 1, "Зима", true), 1);
        store.addNewClothes(new Pants("Adidas", "M", 1200, 1, "Slim"), 5);
        store.addNewClothes(new Shirts("Lacoste", "L", 800, 1, "Long"), 3);
    }

    /**
     * Сортування за назвою
     */
    @Test
    void testSortByName() {
        ArrayList<Clothes> sorted = store.getSortedItems(ClothesComparators.byName());

        assertEquals("Adidas", sorted.get(0).getName());
        assertEquals("Columbia", sorted.get(1).getName());
        assertEquals("Lacoste", sorted.get(2).getName());
        assertEquals("Puma", sorted.get(3).getName());
    }

    /**
     * Сортування за ціною за зростанням
     */
    @Test
    void testSortByPrice() {
        ArrayList<Clothes> sorted = store.getSortedItems(ClothesComparators.byPrice());

        assertEquals(800.0, sorted.get(0).getPrice());
        assertEquals(1200.0, sorted.get(1).getPrice());
        assertEquals(2500.0, sorted.get(2).getPrice());
        assertEquals(3500.0, sorted.get(3).getPrice());
    }

    /**
     * Сортування за кількістю за спаданням
     */
    @Test
    void testSortByQuantityDesc() {
        ArrayList<Clothes> sorted =
                store.getSortedItems(ClothesComparators.byQuantityDesc());

        assertEquals(5, sorted.get(0).getQuantity());
        assertEquals(3, sorted.get(1).getQuantity());
        assertEquals(2, sorted.get(2).getQuantity());
        assertEquals(1, sorted.get(3).getQuantity());
    }

    /**
     * Сортування за типом одягу (Jacket, Pants, Shirts, Shoes)
     */
    @Test
    void testSortByType() {
        ArrayList<Clothes> sorted = store.getSortedItems(ClothesComparators.byType());

        assertTrue(sorted.get(0) instanceof Jacket);
        assertTrue(sorted.get(1) instanceof Pants);
        assertTrue(sorted.get(2) instanceof Shirts);
        assertTrue(sorted.get(3) instanceof Shoes);
    }

    /**
     * При однаковій ціні порядок визначається назвою
     */
    @Test
    void testEqualPriceUsesName() {
        ArrayList<Clothes> list = new ArrayList<>();
        list.add(new Pants("Zara", "M", 1000, 1, "Slim"));
        list.add(new Pants("Boss", "M", 1000, 1, "Slim"));

        Collections.sort(list, ClothesComparators.byPrice());

        assertEquals("Boss", list.get(0).getName());
        assertEquals("Zara", list.get(1).getName());
    }

    /**
     * Сортування за критерієм не змінює порядок товарів у магазині
     */
    @Test
    void testSortDoesNotChangeStore() {
        store.getSortedItems(ClothesComparators.byPrice());

        ArrayList<Clothes> items = store.getItems();
        assertEquals("Puma", items.get(0).getName());
        assertEquals("Columbia", items.get(1).getName());
        assertEquals("Adidas", items.get(2).getName());
        assertEquals("Lacoste", items.get(3).getName());
    }

    /**
     * Порожній магазин і магазин з одним товаром сортуються без помилок
     */
    @Test
    void testSortEmptyAndOneItem() {
        Store empty = new Store("Shop", "м. Суми");
        assertTrue(empty.getSortedItems(ClothesComparators.byType()).isEmpty());

        Store one = new Store("Shop", "м. Суми");
        one.addNewClothes(new Pants("Nike", "M", 1200, 1, "Slim"), 1);
        assertEquals(1, one.getSortedItems(ClothesComparators.byQuantityDesc()).size());
    }

    /**
     * Порожній критерій сортування викликає виняток
     */
    @Test
    void testNullComparator() {
        boolean thrown = false;

        try {
            store.getSortedItems(null);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }
}