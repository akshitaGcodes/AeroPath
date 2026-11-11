package aeropath.graph;
import aeropath.Location;
import java.util.*;

public class AStarPathFinder implements PathFinder {

    private static class Node {
        Location location;
        double cost;

        Node(Location location, double cost) {
            this.location = location;
            this.cost = cost;
        }
    }

    @Override
    public RouteResult findPath(Graph graph, Location start, Location end) {

        Map<Location, Double> gScore = new HashMap<>();
        Map<Location, Location> previous = new HashMap<>();

        PriorityQueue<Node> openSet = new PriorityQueue<>(
            Comparator.comparingDouble(node -> node.cost)
        );

        for (Location location : graph.getLocations()) {
            gScore.put(location, Double.POSITIVE_INFINITY);
        }

        if (!gScore.containsKey(start) || !gScore.containsKey(end)) {
            return new RouteResult(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        gScore.put(start, 0.0);
        openSet.add(new Node(start, start.distanceTo(end)));

        while (!openSet.isEmpty()) {

            Node current = openSet.poll();
            Location currentLocation = current.location;

            if (currentLocation.equals(end)) {
                break;
            }

            for (Edge edge : graph.getNeighbours(currentLocation)) {

                Location neighbour = edge.getDestination();
                double tentativeScore =
                    gScore.get(currentLocation) + edge.getWeight();

                if (tentativeScore < gScore.getOrDefault(
                    neighbour, Double.POSITIVE_INFINITY
                )) {
                    previous.put(neighbour, currentLocation);
                    gScore.put(neighbour, tentativeScore);

                    double estimatedTotal =
                        tentativeScore + neighbour.distanceTo(end);

                    openSet.add(new Node(neighbour, estimatedTotal));
                }
            }
        }

        double distance = gScore.get(end);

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