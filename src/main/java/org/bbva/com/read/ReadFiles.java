package org.bbva.com.read;


import org.bbva.com.execute.ConfigurationInputDTO;
import org.bbva.com.transform.TransformFiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class ReadFiles {

    private final ConfigurationInputDTO configurationInput;
    private final TransformFiles transformFiles;
    public ReadFiles(ConfigurationInputDTO configurationInput) {
        this.configurationInput = configurationInput;
        this.transformFiles = new TransformFiles(configurationInput);
    }

    public void readAllFiles()     {
        ValidationRead validation = new ValidationRead();
        Path pathSource = validation.validateIfSourceIsValid(configurationInput.source());
        validation.validateIfSourceContainsJsonFiles(pathSource);
        transformFiles.transformAllFiles(pathSource);

    }


}
