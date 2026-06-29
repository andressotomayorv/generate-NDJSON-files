package org.bbva.com.write;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FileWritingServiceTest {

    @TempDir
    Path tempDir;

    private Stream<String> buildStream(int size) {
        return Stream.iterate(1, n -> n + 1)
                .limit(size)
                .map(i -> "{\"id\":" + i + "}");
    }

    @Test
    void shouldThrowWhenTotalFilesIsZero() {

        FileWritingService service = new FileWritingService(
                5,
                tempDir,
                Stream.of(),
                0
        );

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                service::start
        );

        assertEquals("Files not found", ex.getMessage());
    }

    @Test
    void shouldWriteSingleFile() throws IOException {

        FileWritingService service = new FileWritingService(
                10,
                tempDir,
                buildStream(3),
                3
        );

        service.start();

        List<Path> files = Files.list(tempDir).toList();

        assertEquals(1, files.size());
        assertTrue(files.get(0).toString().endsWith(".ndjson"));

        List<String> lines = Files.readAllLines(files.get(0));

        assertEquals(3, lines.size());
    }

    @Test
    void shouldWriteMultipleFilesWithRemainder() throws IOException {

        FileWritingService service = new FileWritingService(
                3,
                tempDir,
                buildStream(10),
                10
        );

        service.start();

        List<Path> files = Files.list(tempDir).toList();

        assertEquals(4, files.size()); // 3 + 3 + 3 + 1

        int totalLines = files.stream()
                .mapToInt(path -> {
                    try {
                        return Files.readAllLines(path).size();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .sum();

        assertEquals(10, totalLines);
    }

    @Test
    void shouldRespectRemainderDistribution() throws IOException {

        FileWritingService service = new FileWritingService(
                3,
                tempDir,
                buildStream(7),
                7
        );

        service.start();

        List<Path> files = Files.list(tempDir).toList();

        assertEquals(3, files.size()); // 3 + 3 + 1

        List<Integer> sizes = files.stream()
                .map(path -> {
                    try {
                        return Files.readAllLines(path).size();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();

        assertTrue(sizes.contains(3));
        assertTrue(sizes.contains(3));
        assertTrue(sizes.contains(1));
    }

    @Test
    void shouldCleanDirectoryBeforeWriting() throws IOException {

        Files.writeString(tempDir.resolve("old.txt"), "trash");

        FileWritingService service = new FileWritingService(
                2,
                tempDir,
                buildStream(2),
                2
        );

        service.start();

        assertFalse(Files.exists(tempDir.resolve("old.txt")));

        assertEquals(1, Files.list(tempDir).count());
    }

    @Test
    void shouldHandleExactDivision() throws IOException {

        FileWritingService service = new FileWritingService(
                3,
                tempDir,
                buildStream(6),
                6
        );

        service.start();

        assertEquals(2, Files.list(tempDir).count());
    }

    @Test
    void shouldConsumeAllElementsFromQueue() throws IOException {

        FileWritingService service = new FileWritingService(
                2,
                tempDir,
                buildStream(5),
                5
        );

        service.start();

        long totalLines = Files.list(tempDir)
                .mapToLong(path -> {
                    try {
                        return Files.readAllLines(path).size();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .sum();

        assertEquals(5, totalLines);
    }
}