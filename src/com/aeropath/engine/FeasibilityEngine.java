
package com.aeropath.engine;

import aeropath.Drone;
import aeropath.EmergencyRequest;

public class FeasibilityEngine {

    private static final double E_BASE = 2.0;
    private static final double EPSILON = 1.2;
    private static final double GAMMA = 0.8;
    private static final double E_RESERVE = 15.0;

    public boolean isFeasible(Drone drone, EmergencyRequest request, double distanceKm) {

        if (!drone.canCarry(request.getPayloadKg())) {
            return false;
        }

        double energyRequired = calculateEnergyRequired(request, distanceKm);

        return drone.getBatteryPct() >= energyRequired + E_RESERVE;
    }

    public double calculateEnergyRequired(EmergencyRequest request, double distanceKm) {

        double payload = request.getPayloadKg();

        double outboundEnergy =
                distanceKm * (EPSILON + GAMMA * payload);

        double returnEnergy = distanceKm * EPSILON;

        return E_BASE + outboundEnergy + returnEnergy;
    }
}
