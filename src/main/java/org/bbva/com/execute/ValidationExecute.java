package org.bbva.com.execute;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ValidationExecute {
    private static final Logger LOG = LoggerFactory.getLogger(ValidationExecute.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final String[] args;
    private final ValidatorFactory validatorFactory;
    private ConfigurationInputDTO configurationInputDTO = null;


    public ValidationExecute(String[] args) {
        this.args = args;
        this.validatorFactory = Validation.buildDefaultValidatorFactory();
    }

    public ValidationExecute argumentValidation() {
        LOG.info("Validating input parameters");
        if (this.args == null) throw new IllegalArgumentException("Null argument");
        if (this.args.length == 0) throw new IllegalArgumentException("No arguments provided");
        if (this.args[0].isBlank()) throw new IllegalArgumentException("First argument cannot be blank");
        LOG.info("Successfully validated parameters");
        this.validatePath(this.args[0]);
        return this;
    }

    private void validatePath(String pathSource) {
        LOG.info("Validating configuration file");
        Path path = Path.of(pathSource);
        if (!Files.exists(path)) throw new IllegalArgumentException("Path does not exist");
        if (!Files.isRegularFile(path)) throw new IllegalArgumentException("Path is not a File");
        if (!path.getFileName().toString().endsWith(".json"))
            throw new IllegalArgumentException("Path is not a json file");
        LOG.info("Successfully validated configuration file");
        this.validateConfigurationFile(path);
    }

    private void validateConfigurationFile(Path pathSource) {
        try {
            this.configurationInputDTO = mapper.readValue(pathSource.toFile(), ConfigurationInputDTO.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid configuration file, valid attributes", e);
        } catch (IOException e) {
            throw new IllegalStateException("Error reading configuration file", e);
        }
    }

    public ConfigurationInputDTO getArguments() {
        ConfigurationInputDTO configurations = this.configurationInputDTO;
        final Validator validator = validatorFactory.getValidator();
        Set<ConstraintViolation<ConfigurationInputDTO>> violations = validator.validate(configurations);
        if (!violations.isEmpty()) {
            Map<String, String> violationsMessages = violations.stream().collect(Collectors.toMap(value -> value.getPropertyPath().toString() + " ", value -> value.getMessage() + " "));
            throw new IllegalArgumentException(violationsMessages.toString());
        }
        return this.configurationInputDTO;
    }

}
