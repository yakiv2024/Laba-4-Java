import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Тести сортування одягу (Comparable) та відсортованого виведення магазину
 */
public class SortingTest {

    /**
     * Порожній магазин повертає порожній відсортований список без помилок
     */
    @Test
    void testSortEmptyStore() {
        Store store = new Store("Shop", "м. Суми");

        assertTrue(store.getSortedItems().isEmpty());
    }

    /**
     * Список з одного елемента після сортування не змінюється
     */
    @Test
    void testSortOneItem() {
        Store store = new Store("Shop", "м. Суми");
        Pants pants = new Pants("Nike", "M", 1200, 1, "Slim");
        store.addNewClothes(pants, 1);

        ArrayList<Clothes> sorted = store.getSortedItems();

        assertEquals(1, sorted.size());
        assertSame(pants, sorted.get(0));
    }

    /**
     * Кілька об'єктів різних класів сортуються за назвою
     */
    @Test
    void testSortSeveralItemsByName() {
        Store store = new Store("Shop", "м. Суми");
        store.addNewClothes(new Shoes("Puma", "42", 2500, 1, "Гума", true), 1);
        store.addNewClothes(new Jacket("Columbia", "XL", 3500, 1, "Зима", true), 1);
        store.addNewClothes(new Pants("Adidas", "M", 1200, 1, "Slim"), 1);
        store.addNewClothes(new Shirts("Lacoste", "L", 800, 1, "Long"), 1);

        ArrayList<Clothes> sorted = store.getSortedItems();

        assertEquals("Adidas", sorted.get(0).getName());
        assertEquals("Columbia", sorted.get(1).getName());
        assertEquals("Lacoste", sorted.get(2).getName());
        assertEquals("Puma", sorted.get(3).getName());
    }

    /**
     * Сортування не залежить від регістру літер
     */
    @Test
    void testSortIgnoresCase() {
        ArrayList<Clothes> list = new ArrayList<>();
        list.add(new Pants("zara", "M", 100, 1, "Slim"));
        list.add(new Pants("Boss", "M", 100, 1, "Slim"));
        list.add(new Pants("adidas", "M", 100, 1, "Slim"));

        Collections.sort(list);

        assertEquals("adidas", list.get(0).getName());
        assertEquals("Boss", list.get(1).getName());
        assertEquals("zara", list.get(2).getName());
    }

    /**
     * При однакових назвах порядок визначається типом, розміром і ціною
     */
    @Test
    void testSortSameNames() {
        Clothes shoes = new Shoes("Nike", "42", 2500, 1, "Гума", true);
        Clothes pantsL = new Pants("Nike", "L", 1200, 1, "Slim");
        Clothes pantsM = new Pants("Nike", "M", 1200, 1, "Slim");

        ArrayList<Clothes> list = new ArrayList<>();
        list.add(shoes);
        list.add(pantsM);
        list.add(pantsL);

        Collections.sort(list);

        assertSame(pantsL, list.get(0));
        assertSame(pantsM, list.get(1));
        assertSame(shoes, list.get(2));
    }

    /**
     * compareTo: рівні за критеріями об'єкти дають 0, порядок симетричний
     */
    @Test
    void testCompareTo() {
        Clothes a = new Pants("Adidas", "M", 1200, 1, "Slim");
        Clothes b = new Pants("Boss", "M", 1200, 1, "Slim");
        Clothes sameAsA = new Pants("ADIDAS", "m", 1200, 5, "Wide");

        assertTrue(a.compareTo(b) < 0);
        assertTrue(b.compareTo(a) > 0);
        assertEquals(0, a.compareTo(sameAsA));
    }

    /**
     * Порівняння з null викликає виняток
     */
    @Test
    void testCompareToNull() {
        Clothes pants = new Pants("Nike", "M", 1200, 1, "Slim");

        assertThrows(IllegalArgumentException.class, () -> {
            pants.compareTo(null);
        });
    }

    /**
     * Відсортоване виведення не змінює порядок товарів у магазині
     */
    @Test
    void testSortDoesNotChangeStore() {
        Store store = new Store("Shop", "м. Суми");
        store.addNewClothes(new Pants("Zara", "M", 100, 1, "Slim"), 1);
        store.addNewClothes(new Pants("Adidas", "M", 100, 1, "Slim"), 1);

        store.getSortedItems();

        assertEquals("Zara", store.getItems().get(0).getName());
        assertEquals("Adidas", store.getItems().get(1).getName());
    }
}