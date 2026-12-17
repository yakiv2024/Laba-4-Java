import java.util.Objects;
import java.util.UUID;

/**
 * Абстрактний базовий клас для опису одягу
 * Містить назву, розмір, ціну, кількість та категорію
 * Об'єкти створюються лише через підкласи: Pants, Shirts, Jacket, Shoes
 * Реалізує Comparable: природний порядок - за назвою (без урахування регістру)
 * Реалізує Identifiable: кожен об'єкт має унікальний UUID,
 * який створюється автоматично під час створення об'єкта
 */
public abstract class Clothes implements Comparable<Clothes>, Identifiable {
    private final UUID uuid = UUID.randomUUID();
    private String name;
    private String size;
    private double price;
    private int quantity;
    private ClothingCategory category;

    /**
     * Створює новий об'єкт одягу
     *
     * @param name назва одягу
     * @param size розмір одягу
     * @param price ціна
     * @param quantity кількість
     * @param category категорія
     */
    protected Clothes(String name, String size, double price,
                      int quantity, ClothingCategory category) {
        setName(name);
        setSize(size);
        setPrice(price);
        setQuantity(quantity);
        setCategory(category);
    }

    /**
     * Створює одяг із категорією TSHIRT за замовчуванням
     *
     * @param name назва одягу
     * @param size розмір одягу
     * @param price ціна
     * @param quantity кількість
     */
    protected Clothes(String name, String size, double price, int quantity) {
        this(name, size, price, quantity, ClothingCategory.TSHIRT);
    }

    /**
     * Створює копію іншого об'єкта одягу
     *
     * @param other об'єкт для копіювання
     */
    protected Clothes(Clothes other) {
        this(other.getName(), other.getSize(), other.getPrice(),
             other.getQuantity(), other.getCategory());
    }

    /**
     * Повертає унікальний ідентифікатор об'єкта
     * Копія, створена конструктором копіювання, отримує власний новий UUID
     *
     * @return UUID об'єкта
     */
    @Override
    public UUID getUuid() {
        return uuid;
    }

    /**
     * Повертає короткий опис: тип, назва та UUID
     * Наприклад: Pants: Levi's 501 | UUID: ...
     *
     * @return короткий опис об'єкта
     */
    public String getShortInfo() {
        return getClass().getSimpleName() + ": " + name + " | UUID: " + uuid;
    }

    /**
     * Повертає назву одягу
     *
     * @return назва одягу
     */
    public String getName() {
        return name;
    }

    /**
     * Встановлює назву одягу
     *
     * @param name нова назва
     * @throws InvalidFieldValueException якщо назва порожня
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidFieldValueException("Назва не може бути порожньою");
        }
        this.name = name;
    }

    /**
     * Повертає розмір одягу
     *
     * @return розмір одягу
     */
    public String getSize() {
        return size;
    }

    /**
     * Встановлює розмір одягу
     *
     * @param size новий розмір
     * @throws InvalidFieldValueException якщо розмір порожній
     */
    public void setSize(String size) {
        if (size == null || size.trim().isEmpty()) {
            throw new InvalidFieldValueException("Розмір не може бути порожнім");
        }
        this.size = size;
    }

    /**
     * Повертає ціну одягу
     *
     * @return ціна одягу
     */
    public double getPrice() {
        return price;
    }

    /**
     * Встановлює ціну одягу
     *
     * @param price нова ціна
     * @throws InvalidFieldValueException якщо ціна некоректна
     */
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new InvalidFieldValueException("Ціна повинна бути невід'ємною");
        }
        this.price = price;
    }

    /**
     * Повертає кількість одиниць одягу
     *
     * @return кількість одягу
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Встановлює кількість одиниць одягу
     *
     * @param quantity нова кількість
     * @throws InvalidFieldValueException якщо кількість не додатна
     */
    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InvalidFieldValueException("Кількість повинна бути більшою за нуль");
        }
        this.quantity = quantity;
    }

    /**
     * Повертає категорію одягу
     *
     * @return категорія одягу
     */
    public ClothingCategory getCategory() {
        return category;
    }

    /**
     * Встановлює категорію одягу
     *
     * @param category нова категорія
     * @throws InvalidFieldValueException якщо категорія null
     */
    public void setCategory(ClothingCategory category) {
        if (category == null) {
            throw new InvalidFieldValueException("Категорія не може бути порожньою");
        }
        this.category = category;
    }

    /**
     * Повертає текстове представлення об'єкта
     *
     * @return інформація про одяг
     */
    public String toString() {
        return "Clothes{name='" + name +
                "', size='" + size +
                "', price=" + price +
                ", quantity=" + quantity +
                ", category=" + category +
                ", uuid=" + uuid + "}";
    }

    /**
     * Порівнює два об'єкти одягу за значеннями полів
     *
     * @param obj об'єкт для порівняння
     * @return true, якщо об'єкти мають однакові значення
     */
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Clothes other = (Clothes) obj;

        return Double.compare(price, other.price) == 0
                && quantity == other.quantity
                && Objects.equals(name, other.name)
                && Objects.equals(size, other.size)
                && category == other.category;
    }

    /**
     * Повертає рядок для запису об'єкта у файл
     * Формат: Тип;назва;розмір;ціна;кількість;категорія
     *
     * @return рядок для файлу
     */
    public String toFileString() {
        return getClass().getSimpleName() + ";" + clean(name) + ";"
                + clean(size) + ";" + price + ";" + quantity + ";" + category;
    }

    /**
     * Замінює символ-роздільник ';' на ',' щоб не зламати формат файлу
     *
     * @param value текст для перевірки
     * @return текст без символу ';'
     */
    protected static String clean(String value) {
        return value.replace(';', ',');
    }

    /**
     * Перевіряє, чи це той самий товар (без урахування кількості)
     * Порівнюються клас, назва, розмір, ціна та категорія
     *
     * @param other інший об'єкт
     * @return true, якщо це той самий товар
     */
    public boolean isSameItem(Clothes other) {
        if (other == null || getClass() != other.getClass()) {
            return false;
        }

        return name.equalsIgnoreCase(other.name)
                && size.equalsIgnoreCase(other.size)
                && Double.compare(price, other.price) == 0
                && category == other.category;
    }

    /**
     * Порівнює одяг для сортування
     * Основний критерій - назва без урахування регістру (А..Я, A..Z)
     * Якщо назви однакові, порівнюються тип (назва класу), розмір і ціна,
     * щоб порядок був однозначним для будь-яких об'єктів
     *
     * @param other інший об'єкт одягу
     * @return від'ємне число, 0 або додатне число
     * @throws IllegalArgumentException якщо other дорівнює null
     */
    @Override
    public int compareTo(Clothes other) {
        if (other == null) {
            throw new IllegalArgumentException("Не можна порівняти з null");
        }

        int result = name.compareToIgnoreCase(other.name);
        if (result != 0) {
            return result;
        }

        result = getClass().getSimpleName()
                .compareTo(other.getClass().getSimpleName());
        if (result != 0) {
            return result;
        }

        result = size.compareToIgnoreCase(other.size);
        if (result != 0) {
            return result;
        }

        return Double.compare(price, other.price);
    }
}