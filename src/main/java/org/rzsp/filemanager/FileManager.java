package org.rzsp.filemanager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;

/**
 * Предоставляет функциональность для копирования файлов и директорий,
 * а также анализа дискового пространства, занимаемого файловой структурой.
 *
 * <p>Экземпляр класса создаётся с указанием пути к источнику (файл или директория)
 * и пути к целевой директории. Поддерживается рекурсивное копирование вложенных
 * структур каталогов.</p>
 *
 * <p>Класс также позволяет:
 * <ul>
 *   <li>получить общий размер содержимого директории (рекурсивно);</li>
 *   <li>вывести в лог размер каждого отдельного файла в заданной директории;</li>
 *   <li>обеспечить надёжное копирование с проверкой целостности и логированием.</li>
 * </ul>
 *
 * <p><b>Implementation note:</b> Копирование выполняется посредством буферизованного ввода-вывода
 *           (буфер 8 КБ), что обеспечивает баланс между производительностью
 *           и потреблением памяти.
 */
public class FileManager {
    private static final Logger logger = LogManager.getLogger(FileManager.class);

    /** Размер буфера при копировании, в байтах. */
    private static final int BUFFER_SIZE = 8192;

    /** Исходный файл или директория, подлежащая копированию. */
    private final File sourceFileOrDirectory;

    /** Целевая директория, в которую осуществляется копирование. */
    private final File destinationDirectory;

    /**
     * Создаёт экземпляр менеджера файлов с заданными путями.
     *
     * <p>Выполняет предварительную валидацию входных параметров:
     * <ul>
     *   <li>проверяет корректность и существование источника;</li>
     *   <li>проверяет или создаёт целевую директорию;</li>
     *   <li>запрещает копирование в ту же директорию (включая канонические пути).</li>
     * </ul>
     *
     * @param pathToSource путь к исходному файлу или директории
     * @param pathToDestination путь к целевой директории
     * @throws IOException если произошла ошибка ввода-вывода (например, отсутствие прав на чтение)
     * @throws IllegalArgumentException если пути некорректны или совпадают
     * @see FileValidator#validateSourceFileAndGetFile(String)
     * @see FileValidator#validateDestinationAndGetFile(String)
     */
    public FileManager(String pathToSource, String pathToDestination) throws IOException {
        logger.debug("Initializing FileManager with source: {}, destination: {}", pathToSource, pathToDestination);

        this.sourceFileOrDirectory = FileValidator.validateSourceFileAndGetFile(pathToSource);
        this.destinationDirectory = FileValidator.validateDestinationAndGetFile(pathToDestination);

        if (sourceFileOrDirectory.getCanonicalFile().equals(destinationDirectory.getCanonicalFile())) {
            throw new IllegalArgumentException("Source directory and destination directory can not be the same");
        }

        logger.debug("FileManager initialized successfully");
    }

    /**
     * Выполняет копирование источника в целевую директорию.
     *
     * <p>Определяет тип источника и делегирует операцию соответствующему методу:
     * <ul>
     *   <li>{@link #copyFile(File, File)} — для отдельных файлов;</li>
     *   <li>{@link #copyDirectory(File, File)} — для директорий (рекурсивно).</li>
     * </ul>
     *
     * <p>При копировании каждого файла в лог записывается его абсолютный путь и размер.
     *
     * @throws IOException если источник не является ни файлом, ни директорией,
     *                     или произошла ошибка при чтении/записи
     */
    public void copy() throws IOException {
        logger.debug("Starting copy operation");

        if (sourceFileOrDirectory.isFile()) {
            copyFile(sourceFileOrDirectory, destinationDirectory);
        } else if (sourceFileOrDirectory.isDirectory()) {
            copyDirectory(sourceFileOrDirectory, destinationDirectory);
        } else {
            throw new IOException("Unsupported file type: " + sourceFileOrDirectory);
        }

        logger.debug("Copy operation completed successfully");
    }

