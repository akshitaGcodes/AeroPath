package com.aeropath.engine;

import aeropath.*;
import aeropath.graph.*;
import java.util.*;

public class Main {

    // ---------- Terminal colours (256-colour palette) ----------
    // Theme: deep slate + aqua/teal as the main colour, soft purple as the accent.
    static final String RESET = "\u001B[0m";
    static final String BOLD = "\u001B[1m";

    static final String PRIMARY = "\u001B[38;5;80m";   // soft teal  - headings, labels
    static final String ACCENT = "\u001B[38;5;141m";   // soft purple - numbers, prompts, highlights
    static final String BORDER = "\u001B[38;5;61m";    // muted slate-purple - frames and lines
    static final String TEXT = "\u001B[38;5;253m";     // light grey - normal text
    static final String TITLE = "\u001B[38;5;255m";    // near white - titles
    static final String MUTED = "\u001B[38;5;244m";    // grey - taglines, dividers

    static final String OK = "\u001B[38;5;78m";        // soft green
    static final String ERR = "\u001B[38;5;203m";      // soft red
    static final String WARN = "\u001B[38;5;179m";     // amber
    static final String ORANGE = "\u001B[38;5;209m";   // for HIGH priority
    static final String YELLOW = "\u001B[38;5;221m";   // for MEDIUM priority

    // Banner gradient: aqua -> blue -> purple
    static final String G1 = "\u001B[38;5;87m";
    static final String G2 = "\u001B[38;5;81m";
    static final String G3 = "\u001B[38;5;75m";
    static final String G4 = "\u001B[38;5;105m";
    static final String G5 = "\u001B[38;5;141m";

    static Scanner sc = new Scanner(System.in);
    static List<Drone> drones = new ArrayList<>();
    static List<Mission> activeMissions = new ArrayList<>();
    static MissionService service;
    static int requestCounter = 1;

    // ---------- Formatting methods ----------

    static void line() {
        System.out.println(BORDER + "+" + "-".repeat(48) + "+" + RESET);
    }

    static void thinLine() {
        System.out.println(MUTED + "   " + "- ".repeat(20) + RESET);
    }

    static void heading(String title) {
        System.out.println();
        line();
        System.out.println(BORDER + "|" + RESET
                + BOLD + PRIMARY + String.format("   %-45s", title.toUpperCase()) + RESET
                + BORDER + "|" + RESET);
        line();
    }

    static void success(String message) {
        System.out.println(OK + BOLD + "[+] " + RESET + OK + message + RESET);
    }

    static void error(String message) {
        System.out.println(ERR + BOLD + "[x] " + RESET + ERR + message + RESET);
    }

    static void warning(String message) {
        System.out.println(WARN + BOLD + "[!] " + RESET + WARN + message + RESET);
    }

    static void prompt(String message) {
        System.out.print(BOLD + ACCENT + message + RESET + TITLE);
    }

    // Menu option: purple number, light text
    static void menuItem(int number, String text) {
        menuItem(number, text, TEXT);
    }

    // Menu option with a custom text colour (used for Logout / Exit)
    static void menuItem(int number, String text, String textColor) {
        System.out.println("   " + BOLD + ACCENT + "[" + number + "]" + RESET
                + "  " + textColor + text + RESET);
    }

    // Label + value row (used for mission details)
    static void infoRow(String label, String value, String valueColor) {
        System.out.println("   " + PRIMARY + String.format("%-12s", label) + MUTED + ": "
                + valueColor + value + RESET);
    }

    static void printBanner() {
        System.out.println();
        System.out.println(BOLD + G1 + "    _     _____  ____    ___   ____      _     _____  _   _ " + RESET);
        System.out.println(BOLD + G2 + "   / \\   | ____||  _ \\  / _ \\ |  _ \\    / \\   |_   _|| | | |" + RESET);
        System.out.println(BOLD + G3 + "  / _ \\  |  _|  | |_) || | | || |_) |  / _ \\    | |  | |_| |" + RESET);
        System.out.println(BOLD + G4 + " / ___ \\ | |___ |  _ < | |_| ||  __/  / ___ \\   | |  |  _  |" + RESET);
        System.out.println(BOLD + G5 + "/_/   \\_\\|_____||_| \\_\\ \\___/ |_|    /_/   \\_\\  |_|  |_| |_|" + RESET);
        System.out.println();
        System.out.println(BORDER + "   " + "-".repeat(58) + RESET);
        System.out.println(BOLD + TITLE + "        EMERGENCY DRONE FLEET MANAGEMENT SYSTEM" + RESET);
        System.out.println(MUTED + "        Fast response. Reliable delivery. Lives first." + RESET);
        System.out.println(BORDER + "   " + "-".repeat(58) + RESET);
        System.out.println();
        System.out.println("        " + OK + BOLD + "[*] SYSTEM STATUS: ONLINE" + RESET
                + MUTED + "   |   " + RESET + ACCENT + "FLEET READY" + RESET);
    }

