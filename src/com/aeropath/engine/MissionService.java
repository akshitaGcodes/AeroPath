
package com.aeropath.engine;

import aeropath.*;
import aeropath.graph.*;
import java.util.*;

public class MissionService {

    private PriorityScheduler scheduler;
    private DroneSelector droneSelector;
    private Graph graph;
    private PathFinder pathFinder;
    private FeasibilityEngine feasibilityEngine;
    private int missionCounter = 1;
    private List<FlightLog> flightLogs = new ArrayList<>();
    private FlightLogService flightLogService;

    public MissionService(Graph graph, List<Drone> drones) {
        this.graph = graph;
        this.scheduler = new PriorityScheduler();
        this.droneSelector = new DroneSelector();
        this.pathFinder = new DijkstraPathFinder();
        this.feasibilityEngine = new FeasibilityEngine();
        this.flightLogService = new FlightLogService();
        this.flightLogs = flightLogService.loadLogs();

        for (FlightLog log : flightLogs) {
            String id = log.missionId().substring(1);

            try {
                int number = Integer.parseInt(id);
                missionCounter = Math.max(missionCounter, number + 1);
            } catch (NumberFormatException e) {
                System.out.println("Invalid mission ID found in flight history.");
            }
        }
    }

    public void submitRequest(EmergencyRequest request) {
        scheduler.addRequest(request);
    }

    private Location findLocation(String locationId) {
        for (Location location : graph.getLocations()) {
            if (location.getId().equals(locationId)) {
                return location;
            }
        }
        return null;
    }

    public Mission dispatchNextMission(List<Drone> drones) {

        if (scheduler.isEmpty()) {
            System.out.println("No pending emergency requests.");
            return null;
        }

        EmergencyRequest request = scheduler.getNextRequest();

        Location destination = findLocation(request.getDestinationId());

        if (destination == null) {
            System.out.println("Destination not found.");
            scheduler.addRequest(request);
            return null;
        }

        Map<String, Double> distances = new HashMap<>();
        Map<String, RouteResult> routes = new HashMap<>();

        for (Drone drone : drones) {

            if (drone.getStatus() != DroneStatus.AVAILABLE) {
                continue;
            }

            Location source = findLocation(drone.getBaseLocationId());

            if (source == null) {
                continue;
            }

            RouteResult route =
                    pathFinder.findPath(graph, source, destination);

            if (route.isReachable()) {
                distances.put(drone.getId(), route.getTotalDistance());
                routes.put(drone.getId(), route);
            }
        }

        Drone selectedDrone =
                droneSelector.selectBestDrone(drones, request, distances);

        if (selectedDrone == null) {
            System.out.println("No suitable drone available.");
            scheduler.addRequest(request);
            return null;
        }

        RouteResult selectedRoute = routes.get(selectedDrone.getId());

        Mission mission = new Mission(
                "M" + missionCounter++,
                request,
                selectedDrone,
                selectedRoute
        );

        mission.setStatus(MissionStatus.DISPATCHED);
        selectedDrone.setStatus(DroneStatus.ON_MISSION);

        System.out.println("Mission dispatched successfully!");
        System.out.println(mission);

        return mission;
    }

    public boolean hasPendingRequests() {
        return !scheduler.isEmpty();
    }

    public void completeMission(Mission mission) {

        if (mission.getStatus() != MissionStatus.DISPATCHED) {
            System.out.println("Mission cannot be completed.");
            return;
        }

        Drone drone = mission.getDrone();
        EmergencyRequest request = mission.getRequest();

        double distance = mission.getRoute().getTotalDistance();

        double flightHours = (2 * distance) / drone.getSpeedKmph();
        double durationSec = flightHours * 3600;

        double energyUsed =
                feasibilityEngine.calculateEnergyRequired(request, distance);

        mission.setStatus(MissionStatus.IN_FLIGHT);

        drone.drainBattery(energyUsed);
        drone.recordFlight(flightHours);

        mission.setStatus(MissionStatus.DELIVERED);
        mission.setStatus(MissionStatus.COMPLETED);

        drone.updateStatusAfterFlight();

        FlightLog log = new FlightLog(
                mission.getId(),
                drone.getId(),
                drone.getBaseLocationId(),
                request.getDestinationId(),
                distance,
                durationSec,
                energyUsed,
                "SUCCESS"
        );

        flightLogs.add(log);
        flightLogService.saveLogs(flightLogs);

        System.out.println("\nMission completed successfully!");
        System.out.println("Drone: " + drone.getId());
        System.out.println("Battery remaining: " + drone.getBatteryPct() + "%");
        System.out.println("Drone status: " + drone.getStatus());
        System.out.println("Flight duration: " + durationSec + " seconds");
        System.out.println("Flight log saved.");
    }

    public void rechargeDrone(Drone drone) {

        if (drone.getStatus() == DroneStatus.ON_MISSION ||
            drone.getStatus() == DroneStatus.MAINTENANCE) {

            System.out.println("Drone cannot be recharged in its current state.");
            return;
        }

        if (drone.getBatteryPct() >= 100) {
            System.out.println("Drone is already fully charged.");
            return;
        }

        drone.setStatus(DroneStatus.CHARGING);
        drone.recharge();

        System.out.println("Drone " + drone.getId() + " fully charged.");
        System.out.println("Battery: " + drone.getBatteryPct() + "%");
        System.out.println("Status: " + drone.getStatus());
    }

    public void serviceDrone(Drone drone) {

        if (!drone.needsService()) {
            System.out.println("Drone does not require maintenance.");
            return;
        }

        drone.setStatus(DroneStatus.MAINTENANCE);
        drone.performService();

        System.out.println("Maintenance completed for drone " + drone.getId());
        System.out.println("Status: " + drone.getStatus());
    }

    public void displayDroneFleet(List<Drone> drones) {

        System.out.println("\n========== DRONE FLEET STATUS ==========");

        for (Drone drone : drones) {
            System.out.println(drone);
        }
    }

    public List<FlightLog> getFlightLogs() {
        return Collections.unmodifiableList(flightLogs);
    }

    public void displayFlightLogs() {

        if (flightLogs.isEmpty()) {
            System.out.println("No flight records available.");
            return;
        }

        System.out.println("\n========== FLIGHT HISTORY ==========");

        for (FlightLog log : flightLogs) {
            System.out.println(log);
        }
    }
}
