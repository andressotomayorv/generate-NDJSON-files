package org.bbva.com.write;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public class FileWritingService {
    private static final Logger LOG = LoggerFactory.getLogger(FileWritingService.class);
    private final BlockingQueue<String> queue;
    private final AtomicInteger partitionNumber = new AtomicInteger(0);
    private final Integer totalFiles;
    private final Stream<String> filesToBeProcessed;
    private final Path destinationPath;
    private final Integer linesPerFile;

    public FileWritingService(Integer linesPerFile, Path destinationPath, Stream<String> filesToBeProcessed, Integer totalFiles) {
        this.queue = new LinkedBlockingQueue<>(10000);
        this.totalFiles = totalFiles;
        this.linesPerFile = linesPerFile;
        this.destinationPath = destinationPath;
        this.filesToBeProcessed = filesToBeProcessed;
    }

    public void start() {
        this.deleteAndCreateDestinationDirectory(destinationPath);
        LOG.info("Start writing");
        if (this.totalFiles == 0) throw new RuntimeException("Files not found");
        ExecutorService executor = Executors.newFixedThreadPool(3);
        executor.submit(this::initQueue);
        executor.submit(this::startWriting);
        executor.shutdown();
        try {
            if (!executor.awaitTermination(1, TimeUnit.HOURS)) executor.shutdownNow();
        } catch (InterruptedException e) {
            executor.shutdownNow();
            throw new RuntimeException(e);
        }
    }

    public void startWriting() {

        int fullFiles = totalFiles / linesPerFile;
        int remainder = totalFiles % linesPerFile;

        int totalFilesToCreate = fullFiles + (remainder > 0 ? 1 : 0);

        if (totalFilesToCreate == 0) {
            return;
        }

        ExecutorService executor = Executors.newFixedThreadPool(totalFilesToCreate);

        for (int i = 0; i < totalFilesToCreate; i++) {

            final int linesToWrite;

            if (i < fullFiles) {
                linesToWrite = linesPerFile;
            } else {
                linesToWrite = remainder;
            }

            executor.submit(() -> {

                Path file = destinationPath.resolve(
                        "partition-" + partitionNumber.incrementAndGet() + ".ndjson");

                try (BufferedWriter writer = Files.newBufferedWriter(
                        file,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND)) {

                    for (int j = 0; j < linesToWrite; j++) {

                        String line = queue.take();

                        writer.write(line);
                        writer.newLine();
                    }

                } catch (IOException | InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }

            });
        }

        executor.shutdown();

        try {
            if (!executor.awaitTermination(2, TimeUnit.HOURS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private void initQueue() {
        filesToBeProcessed.forEach(line -> {
            try {
                queue.put(line);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        filesToBeProcessed.close();
    }

    private void deleteAndCreateDestinationDirectory(Path directory) {
        if (Files.notExists(directory)) {
            try {
                Files.createDirectory(destinationPath);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return;
        }
        try (Stream<Path> paths = Files.walk(directory)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            Files.createDirectory(destinationPath);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}