package aeropath.graph;
import aeropath.Location;

public interface PathFinder {
    RouteResult findPath(Graph graph, Location start, Location end);
}