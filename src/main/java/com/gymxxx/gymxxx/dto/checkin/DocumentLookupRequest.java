package com.gymxxx.gymxxx.dto.checkin;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record DocumentLookupRequest(
        @NotBlank(message = "El documento es obligatorio")
        @JsonProperty("documento")
        String documento
) {
}