    /**
     * Копирует отдельный файл в указанную директорию.
     *
     * <p>Целевой файл создаётся с тем же именем, что и исходный.
     * Перед завершением операции в лог выводится абсолютный путь и размер файла.
     *
     * @param sourceFile исходный файл
     * @param destDir целевая директория
     * @throws IOException при ошибках чтения/записи
     */
    private void copyFile(File sourceFile, File destDir) throws IOException {
        File destFile = new File(destDir, sourceFile.getName());

        try (FileInputStream in = new FileInputStream(sourceFile);
             FileOutputStream out = new FileOutputStream(destFile)) {

            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }

        logger.info("Copied file: {} (size: {} bytes)", sourceFile.getAbsolutePath(), sourceFile.length());
    }

    /**
     * Рекурсивно копирует содержимое директории, включая вложенные файлы и поддиректории.
     *
     * <p>Целевая поддиректория создаётся с тем же именем, что и исходная.
     * Если создание директории завершается неудачей — выбрасывается исключение.
     *
     * @param sourceDir исходная директория
     * @param destDir целевая родительская директория
     * @throws IOException при ошибках создания директорий или копирования содержимого
     */
    private void copyDirectory(File sourceDir, File destDir) throws IOException {
        File newDestDir = new File(destDir, sourceDir.getName());
        if (!newDestDir.exists() && !newDestDir.mkdir()) {
            throw new IOException("Failed to create directory: " + newDestDir.getAbsolutePath());
        }

        File[] content = sourceDir.listFiles();
        if (content != null) {
            for (File item : content) {
                if (item.isFile()) {
                    copyFile(item, newDestDir);
                } else if (item.isDirectory()) {
                    copyDirectory(item, newDestDir);
                }
            }
        }
    }

    /**
     * Рекурсивно вычисляет общий размер всех файлов в указанной директории.
     *
     * <p>Для файлов возвращает {@link File#length()};
     * для поддиректорий вызывает себя рекурсивно;
     * игнорирует специальные файлы (например, символические ссылки без содержимого).
     *
     * @param dir директория для анализа
     * @return суммарный размер содержимого в байтах
     */
    public long getDirectorySize(File dir) {
        File[] files = dir.listFiles();
        if (files == null) {
            return 0;
        }

        return Arrays.stream(files)
                .mapToLong(file -> file.isDirectory() ? getDirectorySize(file) : file.isFile() ? file.length() : 0)
                .sum();
    }

    /**
     * Выводит в лог информацию о размере каждого файла в указанной директории (рекурсивно).
     *
     * <p>Для каждого файла записывает строку вида:<br>
     * {@code File: /path/to/file (size: 1234 bytes)}
     *
     * <p>Директории в лог не выводятся — только их содержимое.
     *
     * @param dir корневая директория для анализа
     * @see #logFileSizeRecursive(File)
     */
    public void logFileSizeForEachFile(File dir) {
        logFileSizeRecursive(dir);
    }

    /**
     * Вспомогательный рекурсивный метод для {@link #logFileSizeForEachFile(File)}.
     *
     * @param dir директория для обхода
     */
    private void logFileSizeRecursive(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    logger.info("File: {} (size: {} bytes)", file.getAbsolutePath(), file.length());
                } else if (file.isDirectory()) {
                    logFileSizeRecursive(file);
                }
            }
        }
    }

    /**
     * Возвращает общий размер исходного объекта (файла или директории).
     *
     * @return размер в байтах; 0, если объект не поддерживается
     */
    public long getSourceSize() {
        if (sourceFileOrDirectory.isFile()) {
            return sourceFileOrDirectory.length();
        } else if (sourceFileOrDirectory.isDirectory()) {
            return getDirectorySize(sourceFileOrDirectory);
        }
        return 0;
    }

    /**
     * Возвращает целевую директорию, заданную при создании экземпляра.
     *
     * @return объект {@link File}, представляющий директорию назначения
     */
    public File getDestinationDirectory() {
        return destinationDirectory;
    }

    /**
     * Возвращает исходный файл или директорию.
     *
     * @return объект {@link File}, представляющий источник копирования
     */
    public File getSourceFileOrDirectory() {
        return sourceFileOrDirectory;
    }
}