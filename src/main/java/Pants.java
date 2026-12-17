/**
 * Клас штанів, який успадковує Clothes
 */
public class Pants extends Clothes {
    private String fit;

    /**
     * Створює об'єкт штанів
     */
    public Pants(String name, String size, double price,
                 int quantity, String fit) {
        super(name, size, price, quantity, ClothingCategory.PANTS);
        setFit(fit);
    }

    /**
     * Конструктор копіювання штанів
     *
     * @param other штани, які копіюємо
     */
    public Pants(Pants other) {
        super(other);
        setFit(other.getFit());
    }

    /**
     * Повертає фасон штанів
     */
    public String getFit() {
        return fit;
    }

    /**
     * Встановлює фасон штанів
     */
    public void setFit(String fit) {
        if (fit == null || fit.trim().isEmpty()) {
            throw new IllegalArgumentException("Фасон не може бути порожнім");
        }
        this.fit = fit;
    }

    /**
     * Повертає інформацію про штани
     */
    public String toString() {
        return "Pants{name='" + getName() +
                "', size='" + getSize() +
                "', price=" + getPrice() +
                ", quantity=" + getQuantity() +
                ", category=" + getCategory() +
                ", fit='" + fit +
                "', uuid=" + getUuid() + "}";
    }

    /**
     * Повертає рядок для запису об'єкта у файл
     *
     * @return рядок для файлу
     */
    @Override
    public String toFileString() {
        return getClass().getSimpleName() + ";" + clean(getName()) + ";"
                + clean(getSize()) + ";" + getPrice() + ";" + getQuantity()
                + ";" + clean(fit);
    }

    /**
     * Перевіряє, чи це той самий товар (без урахування кількості)
     * Додатково порівнюються власні поля класу
     *
     * @param other інший об'єкт
     * @return true, якщо це той самий товар
     */
    @Override
    public boolean isSameItem(Clothes other) {
        return super.isSameItem(other)
                && fit.equalsIgnoreCase(((Pants) other).fit);
    }
}