
package aeropath.simulation;

public class SimulationTest {

    public static void main(String[] args) throws InterruptedException {

        SimulationManager manager = new SimulationManager();

        TelemetryListener listener = telemetry -> {
            System.out.println(
                    "Drone: " + telemetry.droneId()
                    + " | Progress: "
                    + String.format("%.2f", telemetry.progressPercent())
                    + "% | Distance: "
                    + String.format("%.3f", telemetry.distanceTravelledKm())
                    + " km | ETA: "
                    + String.format("%.1f", telemetry.etaSeconds())
                    + " sec | Battery: "
                    + String.format("%.2f", telemetry.batteryRemainingPct())
                    + "%"
            );
        };

        TelemetryTask task1 = new TelemetryTask(
                "D1", 0.05, 60, 90, 2, 500, listener
        );

        TelemetryTask task2 = new TelemetryTask(
                "D2", 0.05, 60, 85, 4, 500, listener
        );

        manager.startMission(task1, "D1");
        manager.startMission(task2, "D2");

        Thread.sleep(5000);

        manager.shutdown();

        System.out.println("Simulation ended.");
    }
}
