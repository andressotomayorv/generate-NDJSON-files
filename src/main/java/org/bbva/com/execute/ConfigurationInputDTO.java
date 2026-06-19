package org.bbva.com.execute;

public record ConfigurationInputDTO(
        String source,
        String target,
        Integer threadPoolSize,
        Integer maxThreadPool,
        Integer linesForFile
){}
