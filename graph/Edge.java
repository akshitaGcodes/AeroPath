package aeropath.graph;

import aeropath.Location;

public class Edge {

    private final Location source;
    private final Location destination;
    private final double weight;

    public Edge(Location source, Location destination, double weight) {
        this.source = source;
        this.destination = destination;
        this.weight = weight;
    }

    public Location getSource() {
        return source;
    }

    public Location getDestination() {
        return destination;
    }

    public double getWeight() {
        return weight;
    }
}