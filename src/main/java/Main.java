import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;

/**
 * Головний клас програми для роботи з одягом
 * Демонструє наслідування, поліморфізм, роботу з файлами, пошук,
 * агрегацію, модифікацію, видалення елементів та власні винятки
 */
public class Main {
    private static final String FILE_NAME = "input.txt";
    private static final String STORE_NAME = "Clothes Shop";
    private static final String STORE_ADDRESS = "м. Суми";
    private static final String[] TYPE_NAMES =
            {"Pants", "Shirts", "Jacket", "Shoes"};

    /**
     * Точка входу в програму
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Store store = new Store(STORE_NAME, STORE_ADDRESS);
        loadStore(store);

        while (true) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    searchMenu(scanner, store);
                    break;
                case "2":
                    createObject(scanner, store);
                    break;
                case "3":
                    modifyObject(scanner, store);
                    break;
                case "4":
                    deleteObject(scanner, store);
                    break;
                case "5":
                    printAll(store);
                    break;
                case "6":
                    sortMenu(scanner, store);
                    break;
                case "7":
                    saveData(store);
                    System.out.println("Роботу завершено");
                    scanner.close();
                    return;
                default:
                    System.out.println("Помилка. Виберіть пункт від 1 до 7");
            }
        }
    }

    /**
     * Виводить головне меню
     */
    private static void printMainMenu() {
        System.out.println("\n МЕНЮ ПРОГРАМИ");
        System.out.println("1. Пошук об'єкта");
        System.out.println("2. Створити новий об'єкт");
        System.out.println("3. Модифікувати об'єкт");
        System.out.println("4. Видалити об'єкт");
        System.out.println("5. Вивести інформацію про всі об'єкти");
        System.out.println("6. Вивести відсортовану інформацію про всі об'єкти");
        System.out.println("7. Завершити роботу");
        System.out.print("Виберіть дію: ");
    }

    /**
     * Зчитує товари з файлу та додає їх у магазин через addNewClothes
     * Однакові товари з файлу об'єднуються, їхня кількість додається
     *
     * @param store магазин
     */
    private static void loadStore(Store store) {
        ArrayList<Clothes> loaded = FileManager.load(FILE_NAME);

        for (Clothes item : loaded) {
            store.addNewClothes(item, item.getQuantity());
        }

        System.out.println("Зчитано рядків з файлу: " + loaded.size());
        System.out.println("Магазин: " + store.getName() + " ("
                + store.getAddress() + "), товарів: " + store.getItemCount()
                + ", одиниць: " + store.getTotalQuantity());
    }

