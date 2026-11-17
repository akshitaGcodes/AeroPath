
package aeropath;

public class Drone implements Maintainable {

    private final String id;
    private final String model;
    private final double maxPayloadKg;
    private double batteryPct;
    private final double speedKmph;
    private DroneStatus status;
    private final String baseLocationId;
    private double totalFlightHours;
    private int flightsSinceService;
    private double flightHoursAtLastService;

    private static final double MIN_BATTERY_FOR_MISSION = 30.0;

    public Drone(String id, String model, double maxPayloadKg, double batteryPct, double speedKmph,
                 DroneStatus status, String baseLocationId, double totalFlightHours) {
        this.id = id;
        this.model = model;
        this.maxPayloadKg = maxPayloadKg;
        this.speedKmph = speedKmph;
        this.status = status;
        this.baseLocationId = baseLocationId;
        this.totalFlightHours = totalFlightHours;
        this.flightsSinceService = 0;
        this.flightHoursAtLastService = 0;
        setBattery(batteryPct);
    }

    public String getId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public double getMaxPayloadKg() {
        return maxPayloadKg;
    }

    public double getBatteryPct() {
        return batteryPct;
    }

    public double getSpeedKmph() {
        return speedKmph;
    }

    public DroneStatus getStatus() {
        return status;
    }

    public String getBaseLocationId() {
        return baseLocationId;
    }

    public double getTotalFlightHours() {
        return totalFlightHours;
    }

    public int getFlightsSinceService() {
        return flightsSinceService;
    }

    public void setStatus(DroneStatus status) {
        this.status = status;
    }

    public final void setBattery(double pct) {
        if (pct < 0 || pct > 100) {
            throw new IllegalArgumentException("Battery must be between 0 and 100, got " + pct);
        }
        this.batteryPct = pct;
    }

    public void drainBattery(double pct) {
        this.batteryPct = Math.max(0, this.batteryPct - pct);
    }

    public void recharge() {
        this.batteryPct = 100;

        if (status == DroneStatus.CHARGING) {
            status = DroneStatus.AVAILABLE;
        }
    }

    public boolean canCarry(double kg) {
        return kg <= maxPayloadKg;
    }

    public void recordFlight(double hours) {
        this.totalFlightHours += hours;
        this.flightsSinceService++;
    }

    public void updateStatusAfterFlight() {
        if (needsService()) {
            status = DroneStatus.MAINTENANCE;
        } else if (batteryPct < MIN_BATTERY_FOR_MISSION) {
            status = DroneStatus.CHARGING;
        } else {
            status = DroneStatus.AVAILABLE;
        }
    }

    @Override
    public boolean needsService() {
        return flightsSinceService >= Config.FLIGHTS_BEFORE_SERVICE
                || (totalFlightHours - flightHoursAtLastService)
                >= Config.FLIGHT_HOURS_BEFORE_SERVICE;
    }

    @Override
    public void performService() {
        flightsSinceService = 0;
        flightHoursAtLastService = totalFlightHours;

        if (status == DroneStatus.MAINTENANCE) {
            status = batteryPct < MIN_BATTERY_FOR_MISSION
                    ? DroneStatus.CHARGING
                    : DroneStatus.AVAILABLE;
        }
    }

    @Override
    public String toString() {
        return id + " (" + model + ", " + String.format("%.0f", batteryPct) + "%, " + status + ")";
    }
}
