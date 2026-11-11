package aeropath.graph;

import aeropath.Location;
import java.util.*;

public class Graph {

    private final Map<Location, List<Edge>> adjacencyList;

    public Graph() {
        adjacencyList = new HashMap<>();
    }

    public void addLocation(Location location) {
        adjacencyList.putIfAbsent(location, new ArrayList<>());
    }

    public void addEdge(Location source, Location destination, double weight) {

        addLocation(source);
        addLocation(destination);

        Edge edge1 = new Edge(source, destination, weight);
        Edge edge2 = new Edge(destination, source, weight);

        adjacencyList.get(source).add(edge1);
        adjacencyList.get(destination).add(edge2);
    }

    public List<Edge> getNeighbours(Location location) {
        return adjacencyList.getOrDefault(location, Collections.emptyList());
    }

    public Set<Location> getLocations() {
        return adjacencyList.keySet();
    }

    public void displayGraph() {

        for (Location location : adjacencyList.keySet()) {

            System.out.println("Location: " + location);

            for (Edge edge : adjacencyList.get(location)) {
                System.out.println(
                    " -> " + edge.getDestination()
                    + " | Distance: " + edge.getWeight()
                );
            }
        }
    }
}