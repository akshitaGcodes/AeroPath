package aeropath.graph;
import aeropath.Location;
import java.util.*;

public class RouteResult {

    private final List<Location> path;
    private final double totalDistance;

    public RouteResult(List<Location> path, double totalDistance) {
        this.path = new ArrayList<>(path);
        this.totalDistance = totalDistance;
    }

    public List<Location> getPath() {
        return Collections.unmodifiableList(path);
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public boolean isReachable() {
        return !path.isEmpty();
    }

    @Override
    public String toString() {
        return "Path: " + path + ", Total distance: " + totalDistance;
    }
}