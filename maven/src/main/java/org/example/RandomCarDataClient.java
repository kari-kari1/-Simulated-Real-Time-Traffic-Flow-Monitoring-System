package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class RandomCarDataClient {
    private static final Random RANDOM = new Random(20260430L);
    private static final double SECONDS_PER_TICK = 1.0;
    private static final List<VehicleState> VEHICLES = createVehicles();
    private static volatile List<CarData> latestFrame = List.of();

    public static synchronized List<CarData> nextFrame() {
        List<CarData> frame = new ArrayList<>(VEHICLES.size());
        for (VehicleState vehicle : VEHICLES) {
            frame.add(vehicle.advance(SECONDS_PER_TICK));
        }
        latestFrame = List.copyOf(frame);
        return latestFrame;
    }

    public static List<CarData> getLatestFrame() {
        return latestFrame;
    }

    public static CarData getLatestData() {
        List<CarData> frame = latestFrame;
        return frame.isEmpty() ? null : frame.get(frame.size() - 1);
    }

    public static void main(String[] args) {
        System.out.println("Realistic vehicle data generator started. Press Ctrl+C to stop.");
        while (!Thread.currentThread().isInterrupted()) {
            List<CarData> frame = nextFrame();
            System.out.printf(Locale.ROOT, "Generated %d vehicle points.%n", frame.size());
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static List<VehicleState> createVehicles() {
        List<Route> routes = List.of(
                new Route("Beijing Chang'an Avenue", List.of(
                        new Point(116.353500, 39.907600),
                        new Point(116.377300, 39.907900),
                        new Point(116.397900, 39.908000),
                        new Point(116.421200, 39.908300),
                        new Point(116.446200, 39.908400)
                ), 28, 58),
                new Route("Beijing-Tianjin Expressway", List.of(
                        new Point(116.454600, 39.875900),
                        new Point(116.704800, 39.743900),
                        new Point(117.000700, 39.485200),
                        new Point(117.209500, 39.137200)
                ), 70, 115),
                new Route("Shanghai Inner Ring", List.of(
                        new Point(121.389300, 31.222600),
                        new Point(121.438900, 31.267300),
                        new Point(121.507500, 31.270900),
                        new Point(121.535500, 31.224000),
                        new Point(121.498600, 31.184300),
                        new Point(121.429400, 31.179000)
                ), 26, 62),
                new Route("Shanghai-Hangzhou Corridor", List.of(
                        new Point(121.473700, 31.230400),
                        new Point(121.192600, 30.891600),
                        new Point(120.755500, 30.746100),
                        new Point(120.155100, 30.274100)
                ), 72, 118),
                new Route("Guangzhou Ring Road", List.of(
                        new Point(113.214000, 23.132200),
                        new Point(113.264400, 23.167000),
                        new Point(113.344200, 23.153800),
                        new Point(113.379100, 23.101600),
                        new Point(113.300900, 23.063400),
                        new Point(113.226900, 23.085200)
                ), 25, 64),
                new Route("Guangzhou-Shenzhen Expressway", List.of(
                        new Point(113.264400, 23.129100),
                        new Point(113.533300, 22.810900),
                        new Point(113.752900, 22.765900),
                        new Point(113.953800, 22.540700),
                        new Point(114.057900, 22.543100)
                ), 68, 112),
                new Route("Chengdu Ring Road", List.of(
                        new Point(103.947500, 30.672200),
                        new Point(104.046700, 30.745600),
                        new Point(104.157900, 30.707000),
                        new Point(104.169500, 30.612600),
                        new Point(104.054800, 30.572300),
                        new Point(103.951800, 30.610900)
                ), 28, 70),
                new Route("Chengdu-Chongqing Expressway", List.of(
                        new Point(104.066800, 30.572800),
                        new Point(104.641900, 30.122200),
                        new Point(105.058400, 29.580200),
                        new Point(105.843400, 29.290200),
                        new Point(106.551600, 29.563000)
                ), 72, 118),
                new Route("Wuhan Third Ring", List.of(
                        new Point(114.182400, 30.639400),
                        new Point(114.307600, 30.676000),
                        new Point(114.428800, 30.600400),
                        new Point(114.393100, 30.496500),
                        new Point(114.253200, 30.473600),
                        new Point(114.170200, 30.548600)
                ), 30, 76),
                new Route("Wuhan-Changsha Expressway", List.of(
                        new Point(114.305400, 30.593100),
                        new Point(114.323900, 29.841600),
                        new Point(113.120400, 29.371800),
                        new Point(112.982300, 28.194100)
                ), 74, 120),
                new Route("Xi'an Ring Road", List.of(
                        new Point(108.831800, 34.265800),
                        new Point(108.943900, 34.341600),
                        new Point(109.061800, 34.278100),
                        new Point(109.019600, 34.179400),
                        new Point(108.885400, 34.175700)
                ), 30, 72),
                new Route("Xi'an-Lanzhou Corridor", List.of(
                        new Point(108.939800, 34.341600),
                        new Point(107.237500, 34.361900),
                        new Point(105.724900, 34.584300),
                        new Point(103.834300, 36.061100)
                ), 70, 112),
                new Route("Nanjing-Yangtze Corridor", List.of(
                        new Point(118.796900, 32.060300),
                        new Point(118.893100, 32.118200),
                        new Point(119.184700, 32.272800),
                        new Point(119.412900, 32.394200)
                ), 58, 105),
                new Route("Hangzhou City Express", List.of(
                        new Point(120.062800, 30.287500),
                        new Point(120.155100, 30.274100),
                        new Point(120.237300, 30.238500),
                        new Point(120.207400, 30.157500),
                        new Point(120.102500, 30.173700)
                ), 28, 68),
                new Route("Qingdao Coastal Road", List.of(
                        new Point(120.311900, 36.066200),
                        new Point(120.382600, 36.067100),
                        new Point(120.435200, 36.089400),
                        new Point(120.512900, 36.157800)
                ), 30, 72),
                new Route("Shenyang-Dalian Expressway", List.of(
                        new Point(123.431500, 41.805700),
                        new Point(123.766500, 41.294200),
                        new Point(122.995600, 40.716900),
                        new Point(121.614700, 38.914000)
                ), 72, 118),
                new Route("Harbin City Avenue", List.of(
                        new Point(126.534900, 45.803800),
                        new Point(126.642400, 45.756700),
                        new Point(126.705200, 45.742300),
                        new Point(126.768800, 45.731500)
                ), 26, 62),
                new Route("Kunming Ring Road", List.of(
                        new Point(102.614400, 25.044400),
                        new Point(102.712300, 25.090700),
                        new Point(102.809500, 25.056400),
                        new Point(102.785500, 24.943600),
                        new Point(102.660800, 24.958900)
                ), 28, 68),
                new Route("Urumqi Urban Express", List.of(
                        new Point(87.476100, 43.825600),
                        new Point(87.616800, 43.825600),
                        new Point(87.703700, 43.781000),
                        new Point(87.662900, 43.709700),
                        new Point(87.540200, 43.738900)
                ), 32, 78)
        );

        // Keep the original 50 plate IDs so fresh nationwide points replace old Beijing-only points in car_data.
        String[] prefixes = {"京A", "京B", "京C", "京D", "京E", "京F", "京H", "京J"};
        String[] types = {"car", "taxi", "truck", "ambulance"};
        List<VehicleState> vehicles = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            Route route = routes.get(i % routes.size());
            String type = types[i % types.length];
            double progress = route.lengthMeters * ((i * 0.137) % 1.0);
            double targetSpeed = route.minSpeedKmh + RANDOM.nextDouble() * (route.maxSpeedKmh - route.minSpeedKmh);
            String plate = prefixes[i % prefixes.length] + String.format(Locale.ROOT, "%05d", 10000 + i * 37);
            vehicles.add(new VehicleState(plate, type, route, progress, targetSpeed));
        }
        return vehicles;
    }

    private static final class VehicleState {
        private final String carId;
        private final String type;
        private final Route route;
        private double progressMeters;
        private double speedKmh;
        private int direction = 1;

        private VehicleState(String carId, String type, Route route, double progressMeters, double speedKmh) {
            this.carId = carId;
            this.type = type;
            this.route = route;
            this.progressMeters = progressMeters;
            this.speedKmh = speedKmh;
        }

        private CarData advance(double seconds) {
            double speedDelta = (RANDOM.nextDouble() - 0.5) * accelerationLimit();
            speedKmh = clamp(speedKmh + speedDelta, route.minSpeedKmh, route.maxSpeedKmh);

            if ("ambulance".equals(type) && RANDOM.nextDouble() < 0.08) {
                speedKmh = Math.min(route.maxSpeedKmh + 12, speedKmh + 8);
            }
            if ("truck".equals(type)) {
                speedKmh = Math.min(speedKmh, route.maxSpeedKmh - 8);
            }

            progressMeters += direction * speedKmh * 1000.0 / 3600.0 * seconds;
            if (progressMeters > route.lengthMeters) {
                progressMeters = route.lengthMeters - (progressMeters - route.lengthMeters);
                direction = -1;
            } else if (progressMeters < 0) {
                progressMeters = -progressMeters;
                direction = 1;
            }
            Point point = route.pointAt(progressMeters);
            return new CarData(carId, round(point.lng), round(point.lat), round(speedKmh), type);
        }

        private double accelerationLimit() {
            return switch (type) {
                case "taxi" -> 5.0;
                case "truck" -> 2.5;
                case "ambulance" -> 6.0;
                default -> 3.5;
            };
        }
    }

    private static final class Route {
        private final String name;
        private final List<Point> points;
        private final double[] cumulativeMeters;
        private final double lengthMeters;
        private final double minSpeedKmh;
        private final double maxSpeedKmh;

        private Route(String name, List<Point> points, double minSpeedKmh, double maxSpeedKmh) {
            this.name = name;
            this.points = points;
            this.minSpeedKmh = minSpeedKmh;
            this.maxSpeedKmh = maxSpeedKmh;
            this.cumulativeMeters = new double[points.size()];
            double total = 0.0;
            for (int i = 1; i < points.size(); i++) {
                total += distanceMeters(points.get(i - 1), points.get(i));
                cumulativeMeters[i] = total;
            }
            this.lengthMeters = total;
        }

        private Point pointAt(double meters) {
            double wrapped = meters % lengthMeters;
            for (int i = 1; i < points.size(); i++) {
                if (wrapped <= cumulativeMeters[i]) {
                    double segmentStart = cumulativeMeters[i - 1];
                    double segmentLength = cumulativeMeters[i] - segmentStart;
                    double ratio = segmentLength == 0 ? 0 : (wrapped - segmentStart) / segmentLength;
                    Point start = points.get(i - 1);
                    Point end = points.get(i);
                    return new Point(
                            start.lng + (end.lng - start.lng) * ratio,
                            start.lat + (end.lat - start.lat) * ratio
                    );
                }
            }
            return points.get(points.size() - 1);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private record Point(double lng, double lat) {
    }

    private static double distanceMeters(Point a, Point b) {
        double latMeters = (b.lat - a.lat) * 111_320.0;
        double lngMeters = (b.lng - a.lng) * 111_320.0 * Math.cos(Math.toRadians((a.lat + b.lat) / 2.0));
        return Math.hypot(latMeters, lngMeters);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double round(double value) {
        return Math.round(value * 1_000_000.0) / 1_000_000.0;
    }
}