    // ---------- Main ----------

    public static void main(String[] args) {

        Location base = new Location("L1", "Base", LocationType.BASE, 0, 0);
        Location hospital = new Location("L2", "Hospital", LocationType.HOSPITAL, 3, 4);
        Location clinic = new Location("L3", "Clinic", LocationType.CLINIC, 6, 8);

        Graph graph = new Graph();
        graph.addLocation(base);
        graph.addLocation(hospital);
        graph.addLocation(clinic);

        graph.addEdge(base, hospital, 5);
        graph.addEdge(hospital, clinic, 5);
        graph.addEdge(base, clinic, 15);

        drones.add(new Drone("D1", "Medical Drone", 5, 100, 40,
                DroneStatus.AVAILABLE, "L1", 0));
        drones.add(new Drone("D2", "Cargo Drone", 3, 100, 30,
                DroneStatus.AVAILABLE, "L1", 0));

        service = new MissionService(graph, drones);

        int role;

        do {
            printBanner();

            heading("Select Your Role");

            menuItem(1, "Fleet Controller");
            menuItem(2, "Emergency Requester");
            menuItem(3, "Drone Operator");
            menuItem(4, "Maintenance Staff");
            menuItem(5, "Hospital / Recipient");
            menuItem(6, "Exit", ERR);

            line();
            prompt("   Enter your choice: ");

            role = readInt();

            switch (role) {
                case 1:
                    controllerMenu();
                    break;
                case 2:
                    requesterMenu();
                    break;
                case 3:
                    operatorMenu();
                    break;
                case 4:
                    maintenanceMenu();
                    break;
                case 5:
                    recipientMenu();
                    break;
                case 6:
                    success("Thank you for using AeroPath! Stay safe, fly safe.");
                    break;
                default:
                    error("Invalid choice. Please try again.");
            }

        } while (role != 6);

        sc.close();
    }

    // ---------- Menus ----------

    static void controllerMenu() {
        int choice;

        do {
            heading("Fleet Controller");

            menuItem(1, "View Drone Fleet");
            menuItem(2, "Dispatch Next Mission");
            menuItem(3, "Complete Mission");
            menuItem(4, "View Flight History");
            menuItem(5, "Generate Drone Fleet Report");
            menuItem(6, "Logout", ERR);

            line();
            prompt("   Enter choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    service.displayDroneFleet(drones);
                    break;

                case 2:
                    Mission mission = service.dispatchNextMission(drones);
                    if (mission != null) {
                        activeMissions.add(mission);
                    }
                    break;

                case 3:
                    completeMission();
                    break;

                case 4:
                    service.displayFlightLogs();
                    break;

                case 5:
                    ReportService reportService = new ReportService();
                    reportService.generateFleetReport(drones);
                    break;

                case 6:
                    success("Logged out.");
                    break;

                default:
                    error("Invalid choice.");
            }
        } while (choice != 6);
    }

    static void requesterMenu() {
        int choice;

        do {
            heading("Emergency Requester");

            menuItem(1, "Submit Emergency Request");
            menuItem(2, "Logout", ERR);

            line();
            prompt("   Enter choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    submitRequest();
                    break;
                case 2:
                    success("Logged out.");
                    break;
                default:
                    error("Invalid choice.");
            }
        } while (choice != 2);
    }

    static void operatorMenu() {
        int choice;

        do {
            heading("Drone Operator");

            menuItem(1, "View Drone Fleet");
            menuItem(2, "View Active Missions");
            menuItem(3, "Complete Mission");
            menuItem(4, "View Flight History");
            menuItem(5, "Logout", ERR);

            line();
            prompt("   Enter choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    service.displayDroneFleet(drones);
                    break;
                case 2:
                    showActiveMissions();
                    break;
                case 3:
                    completeMission();
                    break;
                case 4:
                    service.displayFlightLogs();
                    break;
                case 5:
                    success("Logged out.");
                    break;
                default:
                    error("Invalid choice.");
            }
        } while (choice != 5);
    }

    static void maintenanceMenu() {
        int choice;

        do {
            heading("Maintenance Staff");

            menuItem(1, "View Drone Fleet");
            menuItem(2, "Recharge Drone");
            menuItem(3, "Perform Maintenance");
            menuItem(4, "Logout", ERR);

            line();
            prompt("   Enter choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    service.displayDroneFleet(drones);
                    break;
                case 2:
                    rechargeDrone();
                    break;
                case 3:
                    maintenance();
                    break;
                case 4:
                    success("Logged out.");
                    break;
                default:
                    error("Invalid choice.");
            }
        } while (choice != 4);
    }

    static void recipientMenu() {
        int choice;

        do {
            heading("Hospital / Recipient");

            menuItem(1, "View Delivery / Flight History");
            menuItem(2, "Logout", ERR);

            line();
            prompt("   Enter choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    service.displayFlightLogs();
                    break;
                case 2:
                    success("Logged out.");
                    break;
                default:
                    error("Invalid choice.");
            }
        } while (choice != 2);
    }

