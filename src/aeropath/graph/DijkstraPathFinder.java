package aeropath.graph;
import aeropath.Location;
import java.util.*;

public class DijkstraPathFinder implements PathFinder {

    private static class Node {
        Location location;
        double distance;

        Node(Location location, double distance) {
            this.location = location;
            this.distance = distance;
        }
    }

    @Override
    public RouteResult findPath(Graph graph, Location start, Location end) {

        Map<Location, Double> distances = new HashMap<>();
        Map<Location, Location> previous = new HashMap<>();

        PriorityQueue<Node> queue = new PriorityQueue<>(
            Comparator.comparingDouble(node -> node.distance)
        );

        for (Location location : graph.getLocations()) {
            distances.put(location, Double.POSITIVE_INFINITY);
        }

        if (!distances.containsKey(start) || !distances.containsKey(end)) {
            return new RouteResult(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        distances.put(start, 0.0);
        queue.add(new Node(start, 0.0));

        while (!queue.isEmpty()) {

            Node current = queue.poll();

            if (current.distance > distances.get(current.location)) {
                continue;
            }

            if (current.location.equals(end)) {
                break;
            }

            for (Edge edge : graph.getNeighbours(current.location)) {

                Location neighbour = edge.getDestination();
                double newDistance = current.distance + edge.getWeight();

                if (newDistance < distances.getOrDefault(
                    neighbour, Double.POSITIVE_INFINITY
                )) {
                    distances.put(neighbour, newDistance);
                    previous.put(neighbour, current.location);
                    queue.add(new Node(neighbour, newDistance));
                }
            }
        }

        return buildResult(start, end, previous, distances.get(end));
    }

    private RouteResult buildResult(
        Location start,
        Location end,
        Map<Location, Location> previous,
        double distance
    ) {
        if (Double.isInfinite(distance)) {
            return new RouteResult(Collections.emptyList(), distance);
        }

        List<Location> path = new ArrayList<>();
        Location current = end;

        while (current != null) {
            path.add(current);

            if (current.equals(start)) {
                break;
            }

            current = previous.get(current);
        }

        Collections.reverse(path);
        return new RouteResult(path, distance);
    }
}