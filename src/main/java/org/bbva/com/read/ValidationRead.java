package org.bbva.com.read;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class ValidationRead {

    private static final Logger log = LoggerFactory.getLogger(ValidationRead.class);
    private final ObjectMapper mapper;


    public ValidationRead() {
        this.mapper = new ObjectMapper();
    }

    public Path validateIfSourceIsValid(String source) {
        log.info("Validating if source {} is valid.", source);
        if (source == null || source.isBlank()) throw new IllegalArgumentException("Source cannot be null or blank");
        Path path = Path.of(source);
        if (!Files.exists(path)) throw new IllegalArgumentException("Source does not exist");
        if (!Files.isDirectory(path)) throw new IllegalArgumentException("Source is not a directory");
        log.info("Source {} is valid.", source);
        return path;
    }

    public void validateIfSourceContainsJsonFiles(Path path) {
        try (Stream<Path> files = Files.list(path)) {
            boolean hasJson = files.anyMatch(f -> Files.isRegularFile(f) && f.toString().endsWith(".json"));
            if (!hasJson) throw new IllegalArgumentException("Directory does not contain JSON files");

        } catch (IOException e) {
            throw new IllegalStateException("Error reading directory", e);
        }
    }

    public String validateIfPathIsAJson(Path path) {
        try {
            String sourceFile = Files.readString(path);
            mapper.readTree(sourceFile);
            return sourceFile;
        } catch (IOException e) {
            throw new IllegalArgumentException("File could not be read or is not a valid json file");
        }
    }
}
