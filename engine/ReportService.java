package com.aeropath.engine;

import aeropath.Drone;
import aeropath.DroneStatus;
import java.util.List;

public class ReportService {

    public void generateFleetReport(List<Drone> drones) {

        int totalDrones = drones.size();

        int available = 0;
        int onMission = 0;
        int charging = 0;
        int maintenance = 0;̀

        double totalBattery = 0;

        for (Drone drone : drones) {

            totalBattery += drone.getBatteryPct();

            if (drone.getStatus() == DroneStatus.AVAILABLE) {
                available++;
            }
            else if (drone.getStatus() == DroneStatus.ON_MISSION) {
                onMission++;
            }
            else if (drone.getStatus() == DroneStatus.CHARGING) {
                charging++;
            }
            else if (drone.getStatus() == DroneStatus.MAINTENANCE) {
                maintenance++;
            }
        }

        double averageBattery = 0;

        if (totalDrones > 0) {
            averageBattery = totalBattery / totalDrones;
        }

        System.out.println("===== DRONE FLEET REPORT =====");
        System.out.println("Total Drones: " + totalDrones);
        System.out.println("Available Drones: " + available);
        System.out.println("Drones On Mission: " + onMission);
        System.out.println("Charging Drones: " + charging);
        System.out.println("Maintenance Drones: " + maintenance);
        System.out.printf("Average Battery: %.2f%%%n", averageBattery);
        System.out.println("==============================");
    }
}