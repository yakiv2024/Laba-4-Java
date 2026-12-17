import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.UUID;

/**
 * Клас магазину одягу (агрегація)
 * Магазин містить колекцію товарів; кількість кожного товару
 * зберігається в полі quantity об'єкта
 */
public class Store {
    private String name;
    private String address;
    private ArrayList<Clothes> items;

    /**
     * Створює порожній магазин
     *
     * @param name назва магазину
     * @param address адреса магазину
     * @throws InvalidFieldValueException якщо назва або адреса порожні
     */
    public Store(String name, String address) {
        setName(name);
        setAddress(address);
        items = new ArrayList<>();
    }

    /**
     * Повертає назву магазину
     */
    public String getName() {
        return name;
    }

    /**
     * Встановлює назву магазину
     *
     * @throws InvalidFieldValueException якщо назва порожня
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidFieldValueException("Назва магазину не може бути порожньою");
        }
        this.name = name;
    }

    /**
     * Повертає адресу магазину
     */
    public String getAddress() {
        return address;
    }

    /**
     * Встановлює адресу магазину
     *
     * @throws InvalidFieldValueException якщо адреса порожня
     */
    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new InvalidFieldValueException("Адреса не може бути порожньою");
        }
        this.address = address;
    }

    /**
     * Повертає копію списку товарів
     * Копія потрібна, щоб зовнішній код не міг змінити колекцію магазину
     *
     * @return новий список з товарами магазину
     */
    public ArrayList<Clothes> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Повертає новий список товарів, відсортований за природним порядком
     * (Comparable: за назвою). Колекція магазину не змінюється
     *
     * @return відсортована копія списку товарів
     */
    public ArrayList<Clothes> getSortedItems() {
        ArrayList<Clothes> sorted = new ArrayList<>(items);
        Collections.sort(sorted);
        return sorted;
    }

    /**
     * Повертає новий список товарів, відсортований за заданим критерієм
     * Колекція магазину не змінюється
     *
     * @param comparator критерій сортування
     * @return відсортована копія списку товарів
     * @throws IllegalArgumentException якщо comparator дорівнює null
     */
    public ArrayList<Clothes> getSortedItems(Comparator<Clothes> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Критерій сортування не задано");
        }

        ArrayList<Clothes> sorted = new ArrayList<>(items);
        Collections.sort(sorted, comparator);
        return sorted;
    }

    /**
     * Повертає кількість різних товарів у магазині
     */
    public int getItemCount() {
        return items.size();
    }

    /**
     * Повертає загальну кількість одиниць усіх товарів
     */
    public int getTotalQuantity() {
        int total = 0;
        for (Clothes item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * Додає товар у магазин
     * Якщо такий товар уже є, збільшує його кількість
     *
     * @param cl товар
     * @param quantity кількість, яку додаємо
     * @return true, якщо додано новий товар; false, якщо оновлено кількість
     * @throws InvalidFieldValueException якщо товар null або кількість не додатна
     */
    public boolean addNewClothes(Clothes cl, int quantity) {
        if (cl == null) {
            throw new InvalidFieldValueException("Товар не може бути порожнім");
        }
        if (quantity <= 0) {
            throw new InvalidFieldValueException(
                    "Кількість повинна бути більшою за нуль");
        }

        Clothes existing = findSameItem(cl);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            return false;
        }

        cl.setQuantity(quantity);
        items.add(cl);
        return true;
    }

    /**
     * Шукає в магазині такий самий товар (без урахування кількості)
     *
     * @param cl товар для пошуку
     * @return знайдений товар або null, якщо такого немає
     */
    private Clothes findSameItem(Clothes cl) {
        for (Clothes item : items) {
            if (item.isSameItem(cl)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Шукає товари, назва яких містить заданий текст (без урахування регістру)
     *
     * @param text частина назви
     * @return новий список знайдених товарів
     */
    public ArrayList<Clothes> searchByName(String text) {
        ArrayList<Clothes> result = new ArrayList<>();
        String lowerText = text.toLowerCase();

        for (Clothes item : items) {
            if (item.getName().toLowerCase().contains(lowerText)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає товари заданого класу (Pants, Shirts, Jacket, Shoes)
     *
     * @param typeName назва класу
     * @return новий список знайдених товарів
     */
    public ArrayList<Clothes> searchByType(String typeName) {
        ArrayList<Clothes> result = new ArrayList<>();

        for (Clothes item : items) {
            if (item.getClass().getSimpleName().equals(typeName)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає товари з ціною в межах [min; max] включно
     *
     * @param min мінімальна ціна
     * @param max максимальна ціна
     * @return новий список знайдених товарів
     */
    public ArrayList<Clothes> searchByPriceRange(double min, double max) {
        ArrayList<Clothes> result = new ArrayList<>();

        for (Clothes item : items) {
            if (item.getPrice() >= min && item.getPrice() <= max) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає товари із заданим розміром (без урахування регістру)
     *
     * @param size розмір
     * @return новий список знайдених товарів
     */
    public ArrayList<Clothes> searchBySize(String size) {
        ArrayList<Clothes> result = new ArrayList<>();

        for (Clothes item : items) {
            if (item.getSize().equalsIgnoreCase(size)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає товар за UUID
     *
     * @param uuid ідентифікатор товару
     * @return знайдений товар або null, якщо такого немає
     */
    public Clothes findByUuid(UUID uuid) {
        if (uuid == null) {
            return null;
        }

        for (Clothes item : items) {
            if (item.getUuid().equals(uuid)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Шукає товар за UUID, заданим рядком
     *
     * @param text UUID у текстовому вигляді
     * @return знайдений товар або null, якщо такого немає
     * @throws IllegalArgumentException якщо рядок не є коректним UUID
     */
    public Clothes findByUuid(String text) {
        return findByUuid(parseUuid(text));
    }

    /**
     * Перетворює рядок у UUID
     *
     * @param text UUID у текстовому вигляді
     * @return UUID
     * @throws IllegalArgumentException якщо рядок порожній або некоректний
     */
    public static UUID parseUuid(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("UUID не може бути порожнім");
        }

        try {
            return UUID.fromString(text.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Некоректний формат UUID: " + text.trim());
        }
    }

    /**
     * Оновлює існуючий товар у колекції магазину
     * Пошук відбувається за методом equals()
     *
     * @param existingObject поточний товар, який потрібно оновити
     * @param newObject новий товар із оновленими даними
     * @return true, якщо товар знайдено та оновлено
     * @throws InvalidFieldValueException якщо один із переданих об'єктів дорівнює null
     * @throws ObjectNotFoundException якщо товар не знайдено у магазині
     */
    public boolean update(Clothes existingObject, Clothes newObject) {
        if (existingObject == null || newObject == null) {
            throw new InvalidFieldValueException("Об'єкт не може бути порожнім (null)");
        }

        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).equals(existingObject)) {
                items.set(i, newObject);
                return true;
            }
        }
        throw new ObjectNotFoundException("Об'єкт для оновлення не знайдено в магазині");
    }

    /**
     * Видаляє товар із колекції магазину
     * Пошук відбувається за методом equals()
     *
     * @param existingObject товар, який потрібно видалити
     * @return true, якщо товар знайдено та видалено
     * @throws InvalidFieldValueException якщо переданий об'єкт дорівнює null
     * @throws ObjectNotFoundException якщо товар не знайдено у магазині
     */
    public boolean delete(Clothes existingObject) {
        if (existingObject == null) {
            throw new InvalidFieldValueException("Об'єкт не може бути порожнім (null)");
        }

        if (!items.remove(existingObject)) {
            throw new ObjectNotFoundException("Об'єкт для видалення не знайдено в магазині");
        }
        return true;
    }

    /**
     * Повертає коротку інформацію про магазин
     */
    @Override
    public String toString() {
        return "Store{name='" + name + "', address='" + address
                + "', items=" + items.size()
                + ", totalQuantity=" + getTotalQuantity() + "}";
    }
}