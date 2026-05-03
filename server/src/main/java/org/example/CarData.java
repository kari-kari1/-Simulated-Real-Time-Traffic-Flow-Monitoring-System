package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class CarData {

    @JsonProperty("car_id") // JSON 的 car_id 对应 carId
    private String carId;

    @JsonProperty("longitude")
    private double longitude;

    @JsonProperty("latitude")
    private double latitude;

    @JsonProperty("speed")
    private double speed;

    @JsonProperty("type")
    private String type;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp; // 可以为空，由数据库自动生成

    public CarData() {}

    // Getter / Setter
    public String getCarId() { return carId; }
    public void setCarId(String carId) { this.carId = carId; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return String.format(
                "CarData{carId='%s', longitude=%.6f, latitude=%.6f, speed=%.2f, type='%s', timestamp=%s}",
                carId, longitude, latitude, speed, type, timestamp
        );
    }
}
