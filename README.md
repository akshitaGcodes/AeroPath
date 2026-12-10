<div align="center">

# AeroPath

### Emergency Drone Fleet Management System

**Roads delay. Emergencies don't. AeroPath sends the right drone, first.**

[![Live Demo](https://img.shields.io/badge/Live_Demo-Vercel-000000?logo=vercel&logoColor=white)](https://aeropath-tau.vercel.app/)
![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)
![Phase](https://img.shields.io/badge/Phase_1-Software_Simulation-9b72ed)
![License](https://img.shields.io/badge/License-MIT-green)

[Live Demo](#live-demo) · [How it works](#how-decisions-are-made) · [Run the Java app](#getting-started) · [Project status](#project-status) · [Roadmap](#roadmap)

</div>

---

AeroPath is a Java command-line simulator for dispatching emergency medical drone deliveries (blood, antivenom, vaccines and similar supplies). It ranks requests by medical urgency, checks that a drone can carry the load and fly the round trip safely, picks the drone, plans the route, and monitors flights live. A browser-based dashboard demo accompanies it.

> **Status:** working software simulation (Phase 1). It does not control physical drones or use real GPS. See [Project status](#project-status) for exactly what works today and what is planned.

Built for **NovaStark Hacks 2026** (HealthTech track) at Jaypee Institute of Information Technology, Noida.

## Table of contents

- [Why this exists](#why-this-exists)
- [What it does](#what-it-does)
- [Live demo](#live-demo)
- [How decisions are made](#how-decisions-are-made)
- [Project status](#project-status)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [Roadmap](#roadmap)
- [Team](#team)
- [License](#license)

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

## Live demo

<div align="center">

### [Open the AeroPath web demo](https://aeropath-tau.vercel.app/)

</div>

The demo is a single self-contained HTML file ([`src/Simulated_UI/Aeropath_demo.html`](src/Simulated_UI/Aeropath_demo.html)) with a futuristic, aviation-inspired command-centre design. No install and no build step: it runs entirely in the browser.

> **Important:** the web interface is a **frontend demonstration**. It does not call the Java backend, control drones, or show real GPS or sensor data. The Java command-line application remains the implementation of the dispatch logic, scheduling, feasibility engine, mission management and CSV logging. Demo values (fleet specs, distances, queue) are illustrative.

### What you can do in the demo

| Page | What it shows |
|---|---|
| **Overview** | Fleet snapshot, priority-ordered request queue, fleet readiness, recent activity, and the five-step AeroPath workflow |
| **Live Mission Control** | Schematic network of Base, Hospital and Clinic, mission details and a mission register |
| **Emergency Requests** | Create, search and filter requests by priority and status, with the urgency score shown per request |
| **Drone Fleet** | Per-drone battery, payload, speed, flight hours and maintenance state, with Recharge and Perform maintenance actions |
| **Dispatch Engine** | Pick a request and run the feasibility check; see which drones pass or fail and why, then dispatch |
| **Route Planner** | Shortest-path lookup across the three-location graph, with the route highlighted |
| **Flight History** | Searchable log of completed demo missions with CSV export |
| **Maintenance** | Service thresholds (20 flights or 50 flight hours) and a Service action |
| **Analytics & Reports** | Battery levels, priority mix, fleet utilisation |
| **System Architecture** | Layered overview of the Java application and algorithms used |
| **About AeroPath** | Project profile, implemented versus planned scope, and team |

**Try this (about 30 seconds):**

1. Open **Emergency Requests** and click **Create emergency request** (for example blood, 2 kg, CRITICAL, destination L2).
2. Go to **Dispatch Engine**, select the request and click **Run feasibility & dispatch**.
3. Open **Live Mission Control** and click **Complete demo mission**, then check **Flight History**.

Changes are kept in your browser's local storage. Use **Reset demo data** on the Overview page to return to the sample state.

### Run the demo locally

Open `src/Simulated_UI/Aeropath_demo.html` in any modern browser. Fonts load from Google Fonts, so an internet connection gives the intended look (the page still works offline with fallback fonts).

### Deploy your own copy to Vercel

1. Push this repository to GitHub and import it in [Vercel](https://vercel.com/new).
2. Set **Root Directory** to `src/Simulated_UI`.
3. Set **Framework Preset** to **Other**. Leave the build and output settings empty (it is a static page).
4. Deploy. Without extra config your demo is served at `/Aeropath_demo.html`.
5. To serve it from the root URL (`/`), add a `vercel.json` inside `src/Simulated_UI/`:

   ```json
   {
     "rewrites": [{ "source": "/", "destination": "/Aeropath_demo.html" }]
   }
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

These are simulation rules, not certified flight-safety calculations.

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
| Role menus (Fleet Controller, Emergency Requester, Drone Operator, Maintenance Staff, Hospital/Recipient) | Working as role-specific menus in the CLI |
| Login and permission enforcement (RBAC) | **Not yet.** Roles and permissions are modelled, but menus are chosen from a role picker and permissions are not enforced |
| Web dashboard | Frontend demo only, with its own in-browser state. **Not connected to the Java backend** |
| Database, REST API, real GPS and hardware | Planned |

**Known limitations:** the request queue is not re-ordered as waiting time grows (Java's `PriorityQueue` does not re-heapify), drone selection uses battery only, and the demo map is small (3 locations, 2 drones, defined in `Main.java`). The web demo uses illustrative fleet and distance values that differ from the Java defaults.

---

## Project structure

```
AeroPath/
├── README.md
├── LICENSE
├── to do.txt                        # working status and next steps
├── flight_logs.csv                  # flight history written at runtime
├── docs/
│   ├── Aeropath Final Report.pdf    # full report: maths, modules, screenshots
│   ├── Aeropath_java_synopsis.pdf
│   └── AeroPath_Pitch.pptx
└── src/
    ├── Simulated_UI/
    │   └── Aeropath_demo.html       # single-file web dashboard demo (frontend only)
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

### Try the CLI demo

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

| Phase | Focus | Planned work |
|---|---|---|
| **1. Foundations** | Make it a real system | Connect the web dashboard to the Java engine through a REST API, add a database (MySQL or PostgreSQL), real authentication with enforced permissions, automated tests, and a live-map dashboard |
| **2. Realism** | Make it believable | Real coordinates and multiple depots, weather and no-fly zones, calibrated energy model, weighted drone scoring, queue re-ranking, mission abort |
| **3. Real drones** | Leave the simulator | MAVLink integration with PX4 / ArduPilot simulation first, then supervised hardware tests |
| **4. Deployment** | Real-world pilot | Regulation-compliant pilot on a single hospital route with a human in the loop |

---

## Team

**Team AeroPath** (Team ID BDA0F5), NovaStark Hacks 2026, Jaypee Institute of Information Technology, Noida.

- Akshita Gupta
- Deepanshi Goswami
- Madhav Kansal
- Priyan Saxena

Repository: [github.com/akshitaGcodes/AeroPath](https://github.com/akshitaGcodes/AeroPath)

## License

MIT. See [LICENSE](LICENSE).
