package org.rzsp.filemanager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;

/**
 * Предоставляет статические методы для валидации путей к файлам и директориям.
 *
 * <p>Класс гарантирует корректность входных данных перед их использованием
 * в операциях копирования. Валидация включает:
 * <ul>
 *   <li>проверку на {@code null} и пустоту (включая строки, состоящие только из пробелов);</li>
 *   <li>проверку существования пути;</li>
 *   <li>проверку прав на чтение (для источника);</li>
 *   <li>проверку, что целевой путь — это директория (или может ею стать).</li>
 * </ul>
 *
 * <p>В случае некорректных входных данных выбрасываются исключения
 * с понятными диагностическими сообщениями, что упрощает отладку
 * и повышает надёжность приложения.
 *
 * <p><b>Implementation note:</b> Все методы — статические, без сохранения состояния.
 *           Класс потокобезопасен и может использоваться в многопоточной среде.
 */
public class FileValidator {

    private static final Logger logger = LogManager.getLogger(FileValidator.class);

    /**
     * Проверяет корректность пути к исходному файлу или директории.
     *
     * <p>Выполняет следующие проверки:
     * <ol>
     *   <li>Путь не {@code null} и не пуст (включая строки с пробелами);</li>
     *   <li>Файл или директория существует;</li>
     *   <li>Объект доступен для чтения.</li>
     * </ol>
     *
     * <p>В случае успеха возвращает {@link File}, соответствующий пути.
     *
     * @param path путь к проверяемому файлу или директории
     * @return объект {@link File}, прошедший валидацию
     * @throws IllegalArgumentException если путь {@code null}, пуст, или объект не существует
     * @throws IOException если объект существует, но недоступен для чтения
     */
    public static File validateSourceFileAndGetFile(String path) throws IOException {
        logger.debug("Validating source path: '{}'", path);

        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Field \"Source file\" is null or blank");
        }

        File file = new File(path);

        if (!file.exists()) {
            throw new IllegalArgumentException("File \"" + file.getAbsolutePath() + "\" is not found");
        }

        if (!file.canRead()) {
            throw new IOException("File \"" + file.getAbsolutePath() + "\" is not readable");
        }

        logger.debug("Source path validation succeeded");
        return file;
    }

    /**
     * Проверяет и, при необходимости, создаёт целевую директорию.
     *
     * <p>Выполняет следующие действия:
     * <ol>
     *   <li>Проверяет, что путь не {@code null} и не пуст;</li>
     *   <li>Если путь существует и не является директорией — ошибка;</li>
     *   <li>Если путь не существует — пытается создать всю иерархию родительских директорий.</li>
     * </ol>
     *
     * <p>В случае успеха возвращает {@link File}, представляющий целевую директорию.
     *
     * @param path путь к целевой директории
     * @return объект {@link File}, представляющий директорию назначения
     * @throws IllegalArgumentException если путь {@code null}, пуст, или существует как не-директория
     * @throws IOException если не удалось создать директорию (включая родительские)
     */
    public static File validateDestinationAndGetFile(String path) throws IOException {
        logger.debug("Validating destination path: '{}'", path);

        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Field \"Destination\" is null or blank");
        }

        File dir = new File(path);

        if (dir.exists() && !dir.isDirectory()) {
            throw new IllegalArgumentException(dir.getAbsolutePath() + " must be a directory");
        }

        // Создаём всю иерархию директорий, если они отсутствуют
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Failed to create destination directory (or its parents): " + dir.getAbsolutePath());
        }

        logger.debug("Destination path validation succeeded");
        return dir;
    }
}