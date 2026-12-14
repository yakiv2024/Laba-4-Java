import java.util.Comparator;

/**
 * Набір критеріїв сортування одягу
 * Кожен критерій - анонімний внутрішній клас, що реалізує Comparator
 * Якщо за основним критерієм об'єкти рівні, використовується природний
 * порядок (compareTo: назва, тип, розмір, ціна), щоб сортування було однозначним
 */
public class ClothesComparators {

    /**
     * Закритий конструктор: клас містить лише статичні методи
     */
    private ClothesComparators() {
    }

    /**
     * Критерій: назва за алфавітом (без урахування регістру)
     *
     * @return компаратор за назвою
     */
    public static Comparator<Clothes> byName() {
        return new Comparator<Clothes>() {
            @Override
            public int compare(Clothes o1, Clothes o2) {
                return o1.compareTo(o2);
            }
        };
    }

    /**
     * Критерій: ціна за зростанням
     *
     * @return компаратор за ціною
     */
    public static Comparator<Clothes> byPrice() {
        return new Comparator<Clothes>() {
            @Override
            public int compare(Clothes o1, Clothes o2) {
                int result = Double.compare(o1.getPrice(), o2.getPrice());
                if (result != 0) {
                    return result;
                }
                return o1.compareTo(o2);
            }
        };
    }

    /**
     * Критерій: кількість на складі за спаданням (спочатку найбільша)
     *
     * @return компаратор за кількістю
     */
    public static Comparator<Clothes> byQuantityDesc() {
        return new Comparator<Clothes>() {
            @Override
            public int compare(Clothes o1, Clothes o2) {
                int result = Integer.compare(o2.getQuantity(), o1.getQuantity());
                if (result != 0) {
                    return result;
                }
                return o1.compareTo(o2);
            }
        };
    }

    /**
     * Критерій: тип одягу (назва класу за алфавітом),
     * у межах одного типу - за назвою
     *
     * @return компаратор за типом
     */
    public static Comparator<Clothes> byType() {
        return new Comparator<Clothes>() {
            @Override
            public int compare(Clothes o1, Clothes o2) {
                int result = o1.getClass().getSimpleName()
                        .compareTo(o2.getClass().getSimpleName());
                if (result != 0) {
                    return result;
                }
                return o1.compareTo(o2);
            }
        };
    }
}