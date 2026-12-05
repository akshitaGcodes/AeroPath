
package com.aeropath.engine;

import aeropath.EmergencyRequest;
import java.util.Comparator;

public class RequestComparator implements Comparator<EmergencyRequest> {

    @Override
    public int compare(EmergencyRequest a, EmergencyRequest b) {

        long now = System.currentTimeMillis();

        double scoreA = a.calculateScore(now);
        double scoreB = b.calculateScore(now);

        int result = Double.compare(scoreB, scoreA);

        if (result != 0) {
            return result;
        }

        return Long.compare(
            a.getSubmittedAtMillis(),
            b.getSubmittedAtMillis()
        );
    }
}
