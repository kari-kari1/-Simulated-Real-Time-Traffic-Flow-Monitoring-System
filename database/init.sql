CREATE DATABASE IF NOT EXISTS car_data
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE car_data;

CREATE TABLE IF NOT EXISTS car (
  id BIGINT NOT NULL AUTO_INCREMENT,
  car_id VARCHAR(20) NOT NULL,
  longitude DECIMAL(11, 6) NOT NULL,
  latitude DECIMAL(10, 6) NOT NULL,
  speed DECIMAL(6, 2) NOT NULL,
  type VARCHAR(20) NOT NULL,
  timestamp TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (id),
  INDEX idx_car_latest (car_id, id),
  INDEX idx_car_time (timestamp),
  INDEX idx_car_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
