package org.bbva.com.read;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FileReadingServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldThrowExceptionWhenDirectoryDoesNotExist() {

        Path directory = tempDir.resolve("notExists");

        FileReadingService service = new FileReadingService(directory);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                service::totalFiles
        );

        assertEquals(
                "The destination path does not contain files.",
                exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionWhenPathIsAFile() throws IOException {

        Path file = tempDir.resolve("file.json");

        Files.writeString(file, "{}");

        FileReadingService service = new FileReadingService(file);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                service::totalFiles
        );

        assertEquals(
                "The destination path is not a valid directory.",
                exception.getMessage()
        );
    }

    @Test
    void shouldReturnZeroWhenDirectoryIsEmpty() {

        FileReadingService service = new FileReadingService(tempDir);

        assertEquals(0, service.totalFiles());
    }

    @Test
    void shouldCountOnlyJsonFiles() throws IOException {

        Files.writeString(tempDir.resolve("one.json"), "{}");
        Files.writeString(tempDir.resolve("two.json"), "{}");
        Files.writeString(tempDir.resolve("three.json"), "{}");

        Files.writeString(tempDir.resolve("notes.txt"), "hello");
        Files.writeString(tempDir.resolve("image.png"), "data");

        FileReadingService service = new FileReadingService(tempDir);

        assertEquals(3, service.totalFiles());
    }

    @Test
    void shouldReadAllJsonFiles() throws IOException {

        Files.writeString(tempDir.resolve("one.json"), "{\"id\":1}");
        Files.writeString(tempDir.resolve("two.json"), "{\"id\":2}");

        FileReadingService service = new FileReadingService(tempDir);

        try (Stream<String> stream = service.startReading()) {

            List<String> contents = stream.toList();

            assertEquals(2, contents.size());

            assertTrue(contents.contains("{\"id\":1}"));
            assertTrue(contents.contains("{\"id\":2}"));
        }
    }

    @Test
    void shouldIgnoreFilesThatAreNotJson() throws IOException {

        Files.writeString(tempDir.resolve("one.json"), "{\"id\":1}");
        Files.writeString(tempDir.resolve("file.txt"), "text");
        Files.writeString(tempDir.resolve("another.csv"), "1,2,3");

        FileReadingService service = new FileReadingService(tempDir);

        try (Stream<String> stream = service.startReading()) {

            List<String> contents = stream.toList();

            assertEquals(1, contents.size());
            assertEquals("{\"id\":1}", contents.get(0));
        }
    }

    @Test
    void shouldReturnEmptyStreamWhenDirectoryHasNoJsonFiles() throws IOException {

        Files.writeString(tempDir.resolve("one.txt"), "hello");
        Files.writeString(tempDir.resolve("two.csv"), "1,2");

        FileReadingService service = new FileReadingService(tempDir);

        try (Stream<String> stream = service.startReading()) {

            assertTrue(stream.toList().isEmpty());
        }
    }

    @Test
    void shouldThrowExceptionWhenStartReadingAndDirectoryDoesNotExist() {

        Path directory = tempDir.resolve("missing");

        FileReadingService service = new FileReadingService(directory);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                service::startReading
        );

        assertEquals(
                "The destination path does not contain files.",
                exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionWhenStartReadingReceivesAFile() throws IOException {

        Path file = tempDir.resolve("config.json");

        Files.writeString(file, "{}");

        FileReadingService service = new FileReadingService(file);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                service::startReading
        );

        assertEquals(
                "The destination path is not a valid directory.",
                exception.getMessage()
        );
    }

    @Test
    void shouldReadManyJsonFiles() throws IOException {

        for (int i = 0; i < 25; i++) {
            Files.writeString(
                    tempDir.resolve("file" + i + ".json"),
                    "{\"value\":" + i + "}"
            );
        }

        FileReadingService service = new FileReadingService(tempDir);

        assertEquals(25, service.totalFiles());

        try (Stream<String> stream = service.startReading()) {

            List<String> contents = stream.toList();

            assertEquals(25, contents.size());

            for (int i = 0; i < 25; i++) {
                assertTrue(contents.contains("{\"value\":" + i + "}"));
            }
        }
    }
}