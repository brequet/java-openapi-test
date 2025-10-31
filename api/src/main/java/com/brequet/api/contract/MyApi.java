package com.brequet.api.contract;

import com.brequet.api.to.Car;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@Tag(name = "Car", description = "API de gestion des voitures")
@HttpExchange("/api")
public interface MyApi {

        @GetExchange("/cars")
    Car findCar();
}
