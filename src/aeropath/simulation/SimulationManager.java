
package aeropath.simulation;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class SimulationManager {

    private final ExecutorService executor =
            Executors.newCachedThreadPool();

    private final ConcurrentHashMap<String, Future<?>> activeMissions =
            new ConcurrentHashMap<>();

    public synchronized void startMission(TelemetryTask task, String droneId) {

        if (activeMissions.containsKey(droneId)
                && !activeMissions.get(droneId).isDone()) {
            throw new IllegalStateException(
                    "A mission is already running for this drone"
            );
        }

        Future<?> future = executor.submit(task);
        activeMissions.put(droneId, future);
    }

    public void stopMission(String droneId) {
        Future<?> future = activeMissions.get(droneId);

        if (future != null) {
            future.cancel(true);
            activeMissions.remove(droneId);
        }
    }

    public boolean isMissionRunning(String droneId) {
        Future<?> future = activeMissions.get(droneId);
        return future != null && !future.isDone();
    }

    public void shutdown() {
        for (Future<?> future : activeMissions.values()) {
            future.cancel(true);
        }

        activeMissions.clear();
        executor.shutdownNow();
    }
}
