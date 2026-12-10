# AeroPath: Emergency Drone Fleet Management System

**Roads delay. Emergencies don't. AeroPath sends the right drone, first.**

AeroPath is a Java command-line simulator for dispatching emergency medical drone deliveries (blood, antivenom, vaccines and similar supplies). It ranks requests by medical urgency, checks that a drone can carry the load and fly the round trip safely, picks the drone, plans the route, and monitors flights live.

> **Status:** working software simulation (Phase 1). It does not control physical drones or use real GPS. See [Project status](#project-status) for exactly what works today and what is planned.

---

## Why this exists

In emergencies, supplies often miss their time window because roads are slow and dispatch is first-come, first-served. A critical blood request can wait behind a routine delivery, and nothing automatically checks that a drone can actually complete the mission. AeroPath makes urgency, feasibility and route a single, explainable decision.

## What it does

1. **Takes a request** (item, weight, priority, destination).
2. **Prioritises** it with a priority queue.
3. **Filters drones** that are available and pass payload and battery checks.
4. **Selects a drone** and **plans the route** with Dijkstra's algorithm.
5. **Creates and dispatches a mission**, then **completes it**, updating battery and flight hours.
6. **Logs the flight** to CSV, **flags maintenance**, and **reports fleet status**.
7. **Simulates live telemetry** for several drones at once (progress, distance, ETA, battery).

## Web-Based User Interface

AeroPath includes a dedicated HTML-based web interface developed to make the system more intuitive, accessible and visually engaging.
The interface extends the project beyond its original command-line experience by presenting its core concepts through a graphical web experience.

UI Highlights
1. Interactive Dashboard: A visual overview of emergency requests, drone fleet information and mission-related statistics.
2. Mission Monitoring: A dedicated interface for presenting mission information, delivery progress and operational status.
3. Emergency Request Interface: A structured visual experience for exploring medical delivery requests and their priorities.
4. Drone Fleet Visualization: A graphical representation of drone availability and operational information.
5. Intelligent Dispatch Visualization: Presents the decision-making process involving request priority, drone feasibility and route selection.
6. Route Planning Interface: Visualizes the concept of shortest-path routing across the demo location network.
7. Flight History and Maintenance: Provides a visual presentation of flight records and drone maintenance information.
   
The UI follows AeroPath's visual identity, using a futuristic, aviation-inspired design language aligned with the project's branding.

Important: The web interface is currently a frontend demonstration. The Java command-line application remains the implementation of the dispatch logic, scheduling algorithms, feasibility engine, mission management and CSV-based logging. The frontend is not yet connected to the Java backend through an API.

### Sample output

```
Mission dispatched successfully!
Mission ID: M20
Request: R2 [CRITICAL] blood -> L2 (2.0 kg)
Drone: D2
Route: Path: [L1 (Base), L2 (Hospital)], Total distance: 5.0
Status: DISPATCHED
```

---

## How decisions are made

| Decision | Rule |
|---|---|
| **Who goes first** | `score = priority weight x 1000 + seconds waited`. Weights: CRITICAL 4, HIGH 3, MEDIUM 2, LOW 1. Example: CRITICAL waiting 20 s (4020) beats HIGH waiting 100 s (3100). |
| **Can it carry it?** | `payload <= drone max payload` |
| **Can it get back safely?** | `energy = 2.0 + d x (1.2 + 0.8 x payloadKg) + d x 1.2`, and `battery >= energy + 15` (percent) |
| **Which drone?** | Among available, feasible drones: the one with the **highest battery** |
| **Which route?** | Dijkstra's shortest path over the location graph (A* is implemented and tested separately, using a Euclidean heuristic) |
| **Maintenance** | Due after **20 flights** or **50 flight hours** since last service |
| **Telemetry** | `distance += speed x dt`, `progress = distance / total`, `ETA = remaining / speed`, battery drains with distance and load |

---

## Project status

| Area | Status |
|---|---|
| Priority scheduling, feasibility checks, drone selection | Working |
| Dijkstra routing in the dispatch flow | Working |
| A* pathfinding | Implemented, tested separately (not used in dispatch) |
| Mission lifecycle (CREATED, DISPATCHED, IN_FLIGHT, DELIVERED, COMPLETED) | Working. `ABORTED` exists but no abort flow yet |
| Multithreaded telemetry | Working as a standalone simulation (`SimulationTest`), not yet wired into the main menu flow |
| Flight history, maintenance rules, fleet report | Working (CSV logs) |
| Role menus (Fleet Controller, Emergency Requester, Drone Operator, Maintenance Staff, Hospital/Recipient) | Working as role-specific menus |
| Login and permission enforcement (RBAC) | **Not yet.** Roles and permissions are modelled, but menus are chosen from a role picker and permissions are not enforced |
| Database, GUI, real GPS and hardware | Planned |

Known limitations: the request queue is not re-ordered as waiting time grows (Java's `PriorityQueue` does not re-heapify), drone selection uses battery only, and the demo map is small (3 locations, 2 drones, defined in `Main.java`).

---

## Project structure

```
AeroPath/
├── README.md
├── LICENSE
├── flight_logs.csv                  # flight history written at runtime
├── docs/
│   ├── Aeropath Final Report.pdf    # full report: maths, modules, screenshots
│   ├── Aeropath_java_synopsis.pdf
│   └── AeroPath_Pitch.pptx
└── src/
    ├── aeropath/                    # domain model
    │   ├── Drone, Mission, EmergencyRequest, Location, FlightLog
    │   ├── Priority, DroneStatus, MissionStatus, Role, Permission (enums)
    │   ├── User + Admin, Dispatcher, MedicalOfficer, DroneOperator, MaintenanceStaff
    │   ├── graph/                   # Graph, Edge, PathFinder, DijkstraPathFinder, AStarPathFinder
    │   └── simulation/              # TelemetryTask, SimulationManager, TelemetryListener
    └── com/aeropath/
        ├── engine/                  # Main (CLI), PriorityScheduler, RequestComparator,
        │                            # FeasibilityEngine, DroneSelector, MissionService,
        │                            # FlightLogService, MaintenanceService, ReportService
        └── exceptions/              # InsufficientBatteryException
```

---

## Getting started

**Requirements:** JDK 17 or newer. No other dependencies.

Run these from the repository root (so `flight_logs.csv` is created and read there).

**macOS / Linux**

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.aeropath.engine.Main
```

**Windows (PowerShell)**

```powershell
mkdir out
Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName } > sources.txt
javac -d out "@sources.txt"
java -cp out com.aeropath.engine.Main
```

### Try the demo

1. Choose **[2] Emergency Requester**, submit a request (for example `blood`, `2` kg, CRITICAL, destination `L2`), then log out.
2. Choose **[1] Fleet Controller**, then **[2] Dispatch Next Mission**.
3. Choose **[3] Complete Mission** to finish the flight, then view **Flight History** or **Generate Drone Fleet Report**.
4. Choose **[4] Maintenance Staff** to recharge a drone or run maintenance.

### Other runnable demos

```bash
java -cp out aeropath.simulation.SimulationTest   # two drones flying at once, live telemetry
java -cp out aeropath.graph.GraphTest             # routing check
```

---

## Roadmap

1. **Foundations:** database (MySQL or PostgreSQL) and a REST API, real authentication with enforced permissions, automated tests, and a live-map dashboard.
2. **Realism:** real coordinates and multiple depots, weather and no-fly zones, calibrated energy model, weighted drone scoring, queue re-ranking, mission abort.
3. **Real drones:** MAVLink integration with PX4 / ArduPilot simulation first, then supervised hardware tests.
4. **Deployment:** regulation-compliant pilot on a single hospital route with a human in the loop.

## Future Roadmap

1. Foundations

Integrate the HTML frontend with the Java backend.
Develop a REST API.
Introduce MySQL or PostgreSQL database integration.
Implement real authentication and enforced role-based permissions.
Add automated testing.
Develop an integrated live-map dashboard.

2. Improved Operational Realism

Real geographical coordinates and multiple depots.
Weather conditions and no-fly zones.
Calibrated drone energy models.
Weighted drone selection based on multiple parameters.
Dynamic request queue re-ranking.
Mission abort functionality.

3. Physical Drone Integration

MAVLink integration.
PX4 / ArduPilot simulation.
Supervised hardware testing.

4. Real-World Deployment

Regulation-compliant pilot deployment.
Initial implementation on a single hospital route.
Human-supervised emergency medical deliveries.


## License

MIT. See [LICENSE](LICENSE).
