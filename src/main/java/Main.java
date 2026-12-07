import java.util.ArrayList;
import java.util.Scanner;

/**
 * Головний клас програми для роботи з одягом
 * Демонструє наслідування, поліморфізм та роботу з файлами
 */
public class Main {
    private static final String FILE_NAME = "input.txt";

    /**
     * Точка входу в програму
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Clothes> clothes = FileManager.load(FILE_NAME);
        System.out.println("Зчитано об'єктів з файлу: " + clothes.size());

        while (true) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createObject(scanner, clothes);
                    break;
                case "2":
                    printAll(clothes);
                    break;
                case "3":
                    saveData(clothes);
                    System.out.println("Роботу завершено");
                    scanner.close();
                    return;
                default:
                    System.out.println("Помилка. Виберіть пункт від 1 до 3");
            }
        }
    }

    /**
     * Виводить головне меню
     */
    private static void printMainMenu() {
        System.out.println("\n МЕНЮ ПРОГРАМИ");
        System.out.println("1. Створити новий об'єкт");
        System.out.println("2. Вивести інформацію про всі об'єкти");
        System.out.println("3. Завершити роботу");
        System.out.print("Виберіть дію: ");
    }

    /**
     * Шукає об'єкти, назва яких містить заданий текст (без урахування регістру)
     *
     * @param clothes колекція (не змінюється)
     * @param text частина назви
     * @return новий список знайдених об'єктів
     */
    static ArrayList<Clothes> searchByName(ArrayList<Clothes> clothes,
                                           String text) {
        ArrayList<Clothes> result = new ArrayList<>();
        String lowerText = text.toLowerCase();

        for (Clothes item : clothes) {
            if (item.getName().toLowerCase().contains(lowerText)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає об'єкти заданого класу (Clothes, Pants, Shirts, Jacket, Shoes)
     *
     * @param clothes колекція (не змінюється)
     * @param typeName назва класу
     * @return новий список знайдених об'єктів
     */
    static ArrayList<Clothes> searchByType(ArrayList<Clothes> clothes,
                                           String typeName) {
        ArrayList<Clothes> result = new ArrayList<>();

        for (Clothes item : clothes) {
            if (item.getClass().getSimpleName().equals(typeName)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає об'єкти з ціною в межах [min; max] включно
     *
     * @param clothes колекція (не змінюється)
     * @param min мінімальна ціна
     * @param max максимальна ціна
     * @return новий список знайдених об'єктів
     */
    static ArrayList<Clothes> searchByPriceRange(ArrayList<Clothes> clothes,
                                                 double min, double max) {
        ArrayList<Clothes> result = new ArrayList<>();

        for (Clothes item : clothes) {
            if (item.getPrice() >= min && item.getPrice() <= max) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає об'єкти із заданим розміром (без урахування регістру)
     *
     * @param clothes колекція (не змінюється)
     * @param size розмір
     * @return новий список знайдених об'єктів
     */
    static ArrayList<Clothes> searchBySize(ArrayList<Clothes> clothes,
                                           String size) {
        ArrayList<Clothes> result = new ArrayList<>();

        for (Clothes item : clothes) {
            if (item.getSize().equalsIgnoreCase(size)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Виводить результати пошуку або повідомлення, що нічого не знайдено
     *
     * @param results знайдені об'єкти
     */
    static void printSearchResults(ArrayList<Clothes> results) {
        if (results.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку");
            return;
        }

        System.out.println("Знайдено об'єктів: " + results.size());
        printList(results);
    }

    /**
     * Створює новий об'єкт обраного типу та додає його до колекції
     *
     * @param scanner сканер для введення
     * @param clothes колекція, до якої додається об'єкт
     */
    private static void createObject(Scanner scanner,
                                     ArrayList<Clothes> clothes) {
        try {
            System.out.println("Тип одягу:");
            System.out.println("1. Звичайний одяг");
            System.out.println("2. Штани");
            System.out.println("3. Сорочка");
            System.out.println("4. Куртка");
            System.out.println("5. Взуття");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Виберіть тип: ");

            int type = Integer.parseInt(scanner.nextLine().trim());

            if (type == 0) {
                System.out.println("Повернення до головного меню");
                return;
            }
            if (type < 1 || type > 5) {
                throw new IllegalArgumentException("Неправильний тип одягу");
            }

            System.out.print("Назва: ");
            String name = scanner.nextLine();

            System.out.print("Розмір: ");
            String size = scanner.nextLine();

            System.out.print("Ціна: ");
            double price = readPrice(scanner);

            System.out.print("Кількість: ");
            int quantity = Integer.parseInt(scanner.nextLine().trim());

            Clothes item;

            if (type == 1) {
                item = new Clothes(name, size, price, quantity,
                        readCategory(scanner));
            } else if (type == 2) {
                System.out.print("Фасон штанів: ");
                item = new Pants(name, size, price, quantity,
                        scanner.nextLine());
            } else if (type == 3) {
                System.out.print("Тип рукава: ");
                item = new Shirts(name, size, price, quantity,
                        scanner.nextLine());
            } else if (type == 4) {
                System.out.print("Сезон: ");
                String season = scanner.nextLine();
                boolean waterproof = readYesNo(
                        scanner, "Водонепроникна? (так/ні): ");
                item = new Jacket(name, size, price, quantity,
                        season, waterproof);
            } else {
                System.out.print("Матеріал підошви: ");
                String soleMaterial = scanner.nextLine();
                boolean hasLaces = readYesNo(
                        scanner, "Є шнурки? (так/ні): ");
                item = new Shoes(name, size, price, quantity,
                        soleMaterial, hasLaces);
            }

            clothes.add(item);
            System.out.println("Об'єкт успішно створено!");
            System.out.println(item);

        } catch (NumberFormatException e) {
            System.out.println("Помилка! Введіть правильне число");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    /**
     * Виводить усі об'єкти колекції
     *
     * @param clothes колекція об'єктів
     */
    private static void printAll(ArrayList<Clothes> clothes) {
        if (clothes.isEmpty()) {
            System.out.println("Список одягу порожній");
            return;
        }

        System.out.println("\nСписок одягу:");
        printList(clothes);
    }

    /**
     * Виводить список об'єктів з нумерацією
     * Поліморфізм: викликається toString() конкретного підкласу
     *
     * @param list список для виведення
     */
    private static void printList(ArrayList<Clothes> list) {
        int index = 1;
        for (Clothes item : list) {
            System.out.println(index++ + ". Тип: "
                    + item.getClass().getSimpleName());
            System.out.println("   " + item);
        }
    }

    /**
     * Записує колекцію у файл
     *
     * @param clothes колекція об'єктів
     */
    private static void saveData(ArrayList<Clothes> clothes) {
        if (FileManager.save(clothes, FILE_NAME)) {
            System.out.println("Дані збережено у файл " + FILE_NAME
                    + " (" + clothes.size() + " об'єктів)");
        }
    }

    /**
     * Зчитує ціну (дозволяє кому як роздільник)
     *
     * @throws NumberFormatException якщо введено не число
     */
    private static double readPrice(Scanner scanner) {
        return Double.parseDouble(
                scanner.nextLine().trim().replace(',', '.'));
    }

    /**
     * Зчитує категорію одягу зі списку
     *
     * @throws IllegalArgumentException якщо номер категорії неправильний
     */
    private static ClothingCategory readCategory(Scanner scanner) {
        ClothingCategory[] categories = ClothingCategory.values();

        System.out.println("Категорії:");
        for (int i = 0; i < categories.length; i++) {
            System.out.println((i + 1) + ". " + categories[i]);
        }
        System.out.print("Виберіть категорію: ");

        int number = Integer.parseInt(scanner.nextLine().trim());

        if (number < 1 || number > categories.length) {
            throw new IllegalArgumentException("Неправильна категорія");
        }
        return categories[number - 1];
    }

    /**
     * Зчитує відповідь "так" або "ні"
     *
     * @param scanner сканер для введення
     * @param prompt текст запитання
     * @return true для "так", false для "ні"
     * @throws IllegalArgumentException якщо відповідь некоректна
     */
    private static boolean readYesNo(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String answer = scanner.nextLine().trim().toLowerCase();

        if (answer.equals("так") || answer.equals("y")
                || answer.equals("yes") || answer.equals("1")) {
            return true;
        }
        if (answer.equals("ні") || answer.equals("n")
                || answer.equals("no") || answer.equals("0")) {
            return false;
        }
        throw new IllegalArgumentException("Введіть 'так' або 'ні'");
    }
}