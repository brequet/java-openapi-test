package com.brequet.api.to;

import com.brequet.api.enums.CarType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Représentation d'une voiture")
public record Car(
        @Schema(description = "Type de voiture", example = "SEDAN", required = true)
        CarType carType
) {
}
