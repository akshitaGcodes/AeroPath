
package com.aeropath.engine;

import com.aeropath.model.EmergencyRequest;
import java.util.Comparator;

public class RequestComparator implements Comparator<EmergencyRequest> {

    @Override
    public int compare(EmergencyRequest a, EmergencyRequest b) {

        long now = System.currentTimeMillis();

        double scoreA = a.calculateScore(now);
        double scoreB = b.calculateScore(now);

        // Higher priority score should come first
        int result = Double.compare(scoreB, scoreA);

        if (result != 0) {
            return result;
        }

        // If scores are equal, older request comes first
        return Long.compare(
            a.getSubmittedAtMillis(),
            b.getSubmittedAtMillis()
        );
    }
}
