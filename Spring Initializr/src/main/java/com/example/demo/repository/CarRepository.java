package com.example.demo.repository;

import com.example.demo.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long> {
    @Query(value = """
            SELECT c.*
            FROM car c
            INNER JOIN (
                SELECT car_id, MAX(id) AS latest_id
                FROM car
                GROUP BY car_id
            ) latest ON latest.latest_id = c.id
            ORDER BY c.car_id
            """, nativeQuery = true)
    List<Car> findLatestPerCar();

    @Query(value = """
            SELECT *
            FROM car
            WHERE car_id = :carId
            ORDER BY id DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Car> findHistory(@Param("carId") String carId, @Param("limit") int limit);
}
