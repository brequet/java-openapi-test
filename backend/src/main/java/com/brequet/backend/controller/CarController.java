package com.brequet.backend.controller;

import com.brequet.api.contract.MyApi;
import com.brequet.api.enums.CarType;
import com.brequet.api.to.Car;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CarController implements MyApi {

    @Override
    public Car findCar() {
        return new Car(CarType.SEDAN);
    }
}

