
package aeropath.simulation;

public record Telemetry(
        String droneId,
        double totalDistanceKm,
        double distanceTravelledKm,
        double progressPercent,
        double etaSeconds,
        double batteryRemainingPct,
        boolean completed
) {
}
