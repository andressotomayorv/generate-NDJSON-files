package org.bbva.com.read;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class FileReadingService {
    private static final Logger LOG = LoggerFactory.getLogger(FileReadingService.class);
    private final Path originPath;
    private final ObjectMapper mapper = new ObjectMapper();

    public FileReadingService(Path originPath) {
        this.originPath = originPath;
    }

    private void validatePath() {
        if (!Files.exists(originPath))
            throw new IllegalArgumentException("The destination path does not contain files.");
        if (!Files.isDirectory(originPath))
            throw new IllegalArgumentException("The destination path is not a valid directory.");

    }

    public Stream<String> startReading() throws IOException {
        LOG.info("Start reading");
        this.validatePath();
        return Files.list(originPath).filter(path -> path.toString().endsWith(".json"))
                .map(path -> {
                    try {
                        String stringValue = Files.readString(path);
                        return stringValue.contains("\n") || stringValue.contains("\r") ? stringValue
                                .replace("\r\n", "")
                                .replace("\n", "")
                                .replace("\r", "") : stringValue;

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    public Integer totalFiles() {
        this.validatePath();
        try (Stream<Path> paths = Files.list(originPath)) {
            return (int) paths.filter(path -> path.toString().endsWith(".json")).count();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}