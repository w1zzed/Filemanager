package org.rzsp.filemanager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

public class TestFileValidator {

    // === Тесты для validateSourceFileAndGetFile ===

    @Test
    void pathToSourceFileOrDirectoryIsCorrect() throws IOException {
        File tempFile = File.createTempFile("text", ".txt");
        tempFile.deleteOnExit();

        File result = FileValidator.validateSourceFileAndGetFile(tempFile.getAbsolutePath());
        assertNotNull(result);
        assertTrue(result.exists());
        assertEquals(tempFile.getAbsoluteFile(), result.getAbsoluteFile());
    }

    @Test
    void pathToSourceFileOrDirectoryIsNull() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileValidator.validateSourceFileAndGetFile(null)
        );
        assertEquals("Field \"Source file\" is null or blank", exception.getMessage());
    }

    @Test
    void pathToSourceFileOrDirectoryIsBlank() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileValidator.validateSourceFileAndGetFile("")
        );
        assertEquals("Field \"Source file\" is null or blank", exception.getMessage());
    }

    @Test
    void pathToSourceFileOrDirectoryIsSpaces() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileValidator.validateSourceFileAndGetFile("   ")
        );
        assertEquals("Field \"Source file\" is null or blank", exception.getMessage());
    }

    @Test
    void sourceFileIsNotExist() {
        // Генерируем уникальное имя, которого точно нет
        String uniqueFileName = "nonexistent_file_" + System.currentTimeMillis() + ".tmp";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileValidator.validateSourceFileAndGetFile(uniqueFileName)
        );

        String message = exception.getMessage();
        assertTrue(message.contains("is not found"),
                "Expected 'is not found' in message, but got: " + message);
        assertTrue(message.contains(uniqueFileName),
                "Expected file name in message, but got: " + message);
    }

    // === Тесты для validateDestinationAndGetFile ===

    @Test
    void pathToDestinationDirectoryIsCorrect() throws IOException {
        File tempDir = Files.createTempDirectory("dest_test").toFile();
        tempDir.deleteOnExit();

        File result = FileValidator.validateDestinationAndGetFile(tempDir.getAbsolutePath());
        assertNotNull(result);
        assertTrue(result.exists());
        assertTrue(result.isDirectory());
        assertEquals(tempDir.getAbsoluteFile(), result.getAbsoluteFile());
    }

    @Test
    void pathToDestinationDirectoryIsNull() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileValidator.validateDestinationAndGetFile(null)
        );
        assertEquals("Field \"Destination\" is null or blank", exception.getMessage());
    }

    @Test
    void pathToDestinationDirectoryIsBlank() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileValidator.validateDestinationAndGetFile("")
        );
        assertEquals("Field \"Destination\" is null or blank", exception.getMessage());
    }

    @Test
    void pathToDestinationDirectoryIsSpaces() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileValidator.validateDestinationAndGetFile("   ")
        );
        assertEquals("Field \"Destination\" is null or blank", exception.getMessage());
    }
}