package org.bbva.com.execute;

import org.bbva.com.read.ReadFiles;

import java.nio.file.Path;

public class FileProcessingService {
    private final ValidationExecute validation = new ValidationExecute();
    public void executeProcess (String [] args){

        validation.argumentValidation(args);
        Path path = validation.validatePath(args[0]);
        ConfigurationInputDTO inputParameters = validation.validateConfigurationFile(path);
        new ReadFiles(inputParameters).readAllFiles();

    }
}
