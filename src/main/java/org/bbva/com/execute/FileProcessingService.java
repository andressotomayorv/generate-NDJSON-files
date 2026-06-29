package org.bbva.com.execute;

import org.bbva.com.read.FileReadingService;
import org.bbva.com.write.FileWritingService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FileProcessingService {
    private final ValidationExecute validationExecute;


    public FileProcessingService(String[] args) {
        validationExecute = new ValidationExecute(args);
    }
    public void executeProcess() throws IOException {
        ConfigurationInputDTO input = validationExecute.argumentValidation().getArguments();
        FileReadingService read = new FileReadingService(Path.of(input.source()));
        FileWritingService write = new FileWritingService(input.linesForFile(),Path.of(input.target()),read.startReading(),read.totalFiles());
        write.start();
    }
}
