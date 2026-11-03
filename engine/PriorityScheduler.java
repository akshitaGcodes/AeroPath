package com.aeropath.engine;

import com.aeropath.model.EmergencyRequest;
import java.util.PriorityQueue;

public class PriorityScheduler {

    private PriorityQueue<EmergencyRequest> requests;

    public PriorityScheduler() {
        requests = new PriorityQueue<>(new RequestComparator());
    }

    public void addRequest(EmergencyRequest request) {
        requests.add(request);
    }

    public EmergencyRequest getNextRequest() {
        if (requests.isEmpty()) {
            return null;
        }

        return requests.poll();
    }

    public boolean isEmpty() {
        return requests.isEmpty();
    }

    public int getRequestCount() {
        return requests.size();
    }
}