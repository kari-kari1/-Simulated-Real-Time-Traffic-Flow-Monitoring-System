package org.example;

import com.google.gson.Gson;

public class CarData {
    private static final Gson GSON = new Gson();

    private final String car_id;
    private final double longitude;
    private final double latitude;
    private final double speed;
    private final String type;

    public CarData(String car_id, double longitude, double latitude, double speed, String type) {
        this.car_id = car_id;
        this.longitude = longitude;
        this.latitude = latitude;
        this.speed = speed;
        this.type = type;
    }

    public String getCar_id() {
        return car_id;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getSpeed() {
        return speed;
    }

    public String getType() {
        return type;
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    @Override
    public String toString() {
        return toJson();
    }
}
