package br.com.canide.sentinela.dtos;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record PrevisionRequestDTO(
        @NotNull(message = "error.prevision.latitude.mandatory") Long latitude,
        @NotNull(message = "error.prevision.longitude.mandatory") Long longitude,
        @NotNull(message = "error.prevision.numberDaysNoRain.mandatory") Integer numberDaysNoRain,
        LocalDateTime date
) {
    public PrevisionRequestDTO {
        if (date == null) {
            date = LocalDateTime.now();
        }
    }
}
