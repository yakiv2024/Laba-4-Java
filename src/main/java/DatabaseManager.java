import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Properties;

/**
 * Клас для роботи з базою даних PostgreSQL через JDBC
 * Параметри підключення зчитуються з конфігураційного файлу
 */
public class DatabaseManager {
    private static final String INSERT_SQL =
            "INSERT INTO clothes (type, name, size, price, quantity, category, "
            + "fit, sleeve_length, season, waterproof, sole_material, has_laces) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final String url;
    private final String user;
    private final String password;

    /**
     * Зчитує параметри підключення з конфігураційного файлу
     *
     * @param configPath шлях до файлу (наприклад, app.properties)
     * @throws IOException якщо файл не вдалося прочитати
     * @throws IllegalArgumentException якщо у файлі немає потрібного параметра
     */
    public DatabaseManager(String configPath) throws IOException {
        Properties properties = new Properties();

        try (Reader reader = new FileReader(configPath, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }

        url = getRequired(properties, "db.url");
        user = getRequired(properties, "db.user");
        password = getRequired(properties, "db.password");
    }

    /**
     * Повертає значення параметра або кидає виняток, якщо його немає
     */
    private static String getRequired(Properties properties, String key) {
        String value = properties.getProperty(key);

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "У конфігураційному файлі немає параметра " + key);
        }
        return value.trim();
    }

    /**
     * Повертає URL бази даних
     */
    public String getUrl() {
        return url;
    }

    /**
     * Повертає ім'я користувача бази даних
     */
    public String getUser() {
        return user;
    }

    /**
     * Відкриває нове підключення до бази даних
     *
     * @throws SQLException якщо підключитися не вдалося
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Перевіряє, чи вдається підключитися до бази даних
     *
     * @return true, якщо підключення успішне
     */
    public boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection.isValid(5);
        } catch (SQLException e) {
            System.out.println("Помилка підключення до БД: " + e.getMessage());
            return false;
        }
    }

    /**
     * Зберігає об'єкт у таблицю clothes (INSERT через PreparedStatement)
     * Поле type визначається за класом об'єкта
     *
     * @param item об'єкт для збереження
     * @return true, якщо запис додано
     */
    public boolean insert(Clothes item) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {

            fillStatement(statement, item);
            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Помилка збереження в БД: " + e.getMessage());
            return false;
        }
    }

    /**
     * Заповнює параметри запиту INSERT значеннями полів об'єкта
     * Поля, яких немає в класі об'єкта, записуються як NULL
     *
     * @param statement підготовлений запит
     * @param item об'єкт
     * @throws SQLException якщо не вдалося встановити параметр
     */
    static void fillStatement(PreparedStatement statement, Clothes item)
            throws SQLException {
        statement.setString(1, item.getClass().getSimpleName());
        statement.setString(2, item.getName());
        statement.setString(3, item.getSize());
        statement.setDouble(4, item.getPrice());
        statement.setInt(5, item.getQuantity());
        statement.setString(6, item.getCategory().name());

        statement.setNull(7, Types.VARCHAR);
        statement.setNull(8, Types.VARCHAR);
        statement.setNull(9, Types.VARCHAR);
        statement.setNull(10, Types.BOOLEAN);
        statement.setNull(11, Types.VARCHAR);
        statement.setNull(12, Types.BOOLEAN);

        if (item instanceof Pants) {
            statement.setString(7, ((Pants) item).getFit());
        } else if (item instanceof Shirts) {
            statement.setString(8, ((Shirts) item).getSleeveLength());
        } else if (item instanceof Jacket) {
            Jacket jacket = (Jacket) item;
            statement.setString(9, jacket.getSeason());
            statement.setBoolean(10, jacket.isWaterproof());
        } else if (item instanceof Shoes) {
            Shoes shoes = (Shoes) item;
            statement.setString(11, shoes.getSoleMaterial());
            statement.setBoolean(12, shoes.hasLaces());
        }
    }
}