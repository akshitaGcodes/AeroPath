
package aeropath.graph;

import aeropath.Location;
import aeropath.LocationType;

public class GraphTest {

    public static void main(String[] args) {

        Location base = new Location(
            "L1", "Base", LocationType.BASE, 0, 0
        );

        Location hospital = new Location(
            "L2", "Hospital", LocationType.HOSPITAL, 3, 4
        );

        Location clinic = new Location(
            "L3", "Clinic", LocationType.CLINIC, 6, 8
        );

        Graph graph = new Graph();

        graph.addEdge(base, hospital, 5);
        graph.addEdge(hospital, clinic, 5);
        graph.addEdge(base, clinic, 15);

        System.out.println("GRAPH:");
        graph.displayGraph();

        PathFinder dijkstra = new DijkstraPathFinder();
        RouteResult result1 = dijkstra.findPath(graph, base, clinic);

        System.out.println("\nDIJKSTRA:");
        System.out.println(result1);

        PathFinder astar = new AStarPathFinder();
        RouteResult result2 = astar.findPath(graph, base, clinic);

        System.out.println("\nA STAR:");
        System.out.println(result2);
    }
}
