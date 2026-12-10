import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Тести читання конфігурації та обробки помилок DatabaseManager
 * Для цих тестів запущена база даних не потрібна
 */
public class DatabaseManagerTest {

    @TempDir
    File tempDir;

    /**
     * Створює тимчасовий конфігураційний файл з заданим вмістом
     */
    private String createConfig(String content) throws IOException {
        File file = new File(tempDir, "test.properties");

        try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
            writer.write(content);
        }
        return file.getPath();
    }

    /**
     * Параметри підключення коректно зчитуються з файлу
     */
    @Test
    void testReadConfig() throws IOException {
        String path = createConfig("db.url=jdbc:postgresql://localhost:5432/test\n"
                + "db.user=student\n"
                + "db.password=secret\n");

        DatabaseManager database = new DatabaseManager(path);

        assertEquals("jdbc:postgresql://localhost:5432/test", database.getUrl());
        assertEquals("student", database.getUser());
    }

    /**
     * Відсутній параметр у файлі викликає помилку
     */
    @Test
    void testMissingParameter() throws IOException {
        String path = createConfig("db.url=jdbc:postgresql://localhost:5432/test\n"
                + "db.user=student\n");

        assertThrows(IllegalArgumentException.class, () -> {
            new DatabaseManager(path);
        });
    }

    /**
     * Неіснуючий конфігураційний файл викликає IOException
     */
    @Test
    void testMissingFile() {
        String path = new File(tempDir, "missing.properties").getPath();

        assertThrows(IOException.class, () -> {
            new DatabaseManager(path);
        });
    }

    /**
     * Якщо БД недоступна, помилка обробляється і програма не падає
     */
    @Test
    void testUnavailableDatabase() throws IOException {
        String path = createConfig(
                "db.url=jdbc:postgresql://localhost:1/none?connectTimeout=2\n"
                + "db.user=student\n"
                + "db.password=secret\n");

        DatabaseManager database = new DatabaseManager(path);

        assertFalse(database.testConnection());
        assertFalse(database.insert(new Pants("Nike", "M", 1200, 1, "Slim")));
    }
}