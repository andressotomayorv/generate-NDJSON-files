package org.bbva.com.execute;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@NotNull
public record ConfigurationInputDTO(
        @NotBlank(message = "Cannot be null or empty")
        String source,
        @NotBlank (message = "Cannot be null or empty")
        String target,
        @NotNull(message = "Cannot be null")
        @Min(value = 1, message = "must be greater than zero")
        Integer linesForFile
) {
}
