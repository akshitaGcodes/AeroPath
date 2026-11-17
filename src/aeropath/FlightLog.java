package aeropath;

public record FlightLog(
        String missionId,
        String droneId,
        String fromId,
        String toId,
        double distanceKm,
        double durationSec,
        double batteryUsedPct,
        String outcome
) {
}