
package com.aeropath.engine;

import aeropath.FlightLog;
import java.io.*;
import java.util.*;

public class FlightLogService {

    private static final String FILE_NAME = "flight_logs.csv";

    public void saveLogs(List<FlightLog> logs) {

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {

            writer.println("missionId,droneId,fromId,toId,distanceKm,durationSec,batteryUsedPct,outcome");

            for (FlightLog log : logs) {
                writer.println(
                        log.missionId() + "," +
                        log.droneId() + "," +
                        log.fromId() + "," +
                        log.toId() + "," +
                        log.distanceKm() + "," +
                        log.durationSec() + "," +
                        log.batteryUsedPct() + "," +
                        log.outcome()
                );
            }

            System.out.println("Flight logs saved to CSV.");

        } catch (IOException e) {
            System.out.println("Error saving flight logs: " + e.getMessage());
        }
    }

    public List<FlightLog> loadLogs() {

        List<FlightLog> logs = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {

            reader.readLine();

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length == 8) {
                    logs.add(new FlightLog(
                            data[0],
                            data[1],
                            data[2],
                            data[3],
                            Double.parseDouble(data[4]),
                            Double.parseDouble(data[5]),
                            Double.parseDouble(data[6]),
                            data[7]
                    ));
                }
            }

        } catch (FileNotFoundException e) {
            System.out.println("No previous flight history found.");
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading flight logs: " + e.getMessage());
        }

        return logs;
    }
}
