package org.bbva.com.execute;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ValidationExecute {
    private static final Logger LOG = LoggerFactory.getLogger(ValidationExecute.class);
    private final ObjectMapper mapper = new ObjectMapper();

    public void argumentValidation(String[] args) {
        LOG.info("Validating input parameters");
        if (args == null) throw new IllegalArgumentException("Null argument");
        if (args.length == 0) throw new IllegalArgumentException("No arguments provided");
        if (args[0].isBlank()) throw new IllegalArgumentException("First argument cannot be blank");
        LOG.info("Successfully validated parameters");

    }

    public Path validatePath(String pathSource) {
        LOG.info("Validating configuration file");
        Path path = Path.of(pathSource);
        if (!Files.exists(path)) throw new IllegalArgumentException("Path does not exist");
        if (!Files.isRegularFile(path)) throw new IllegalArgumentException("Path is not a File");
        if (!path.getFileName().toString().endsWith(".json"))
            throw new IllegalArgumentException("Path is not a json file");
        LOG.info("Successfully validated configuration file");
        return path;
    }

    public ConfigurationInputDTO validateConfigurationFile(Path pathSource) {
        try {
            return mapper.readValue(pathSource.toFile(), ConfigurationInputDTO.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid configuration file, valid attributes", e);
        } catch (IOException e) {
            throw new IllegalStateException("Error reading configuration file", e);
        }
    }
}
