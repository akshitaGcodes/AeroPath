package com.aeropath.engine;

import aeropath.Drone;
import aeropath.DroneStatus;
import com.aeropath.model.EmergencyRequest;
import java.util.List;

public class DroneSelector {

    private FeasibilityEngine feasibilityEngine;

    public DroneSelector() {
        feasibilityEngine = new FeasibilityEngine();
    }

    public Drone selectBestDrone(List<Drone> drones,
                                 EmergencyRequest request,
                                 double distanceKm) {

        Drone bestDrone = null;
        double highestBattery = -1;

        for (Drone drone : drones) {

            if (drone.getStatus() != DroneStatus.AVAILABLE) {
                continue;
            }

            if (!feasibilityEngine.isFeasible(drone, request, distanceKm)) {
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