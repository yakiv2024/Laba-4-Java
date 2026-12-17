import java.util.ArrayList;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Графічний інтерфейс (JavaFX) для магазину одягу
 * Дозволяє додавати товари, переглядати короткий список (тип, назва, UUID)
 * та знаходити товар за UUID з виведенням повної інформації
 * Запуск: mvn javafx:run
 */
public class MainApp extends Application {
    private static final String FILE_NAME = "input.txt";
    private static final String[] TYPES = {"Штани", "Сорочка", "Куртка", "Взуття"};
    private static final String[] EXTRA_LABELS =
            {"Фасон:", "Тип рукава:", "Сезон:", "Матеріал підошви:"};

    private final Store store = new Store("Clothes Shop", "м. Суми");
    private final ObservableList<String> shortList = FXCollections.observableArrayList();

    private ComboBox<String> typeBox;
    private TextField nameField;
    private TextField sizeField;
    private TextField priceField;
    private TextField quantityField;
    private Label extraLabel;
    private TextField extraField;
    private CheckBox flagBox;
    private Label addStatus;

    private ListView<String> listView;
    private TextField uuidField;
    private TextArea resultArea;

    /**
     * Точка входу для запуску GUI
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Створює вікно програми: форма додавання, список товарів, пошук за UUID
     *
     * @param stage головне вікно
     */
    @Override
    public void start(Stage stage) {
        loadStore();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setLeft(createAddForm());
        root.setCenter(createListBlock());
        root.setBottom(createSearchBlock());

        refreshList();

        stage.setTitle("Магазин одягу - UUID");
        stage.setScene(new Scene(root, 900, 600));
        stage.show();
    }

    /**
     * Зчитує товари з файлу input.txt і додає їх у магазин
     */
    private void loadStore() {
        ArrayList<Clothes> loaded = FileManager.load(FILE_NAME);

        for (Clothes item : loaded) {
            store.addNewClothes(item, item.getQuantity());
        }
    }

    /**
     * Створює форму додавання нового товару
     *
     * @return блок з формою
     */
    private VBox createAddForm() {
        typeBox = new ComboBox<>(FXCollections.observableArrayList(TYPES));
        typeBox.getSelectionModel().select(0);

        nameField = new TextField();
        sizeField = new TextField();
        priceField = new TextField();
        quantityField = new TextField("1");
        extraLabel = new Label(EXTRA_LABELS[0]);
        extraField = new TextField();
        flagBox = new CheckBox();
        flagBox.setVisible(false);
        addStatus = new Label();
        addStatus.setWrapText(true);

        typeBox.setOnAction(event -> updateTypeFields());

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.addRow(0, new Label("Тип:"), typeBox);
        form.addRow(1, new Label("Назва:"), nameField);
        form.addRow(2, new Label("Розмір:"), sizeField);
        form.addRow(3, new Label("Ціна:"), priceField);
        form.addRow(4, new Label("Кількість:"), quantityField);
        form.addRow(5, extraLabel, extraField);
        form.add(flagBox, 1, 6);

        Button addButton = new Button("Додати");
        addButton.setOnAction(event -> addClothes());

        VBox box = new VBox(10, new Label("Новий товар"), form, addButton, addStatus);
        box.setPadding(new Insets(0, 10, 0, 0));
        box.setPrefWidth(320);
        return box;
    }

    /**
     * Змінює підпис додаткового поля і прапорця залежно від обраного типу
     */
    private void updateTypeFields() {
        int type = typeBox.getSelectionModel().getSelectedIndex();

        extraLabel.setText(EXTRA_LABELS[type]);
        flagBox.setVisible(type >= 2);
        flagBox.setSelected(false);

        if (type == 2) {
            flagBox.setText("Водонепроникна");
        } else if (type == 3) {
            flagBox.setText("Є шнурки");
        }
    }

    /**
     * Створює товар з даних форми та додає його в магазин
     * Помилки введення показуються в повідомленні під формою
     */
    private void addClothes() {
        try {
            int type = typeBox.getSelectionModel().getSelectedIndex();
            String name = nameField.getText();
            String size = sizeField.getText();
            double price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            int quantity = Integer.parseInt(quantityField.getText().trim());
            String extra = extraField.getText();

            Clothes item;

            if (type == 0) {
                item = new Pants(name, size, price, quantity, extra);
            } else if (type == 1) {
                item = new Shirts(name, size, price, quantity, extra);
            } else if (type == 2) {
                item = new Jacket(name, size, price, quantity, extra, flagBox.isSelected());
            } else {
                item = new Shoes(name, size, price, quantity, extra, flagBox.isSelected());
            }

            if (store.addNewClothes(item, quantity)) {
                addStatus.setText("Додано: " + item.getShortInfo());
            } else {
                addStatus.setText("Такий товар уже є. Кількість збільшено на " + quantity);
            }

            refreshList();
            clearForm();
        } catch (NumberFormatException e) {
            addStatus.setText("Помилка: ціна і кількість мають бути числами");
        } catch (IllegalArgumentException e) {
            addStatus.setText("Помилка: " + e.getMessage());
        }
    }

    /**
     * Очищає поля форми після успішного додавання
     */
    private void clearForm() {
        nameField.clear();
        sizeField.clear();
        priceField.clear();
        quantityField.setText("1");
        extraField.clear();
        flagBox.setSelected(false);
    }

    /**
     * Створює блок зі скороченим списком усіх товарів
     * Клік по рядку підставляє UUID товару в поле пошуку
     *
     * @return блок зі списком
     */
    private VBox createListBlock() {
        listView = new ListView<>(shortList);

        listView.getSelectionModel().selectedIndexProperty().addListener(
                (observable, oldValue, newValue) -> {
                    int index = newValue.intValue();
                    ArrayList<Clothes> items = store.getItems();

                    if (index >= 0 && index < items.size()) {
                        uuidField.setText(items.get(index).getUuid().toString());
                    }
                });

        VBox box = new VBox(10, new Label("Усі товари (коротко)"), listView);
        return box;
    }

    /**
     * Оновлює скорочений список товарів: тип, назва та UUID
     */
    private void refreshList() {
        shortList.clear();

        for (Clothes item : store.getItems()) {
            shortList.add(item.getShortInfo());
        }
    }

    /**
     * Створює блок пошуку товару за UUID
     *
     * @return блок пошуку
     */
    private VBox createSearchBlock() {
        uuidField = new TextField();
        uuidField.setPromptText("Введіть UUID або клацніть товар у списку");
        uuidField.setPrefWidth(420);

        Button findButton = new Button("Знайти");
        findButton.setOnAction(event -> findByUuid());

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefRowCount(4);

        HBox line = new HBox(10, new Label("UUID:"), uuidField, findButton);
        VBox box = new VBox(10, line, resultArea);
        box.setPadding(new Insets(10, 0, 0, 0));
        return box;
    }

    /**
     * Шукає товар за UUID з поля вводу і показує повну інформацію
     * або повідомлення про помилку чи відсутність товару
     */
    private void findByUuid() {
        try {
            Clothes found = store.findByUuid(uuidField.getText());

            if (found == null) {
                resultArea.setText("Об'єкт з таким UUID не знайдено");
            } else {
                resultArea.setText("Тип: " + found.getClass().getSimpleName()
                        + "\n" + found);
            }
        } catch (IllegalArgumentException e) {
            resultArea.setText("Помилка: " + e.getMessage());
        }
    }
}