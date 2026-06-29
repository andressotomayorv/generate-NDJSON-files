package org.bbva.com.execute;

import org.bbva.com.read.FileReadingService;
import org.bbva.com.write.FileWritingService;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.io.IOException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class FileProcessingServiceTest {

    @Test
    void shouldExecuteWholeProcess() throws IOException {

        String[] args = {"config.json"};

        ConfigurationInputDTO dto = new ConfigurationInputDTO(
                "source",
                "target",
                5
        );

        Stream<String> stream = Stream.of(
                "{\"id\":1}",
                "{\"id\":2}"
        );

        try (MockedConstruction<ValidationExecute> validationMock =
                     mockConstruction(
                             ValidationExecute.class,
                             (mock, context) -> {
                                 when(mock.argumentValidation())
                                         .thenReturn(mock);

                                 when(mock.getArguments())
                                         .thenReturn(dto);
                             });

             MockedConstruction<FileReadingService> readingMock =
                     mockConstruction(
                             FileReadingService.class,
                             (mock, context) -> {
                                 when(mock.startReading())
                                         .thenReturn(stream);

                                 when(mock.totalFiles())
                                         .thenReturn(2);
                             });

             MockedConstruction<FileWritingService> writingMock =
                     mockConstruction(
                             FileWritingService.class,
                             (mock, context) ->
                                     doNothing().when(mock).start()
                     )) {

            FileProcessingService service =
                    new FileProcessingService(args);

            service.executeProcess();

            assertEquals(1, validationMock.constructed().size());
            assertEquals(1, readingMock.constructed().size());
            assertEquals(1, writingMock.constructed().size());

            ValidationExecute validation =
                    validationMock.constructed().get(0);

            verify(validation).argumentValidation();
            verify(validation).getArguments();

            FileReadingService reader =
                    readingMock.constructed().get(0);

            verify(reader).startReading();
            verify(reader).totalFiles();

            FileWritingService writer =
                    writingMock.constructed().get(0);

            verify(writer).start();
        }
    }

    @Test
    void shouldPropagateIOExceptionFromReader() throws IOException {

        String[] args = {"config.json"};

        ConfigurationInputDTO dto = new ConfigurationInputDTO(
                "source",
                "target",
                5
        );

        try (MockedConstruction<ValidationExecute> validationMock =
                     mockConstruction(
                             ValidationExecute.class,
                             (mock, context) -> {
                                 when(mock.argumentValidation())
                                         .thenReturn(mock);

                                 when(mock.getArguments())
                                         .thenReturn(dto);
                             });

             MockedConstruction<FileReadingService> ignored =
                     mockConstruction(
                             FileReadingService.class,
                             (mock, context) ->
                                     when(mock.startReading())
                                             .thenThrow(new IOException("Error"))
                     );

             MockedConstruction<FileWritingService> ignored2 =
                     mockConstruction(FileWritingService.class)) {

            FileProcessingService service =
                    new FileProcessingService(args);

            assertThrows(
                    IOException.class,
                    service::executeProcess
            );
        }
    }

    @Test
    void shouldCreateValidationExecute() {

        String[] args = {"configuration.json"};

        try (MockedConstruction<ValidationExecute> validationMock =
                     mockConstruction(ValidationExecute.class)) {

            new FileProcessingService(args);

            assertEquals(1, validationMock.constructed().size());
        }
    }
}