package com.brequet.api.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Types de voiture disponibles")
public enum CarType {
    @Schema(description = "Berline")
    SEDAN,
    @Schema(description = "SUV")
    SUV,
    @Schema(description = "Compacte")
    HATCHBACK,
    @Schema(description = "Cabriolet")
    CONVERTIBLE,
    @Schema(description = "Coupé")
    COUPE,
    @Schema(description = "Break")
    WAGON,
    @Schema(description = "Monospace")
    VAN,
    @Schema(description = "Pick-up")
    PICKUP_TRUCK
}
