package com.aeropath.engine;

import aeropath.Drone;
import aeropath.DroneStatus;
import java.util.List;

public class MaintenanceService {

    public boolean checkMaintenance(Drone drone) {

        if (drone.needsService()) {
            drone.setStatus(DroneStatus.MAINTENANCE);
            return true;
        }

        return false;
    }

    public void checkAllDrones(List<Drone> drones) {

        for (Drone drone : drones) {
            checkMaintenance(drone);
        }
    }

    public void completeMaintenance(Drone drone) {

        if (drone.getStatus() == DroneStatus.MAINTENANCE) {
            drone.performService();
            drone.setStatus(DroneStatus.AVAILABLE);
        }
    }
}