    /**
     * Підменю пошуку: вибір критерію або повернення до головного меню
     *
     * @param scanner сканер для введення
     * @param store магазин (його колекція не змінюється)
     */
    private static void searchMenu(Scanner scanner, Store store) {
        while (true) {
            System.out.println("\n ПОШУК ОБ'ЄКТА");
            System.out.println("1. За назвою (частина назви)");
            System.out.println("2. За типом одягу");
            System.out.println("3. За діапазоном ціни");
            System.out.println("4. За розміром");
            System.out.println("5. За UUID");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Виберіть критерій: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        runSearchByName(scanner, store);
                        break;
                    case "2":
                        runSearchByType(scanner, store);
                        break;
                    case "3":
                        runSearchByPrice(scanner, store);
                        break;
                    case "4":
                        runSearchBySize(scanner, store);
                        break;
                    case "5":
                        runSearchByUuid(scanner, store);
                        break;
                    case "0":
                        System.out.println("Повернення до головного меню");
                        return;
                    default:
                        System.out.println(
                                "Помилка. Виберіть пункт від 0 до 5");
                }
            } catch (NumberFormatException e) {
                System.out.println("Помилка! Введіть правильне число");
            } catch (IllegalArgumentException e) {
                System.out.println("Помилка! " + e.getMessage());
            }
        }
    }

    /**
     * Зчитує частину назви та виконує пошук за назвою
     */
    private static void runSearchByName(Scanner scanner, Store store) {
        System.out.print("Введіть назву або її частину: ");
        String text = scanner.nextLine().trim();

        if (text.isEmpty()) {
            throw new IllegalArgumentException("Текст пошуку не може бути порожнім");
        }
        printSearchResults(store.searchByName(text));
    }

    /**
     * Зчитує тип одягу та виконує пошук за типом
     */
    private static void runSearchByType(Scanner scanner, Store store) {
        System.out.println("Тип одягу:");
        for (int i = 0; i < TYPE_NAMES.length; i++) {
            System.out.println((i + 1) + ". " + TYPE_NAMES[i]);
        }
        System.out.print("Виберіть тип: ");

        int number = Integer.parseInt(scanner.nextLine().trim());

        if (number < 1 || number > TYPE_NAMES.length) {
            throw new IllegalArgumentException("Неправильний тип одягу");
        }
        printSearchResults(store.searchByType(TYPE_NAMES[number - 1]));
    }

    /**
     * Зчитує межі ціни та виконує пошук за діапазоном ціни
     */
    private static void runSearchByPrice(Scanner scanner, Store store) {
        System.out.print("Мінімальна ціна: ");
        double min = readPrice(scanner);

        System.out.print("Максимальна ціна: ");
        double max = readPrice(scanner);

        if (min < 0 || max < 0) {
            throw new IllegalArgumentException("Ціна не може бути від'ємною");
        }
        if (min > max) {
            throw new IllegalArgumentException(
                    "Мінімальна ціна більша за максимальну");
        }
        printSearchResults(store.searchByPriceRange(min, max));
    }

    /**
     * Зчитує розмір та виконує пошук за розміром
     */
    private static void runSearchBySize(Scanner scanner, Store store) {
        System.out.print("Введіть розмір: ");
        String size = scanner.nextLine().trim();

        if (size.isEmpty()) {
            throw new IllegalArgumentException("Розмір не може бути порожнім");
        }
        printSearchResults(store.searchBySize(size));
    }

    /**
     * Зчитує UUID рядком та шукає товар з таким ідентифікатором
     * Некоректний формат UUID обробляється в searchMenu без падіння програми
     */
    private static void runSearchByUuid(Scanner scanner, Store store) {
        System.out.print("Введіть UUID: ");
        Clothes found = store.findByUuid(scanner.nextLine());

        if (found == null) {
            System.out.println("Об'єкт з таким UUID не знайдено");
            return;
        }

        System.out.println("Знайдено:");
        System.out.println("   " + found);
    }

    /**
     * Виводить результати пошуку або повідомлення, що нічого не знайдено
     *
     * @param results знайдені об'єкти
     */
    private static void printSearchResults(ArrayList<Clothes> results) {
        if (results.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку");
            return;
        }

        System.out.println("Знайдено об'єктів: " + results.size());
        printList(results);
    }

    /**
     * Створює новий об'єкт обраного типу та додає його в магазин
     * Якщо такий товар уже є, збільшується його кількість
     *
     * @param scanner сканер для введення
     * @param store магазин, до якого додається товар
     */
    private static void createObject(Scanner scanner, Store store) {
        try {
            System.out.println("Тип одягу:");
            System.out.println("1. Штани");
            System.out.println("2. Сорочка");
            System.out.println("3. Куртка");
            System.out.println("4. Взуття");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Виберіть тип: ");

            int type = Integer.parseInt(scanner.nextLine().trim());

            if (type == 0) {
                System.out.println("Повернення до головного меню");
                return;
            }
            if (type < 1 || type > 4) {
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
                System.out.print("Фасон штанів: ");
                item = new Pants(name, size, price, quantity,
                        scanner.nextLine());
            } else if (type == 2) {
                System.out.print("Тип рукава: ");
                item = new Shirts(name, size, price, quantity,
                        scanner.nextLine());
            } else if (type == 3) {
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

            if (store.addNewClothes(item, quantity)) {
                System.out.println("Новий товар додано в магазин!");
                System.out.println(item);
            } else {
                System.out.println("Такий товар уже є в магазині. "
                        + "Кількість збільшено на " + quantity);
            }

        } catch (NumberFormatException e) {
            System.out.println("Помилка! Введіть правильне число");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    /**
     * Модифікує обраний об'єкт через метод store.update(...)
     *
     * @param scanner сканер для введення
     * @param store магазин
     */
    private static void modifyObject(Scanner scanner, Store store) {
        if (store.getItemCount() == 0) {
            System.out.println("У магазині немає товарів для модифікації");
            return;
        }

        ArrayList<Clothes> items = store.getItems();
        System.out.println("\n МОДИФІКАЦІЯ ОБ'ЄКТА");
        printList(items);
        System.out.print("Виберіть номер об'єкта (0 - скасувати): ");

        try {
            int index = Integer.parseInt(scanner.nextLine().trim());
            if (index == 0) {
                System.out.println("Повернення до головного меню");
                return;
            }
            if (index < 1 || index > items.size()) {
                System.out.println("Помилка! Об'єкт з таким номером не знайдено");
                return;
            }

            Clothes existing = items.get(index - 1);
            Clothes updated = FileManager.parseLine(existing.toFileString());

            System.out.println("\nОбрано: " + existing);
            System.out.println("Що потрібно змінити?");
            System.out.println("1. Назва");
            System.out.println("2. Розмір");
            System.out.println("3. Ціна");
            System.out.println("4. Кількість");

            if (updated instanceof Pants) {
                System.out.println("5. Фасон штанів");
            } else if (updated instanceof Shirts) {
                System.out.println("5. Тип рукава");
            } else if (updated instanceof Jacket) {
                System.out.println("5. Сезон");
                System.out.println("6. Водонепроникність");
            } else if (updated instanceof Shoes) {
                System.out.println("5. Матеріал підошви");
                System.out.println("6. Наявність шнурків");
            }
            System.out.println("0. Скасувати");
            System.out.print("Виберіть атрибут: ");

            String attr = scanner.nextLine().trim();

            switch (attr) {
                case "1":
                    System.out.print("Нова назва: ");
                    updated.setName(scanner.nextLine());
                    break;
                case "2":
                    System.out.print("Новий розмір: ");
                    updated.setSize(scanner.nextLine());
                    break;
                case "3":
                    System.out.print("Нова ціна: ");
                    updated.setPrice(readPrice(scanner));
                    break;
                case "4":
                    System.out.print("Нова кількість: ");
                    updated.setQuantity(Integer.parseInt(scanner.nextLine().trim()));
                    break;
                case "5":
                    if (updated instanceof Pants) {
                        System.out.print("Новий фасон штанів: ");
                        ((Pants) updated).setFit(scanner.nextLine());
                    } else if (updated instanceof Shirts) {
                        System.out.print("Новий тип рукава: ");
                        ((Shirts) updated).setSleeveLength(scanner.nextLine());
                    } else if (updated instanceof Jacket) {
                        System.out.print("Новий сезон: ");
                        ((Jacket) updated).setSeason(scanner.nextLine());
                    } else if (updated instanceof Shoes) {
                        System.out.print("Новий матеріал підошви: ");
                        ((Shoes) updated).setSoleMaterial(scanner.nextLine());
                    } else {
                        System.out.println("Помилка. Неправильний пункт");
                        return;
                    }
                    break;
                case "6":
                    if (updated instanceof Jacket) {
                        ((Jacket) updated).setWaterproof(
                                readYesNo(scanner, "Водонепроникна? (так/ні): "));
                    } else if (updated instanceof Shoes) {
                        ((Shoes) updated).setHasLaces(
                                readYesNo(scanner, "Є шнурки? (так/ні): "));
                    } else {
                        System.out.println("Помилка. Неправильний пункт");
                        return;
                    }
                    break;
                case "0":
                    System.out.println("Модифікацію скасовано");
                    return;
                default:
                    System.out.println("Помилка. Неправильний пункт меню");
                    return;
            }

            if (store.update(existing, updated)) {
                System.out.println("Об'єкт успішно оновлено!");
                System.out.println("Нові дані: " + updated);
            }
        } catch (InvalidFieldValueException | ObjectNotFoundException e) {
            System.out.println("Помилка! " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Помилка! Введіть правильне число");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    /**
     * Видаляє обраний об'єкт через метод store.delete(...)
     *
     * @param scanner сканер для введення
     * @param store магазин
     */
    private static void deleteObject(Scanner scanner, Store store) {
        if (store.getItemCount() == 0) {
            System.out.println("У магазині немає товарів для видалення");
            return;
        }

        ArrayList<Clothes> items = store.getItems();
        System.out.println("\n ВИДАЛЕННЯ ОБ'ЄКТА");
        printList(items);
        System.out.print("Виберіть номер об'єкта (0 - скасувати): ");

        try {
            int index = Integer.parseInt(scanner.nextLine().trim());
            if (index == 0) {
                System.out.println("Повернення до головного меню");
                return;
            }
            if (index < 1 || index > items.size()) {
                System.out.println("Помилка! Об'єкт з таким номером не знайдено");
                return;
            }

            Clothes existing = items.get(index - 1);
            System.out.println("Обрано для видалення: " + existing);

            if (!readYesNo(scanner, "Підтвердити видалення? (так/ні): ")) {
                System.out.println("Видалення скасовано");
                return;
            }

            if (store.delete(existing)) {
                System.out.println("Об'єкт успішно видалено!");
            }
        } catch (InvalidFieldValueException | ObjectNotFoundException e) {
            System.out.println("Помилка! " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Помилка! Введіть правильне число");
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка! " + e.getMessage());
        }
    }

    /**
     * Виводить інформацію про магазин та всі його товари
     *
     * @param store магазин
     */
    private static void printAll(Store store) {
        System.out.println("\n" + store);

        if (store.getItemCount() == 0) {
            System.out.println("У магазині немає товарів");
            return;
        }

        printList(store.getItems());
    }

    /**
     * Підменю сортування: вибір критерію або повернення до головного меню
     * Кожен критерій - лямбда-вираз Comparator (ClothesComparators)
     * Сортується копія списку, порядок у магазині не змінюється
     *
     * @param scanner сканер для введення
     * @param store магазин
     */
    private static void sortMenu(Scanner scanner, Store store) {
        if (store.getItemCount() == 0) {
            System.out.println("У магазині немає товарів");
            return;
        }

        while (true) {
            System.out.println("\n Оберіть критерій сортування:");
            System.out.println("1. Сортувати за назвою (А-Я)");
            System.out.println("2. Сортувати за ціною (за зростанням)");
            System.out.println("3. Сортувати за кількістю (за спаданням)");
            System.out.println("4. Сортувати за типом одягу");
            System.out.println("0. Повернутися в головне меню");
            System.out.print("Виберіть критерій: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    printSorted(store, ClothesComparators.byName(), "за назвою");
                    break;
                case "2":
                    printSorted(store, ClothesComparators.byPrice(), "за ціною");
                    break;
                case "3":
                    printSorted(store, ClothesComparators.byQuantityDesc(),
                            "за кількістю");
                    break;
                case "4":
                    printSorted(store, ClothesComparators.byType(), "за типом");
                    break;
                case "0":
                    System.out.println("Повернення до головного меню");
                    return;
                default:
                    System.out.println("Помилка. Виберіть пункт від 0 до 4");
            }
        }
    }

    /**
     * Сортує товари магазину за заданим критерієм і виводить результат
     *
     * @param store магазин
     * @param comparator критерій сортування
     * @param title назва критерію для заголовка
     */
    private static void printSorted(Store store, Comparator<Clothes> comparator,
                                    String title) {
        System.out.println("\nТовари, відсортовані " + title + ":");
        printList(store.getSortedItems(comparator));
    }

    /**
     * Виводить список об'єктів з нумерацією
     * Спочатку короткий опис (тип, назва, UUID), потім повна інформація
     * Поліморфізм: викликається toString() конкретного підкласу
     *
     * @param list список для виведення
     */
    private static void printList(ArrayList<Clothes> list) {
        int index = 1;
        for (Clothes item : list) {
            System.out.println(index++ + ". " + item.getShortInfo());
            System.out.println("   " + item);
        }
    }

    /**
     * Записує товари магазину у файл
     *
     * @param store магазин
     */
    private static void saveData(Store store) {
        if (FileManager.save(store.getItems(), FILE_NAME)) {
            System.out.println("Дані збережено у файл " + FILE_NAME
                    + " (" + store.getItemCount() + " товарів)");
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