package com.aeropath.engine;

import aeropath.Drone;
import com.aeropath.model.EmergencyRequest;

public class FeasibilityEngine {

    private static final double E_BASE = 2.0;
    private static final double EPSILON = 1.2;
    private static final double GAMMA = 0.8;
    private static final double E_RESERVE = 15.0;

    public boolean isFeasible(Drone drone, EmergencyRequest request, double distanceKm) {

        // Check payload capacity
        if (!drone.canCarry(request.getPayloadKg())) {
            return false;
        }

        // Calculate energy required for the mission
        double payload = request.getPayloadKg();

        double outboundEnergy = distanceKm * (EPSILON + GAMMA * payload);

        double returnEnergy = distanceKm * EPSILON;

        double totalEnergy = E_BASE + outboundEnergy + returnEnergy + E_RESERVE;

        // Check available battery
        if (drone.getBatteryPct() < totalEnergy) {
            return false;
        }

        return true;
    }
}