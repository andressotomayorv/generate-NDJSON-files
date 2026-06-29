package org.bbva.com.execute;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ValidationExecuteTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldThrowExceptionWhenArgumentsAreNull() {
        ValidationExecute validation = new ValidationExecute(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                validation::argumentValidation
        );

        assertEquals("Null argument", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenArgumentsAreEmpty() {
        ValidationExecute validation = new ValidationExecute(new String[]{});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                validation::argumentValidation
        );

        assertEquals("No arguments provided", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenFirstArgumentIsBlank() {
        ValidationExecute validation = new ValidationExecute(new String[]{"   "});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                validation::argumentValidation
        );

        assertEquals("First argument cannot be blank", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenPathDoesNotExist() {
        Path file = tempDir.resolve("config.json");

        ValidationExecute validation =
                new ValidationExecute(new String[]{file.toString()});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                validation::argumentValidation
        );

        assertEquals("Path does not exist", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenPathIsNotAFile() {
        ValidationExecute validation =
                new ValidationExecute(new String[]{tempDir.toString()});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                validation::argumentValidation
        );

        assertEquals("Path is not a File", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenExtensionIsNotJson() throws IOException {

        Path txt = tempDir.resolve("config.txt");

        Files.writeString(txt, "test");

        ValidationExecute validation =
                new ValidationExecute(new String[]{txt.toString()});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                validation::argumentValidation
        );

        assertEquals("Path is not a json file", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenJsonIsInvalid() throws IOException {

        Path json = tempDir.resolve("config.json");

        Files.writeString(json, "{ invalid json ");

        ValidationExecute validation =
                new ValidationExecute(new String[]{json.toString()});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                validation::argumentValidation
        );

        assertEquals(
                "Invalid configuration file, valid attributes",
                exception.getMessage()
        );

        assertNotNull(exception.getCause());
    }

    @Test
    void shouldReturnConfigurationWhenJsonIsValid() throws IOException {

        Path source = Files.createDirectory(tempDir.resolve("source"));
        Path target = Files.createDirectory(tempDir.resolve("target"));

        Path json = tempDir.resolve("config.json");

        Files.writeString(json,
                """
                {
                  "source":"%s",
                  "target":"%s",
                  "linesForFile":5
                }
                """.formatted(
                        source.toString().replace("\\", "\\\\"),
                        target.toString().replace("\\", "\\\\")
                ));

        ValidationExecute validation =
                new ValidationExecute(new String[]{json.toString()});

        ConfigurationInputDTO dto =
                validation.argumentValidation().getArguments();

        assertNotNull(dto);
        assertEquals(source.toString(), dto.source());
        assertEquals(target.toString(), dto.target());
        assertEquals(5, dto.linesForFile());
    }

    @Test
    void shouldThrowExceptionWhenBeanValidationFails() throws IOException {

        Path json = tempDir.resolve("config.json");

        Files.writeString(json,
                """
                {
                  "source":"",
                  "target":"",
                  "linesForFile":0
                }
                """);

        ValidationExecute validation =
                new ValidationExecute(new String[]{json.toString()});

        validation.argumentValidation();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                validation::getArguments
        );

        String message = exception.getMessage();

        assertTrue(message.contains("source"));
        assertTrue(message.contains("target"));
        assertTrue(message.contains("linesForFile"));
    }
}