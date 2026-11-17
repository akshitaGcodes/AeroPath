package com.aeropath.engine;
import java.util.Map;
import aeropath.Drone;
import aeropath.DroneStatus;
import aeropath.EmergencyRequest;
import java.util.List;

public class DroneSelector {

    private FeasibilityEngine feasibilityEngine;

    public DroneSelector() {
        feasibilityEngine = new FeasibilityEngine();
    }

    
public Drone selectBestDrone(
        List<Drone> drones,
        EmergencyRequest request,
        Map<String, Double> distances) {

    Drone bestDrone = null;
    double highestBattery = -1;

    for (Drone drone : drones) {

        if (drone.getStatus() != DroneStatus.AVAILABLE) {
            continue;
        }

        Double distance = distances.get(drone.getId());

        if (distance == null) {
            continue;
        }

        if (!feasibilityEngine.isFeasible(drone, request, distance)) {
            continue;
        }

        if (drone.getBatteryPct() > highestBattery) {
            highestBattery = drone.getBatteryPct();
            bestDrone = drone;
        }
    }

    return bestDrone;
}
}