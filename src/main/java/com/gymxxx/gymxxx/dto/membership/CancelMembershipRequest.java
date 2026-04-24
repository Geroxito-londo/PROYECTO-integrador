package com.gymxxx.gymxxx.dto.membership;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record CancelMembershipRequest(
        @NotBlank(message = "El motivo de cancelacion es obligatorio")
        @JsonProperty("motivo_cancelacion")
        @JsonAlias("motivoCancelacion")
        String motivoCancelacion
) {
}
