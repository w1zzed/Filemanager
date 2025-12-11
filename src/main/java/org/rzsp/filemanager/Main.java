
package org.rzsp.filemanager;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

/**
 * Точка входа в консольное приложение для копирования файлов и анализа их размеров.
 *
 * <p>Приложение принимает два аргумента командной строки:
 * <ul>
 *   <li><b>Источник</b> — путь к файлу или директории, подлежащей копированию;</li>
 *   <li><b>Назначение</b> — путь к существующей (или создаваемой) целевой директории.</li>
 * </ul>
 *
 * <p>Основные этапы выполнения:
 * <ol>
 *   <li>Валидация аргументов;</li>
 *   <li>Анализ структуры источника — вывод размера каждого файла (в байтах);</li>
 *   <li>Рекурсивное копирование содержимого;</li>
 *   <li>Финальный отчёт — общий объём скопированных данных.</li>
 * </ol>
 *
 * <p>Все операции сопровождаются логированием (уровень {@code INFO} и {@code DEBUG}),
 * а исключительные ситуации обрабатываются централизованно.
 *
 * @see FileManager
 * @see FileValidator
 */
public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);

    /**
     * Запускает приложение с заданными аргументами.
     *
     * <p>Поддерживаемый формат вызова:
     * <pre>{@code
     * java -jar fileManager-1.0.jar <source> <destination>
     * }</pre>
     *
     * <p>Примеры:
     * <ul>
     *   <li>{@code java -jar fm.jar "C:\data\report.pdf" "D:\backup"}</li>
     *   <li>{@code java -jar fm.jar "/home/user/docs" "/mnt/backup/docs"}</li>
     * </ul>
     *
     * <p>Если аргументы некорректны или операция завершается с ошибкой,
     * приложение завершает работу с кодом 0 (всегда), но выводит диагностическое сообщение.
     *
     * @param args массив аргументов командной строки:
     *             <ul>
     *               <li>{@code args[0]} — путь к источнику (файл или директория);</li>
     *               <li>{@code args[1]} — путь к целевой директории.</li>
     *             </ul>
     */
    public static void main(String[] args) {
        logger.info("Application started");

        try {
            if (args.length != 2) {
                logger.error("Invalid number of arguments. Usage: <source> <destination>");
                return;
            }

            String sourcePath = args[0];
            String destPath = args[1];

            FileManager fileManager = new FileManager(sourcePath, destPath);
            File source = fileManager.getSourceFileOrDirectory();

            // Анализ содержимого источника
            if (source.isDirectory()) {
                logger.info("Analyzing directory: {}", source.getAbsolutePath());
                fileManager.logFileSizeForEachFile(source);
            } else {
                logger.info("Analyzing file: {} (size: {} bytes)", source.getName(), source.length());
            }

            // Выполнение копирования
            fileManager.copy();

            // Финальный отчёт
            long totalBytes = fileManager.getSourceSize();
            logger.info("Operation completed successfully. Total copied: {} bytes", totalBytes);

        } catch (Exception e) {
            logger.error("Application terminated due to an unrecoverable error", e);
        } finally {
            logger.info("Application finished");
        }
    }
}