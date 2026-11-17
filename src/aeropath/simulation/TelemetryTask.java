
package aeropath.simulation;

public class TelemetryTask implements Runnable {

    private static final double BASE_BATTERY_USE_PER_KM = 0.5;
    private static final double LOAD_FACTOR = 0.05;

    private final String droneId;
    private final double totalDistanceKm;
    private final double speedKmph;
    private final double payloadKg;
    private final long tickIntervalMillis;
    private final TelemetryListener listener;

    private double distanceTravelledKm;
    private double batteryRemainingPct;

    public TelemetryTask(
            String droneId,
            double totalDistanceKm,
            double speedKmph,
            double initialBatteryPct,
            double payloadKg,
            long tickIntervalMillis,
            TelemetryListener listener) {

        if (droneId == null || droneId.isBlank()
                || totalDistanceKm <= 0
                || speedKmph <= 0
                || initialBatteryPct < 0 || initialBatteryPct > 100
                || payloadKg < 0
                || tickIntervalMillis <= 0
                || listener == null) {
            throw new IllegalArgumentException("Invalid mission details");
        }

        this.droneId = droneId;
        this.totalDistanceKm = totalDistanceKm;
        this.speedKmph = speedKmph;
        this.batteryRemainingPct = initialBatteryPct;
        this.payloadKg = payloadKg;
        this.tickIntervalMillis = tickIntervalMillis;
        this.listener = listener;
        this.distanceTravelledKm = 0;
    }

    @Override
    public void run() {
        long previousTime = System.currentTimeMillis();

        try {
            while (distanceTravelledKm < totalDistanceKm
                    && batteryRemainingPct > 0) {

                Thread.sleep(tickIntervalMillis);

                long currentTime = System.currentTimeMillis();
                double elapsedSeconds =
                        (currentTime - previousTime) / 1000.0;
                previousTime = currentTime;

                double distanceStep =
                        speedKmph * elapsedSeconds / 3600.0;

                distanceStep = Math.min(
                        distanceStep,
                        totalDistanceKm - distanceTravelledKm
                );

                distanceTravelledKm += distanceStep;

                double batteryUsePerKm =
                        BASE_BATTERY_USE_PER_KM + payloadKg * LOAD_FACTOR;

                batteryRemainingPct = Math.max(
                        0,
                        batteryRemainingPct - distanceStep * batteryUsePerKm
                );

                boolean completed =
                        distanceTravelledKm >= totalDistanceKm;

                double progress =
                        (distanceTravelledKm / totalDistanceKm) * 100;

                double etaSeconds =
                        (totalDistanceKm - distanceTravelledKm)
                                / speedKmph * 3600;

                Telemetry telemetry = new Telemetry(
                        droneId,
                        totalDistanceKm,
                        distanceTravelledKm,
                        progress,
                        etaSeconds,
                        batteryRemainingPct,
                        completed
                );

                listener.onTelemetry(telemetry);

                if (completed || batteryRemainingPct <= 0) {
                    break;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
