
package aeropath;

import aeropath.graph.RouteResult;

public class Mission {

    private final String id;
    private final EmergencyRequest request;
    private final Drone drone;
    private final RouteResult route;
    private MissionStatus status;

    public Mission(String id, EmergencyRequest request,
                   Drone drone, RouteResult route) {

        this.id = id;
        this.request = request;
        this.drone = drone;
        this.route = route;
        this.status = MissionStatus.CREATED;
    }

    public String getId() {
        return id;
    }

    public EmergencyRequest getRequest() {
        return request;
    }

    public Drone getDrone() {
        return drone;
    }

    public RouteResult getRoute() {
        return route;
    }

    public MissionStatus getStatus() {
        return status;
    }

    public void setStatus(MissionStatus nextStatus) {

        if (!status.canTransitionTo(nextStatus)) {
            throw new IllegalStateException(
                "Invalid mission transition: " + status + " -> " + nextStatus
            );
        }

        status = nextStatus;
    }

    @Override
    public String toString() {
        return "Mission ID: " + id
                + "\nRequest: " + request
                + "\nDrone: " + drone.getId()
                + "\nRoute: " + route
                + "\nStatus: " + status;
    }
}
