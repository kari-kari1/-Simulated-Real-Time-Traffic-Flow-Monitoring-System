package com.example.demo.controller;

import com.example.demo.entity.Car;
import com.example.demo.repository.CarRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {
    private final CarRepository carRepository;

    public CarController(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @GetMapping
    public List<Car> getLatestCars() {
        return carRepository.findLatestPerCar();
    }

    @GetMapping("/history")
    public List<Car> getHistory(@RequestParam String carId,
                                @RequestParam(defaultValue = "500") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 2000));
        return carRepository.findHistory(carId, safeLimit)
                .stream()
                .sorted(Comparator.comparing(Car::getId))
                .toList();
    }

    @PostMapping
    public Car addCar(@RequestBody Car car) {
        return carRepository.save(car);
    }
}