    // ---------- Actions ----------

    static void submitRequest() {

        heading("New Emergency Request");

        prompt("Enter item name: ");
        String item = sc.nextLine();

        prompt("Enter payload weight (kg): ");
        double weight = readDouble();

        System.out.println();
        System.out.println(BOLD + PRIMARY + "Priority Levels" + RESET);
        thinLine();
        System.out.println("   " + BOLD + ACCENT + "[1]" + RESET + "  " + BOLD + ERR + "CRITICAL" + RESET);
        System.out.println("   " + BOLD + ACCENT + "[2]" + RESET + "  " + ORANGE + "HIGH" + RESET);
        System.out.println("   " + BOLD + ACCENT + "[3]" + RESET + "  " + YELLOW + "MEDIUM" + RESET);
        System.out.println("   " + BOLD + ACCENT + "[4]" + RESET + "  " + OK + "LOW" + RESET);
        thinLine();

        prompt("Choose priority: ");
        int p = readInt();

        Priority priority;

        switch (p) {
            case 1:
                priority = Priority.CRITICAL;
                break;
            case 2:
                priority = Priority.HIGH;
                break;
            case 3:
                priority = Priority.MEDIUM;
                break;
            case 4:
                priority = Priority.LOW;
                break;
            default:
                error("Invalid priority.");
                return;
        }

        System.out.println();
        System.out.println(BOLD + PRIMARY + "Available Destinations" + RESET);
        thinLine();
        System.out.println("   " + BOLD + ACCENT + "L2" + RESET + TEXT + "  -  Hospital" + RESET);
        System.out.println("   " + BOLD + ACCENT + "L3" + RESET + TEXT + "  -  Clinic" + RESET);
        thinLine();

        prompt("Enter destination ID: ");
        String destination = sc.nextLine().trim().toUpperCase();
        System.out.print(RESET);

        if (!destination.equals("L2") && !destination.equals("L3")) {
            error("Invalid destination.");
            return;
        }

        if (item.trim().isEmpty() || !Double.isFinite(weight) || weight <= 0) {
            error("Enter a valid item and positive weight.");
            return;
        }

        EmergencyRequest request = new EmergencyRequest(
                "R" + requestCounter++,
                item,
                weight,
                priority,
                destination,
                System.currentTimeMillis(),
                "Terminal User"
        );

        service.submitRequest(request);
        success("Emergency request submitted successfully!");
    }

    static void showActiveMissions() {
        if (activeMissions.isEmpty()) {
            warning("No active missions.");
            return;
        }

        heading("Active Missions");

        for (int i = 0; i < activeMissions.size(); i++) {
            Mission mission = activeMissions.get(i);

            System.out.println();
            System.out.println(BOLD + ACCENT + "   MISSION " + (i + 1) + RESET);
            thinLine();
            infoRow("Mission ID", String.valueOf(mission.getId()), TEXT);
            infoRow("Drone", String.valueOf(mission.getDrone().getId()), TEXT);
            infoRow("Destination", String.valueOf(mission.getRequest().getDestinationId()), TEXT);
            infoRow("Status", String.valueOf(mission.getStatus()), OK);
        }
    }

    static void completeMission() {

        if (activeMissions.isEmpty()) {
            warning("No dispatched missions to complete.");
            return;
        }

        showActiveMissions();

        prompt("\nSelect mission number: ");
        int n = readInt();

        if (n < 1 || n > activeMissions.size()) {
            error("Invalid selection.");
            return;
        }

        Mission mission = activeMissions.get(n - 1);
        service.completeMission(mission);

        if (mission.getStatus() == MissionStatus.COMPLETED) {
            activeMissions.remove(n - 1);
        }
    }

    static void rechargeDrone() {
        Drone drone = selectDrone();

        if (drone != null) {
            service.rechargeDrone(drone);
        }
    }

    static void maintenance() {
        Drone drone = selectDrone();

        if (drone != null) {
            service.serviceDrone(drone);
        }
    }

    static Drone selectDrone() {

        prompt("Enter Drone ID (D1/D2): ");
        String id = sc.nextLine().trim().toUpperCase();
        System.out.print(RESET);

        for (Drone drone : drones) {
            if (drone.getId().equals(id)) {
                return drone;
            }
        }

        error("Drone not found.");
        return null;
    }

    // ---------- Input helpers ----------

    static int readInt() {
        try {
            int value = Integer.parseInt(sc.nextLine().trim());
            System.out.print(RESET);
            return value;
        } catch (NumberFormatException e) {
            System.out.print(RESET);
            return -1;
        }
    }

    static double readDouble() {
        try {
            double value = Double.parseDouble(sc.nextLine().trim());
            System.out.print(RESET);
            return value;
        } catch (NumberFormatException e) {
            System.out.print(RESET);
            return -1;
        }
    }
}