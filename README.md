# Satellites et balises

## Run in IntelliJ

Use the existing project with **JDK 21**, choose **Build → Build Project**, then
run **`Main.main()`**. There is one graphical window.

- **Start / Pause** starts or stops the simulation timer.
- **Next step** advances one model step while paused.
- **Speed** selects the number of simulation steps per real second.
- Each model step represents one simulated second. The window displays its number.

## Simple structure: the GUI uses the model directly

`Main` creates a `data.Simulation` with `ScenarioExemple.creerSimulation()` and
passes that same object to `SimulationWindow`.

There are only three GUI classes:

| Class | Responsibility |
| --- | --- |
| `SimulationWindow` | The window and controls; holds the actual `Simulation`. |
| `SimulationAnimation` | Swing timer: calls `simulation.avancer()` once per tick, then refreshes the window. |
| `SimulationPanel` | Draws the actual `Balise`, `Satellite`, `Position` and `EtatBalise` values using Swing and Nicellipse. |

The panel reads `simulation.getBalises()` and `simulation.getSatellites()`.
Labels use `balise.getEtat()` and `satellite.estDisponible()`. A connection line
is drawn directly from `balise.getSatellite()`. No adapters, snapshots, duplicate
GUI state enums or separate GUI simulation are used. The `data` package keeps
its rules and has no GUI dependencies.

The top view maps satellite x positions onto a schematic orbit; drawing radii
only separate the markers. Water coordinates and depth scale come from the
model's `Domaine`. The panel only converts metres to pixels; it does not move
entities, choose satellites or change states.

## Sample values

Edit `src/demo/ScenarioExemple.java` to change the initial entities and settings.
It creates three real satellites and four real balises with different exploration
strategies. Sample positions, speeds, ranges and collection/transmission durations
are configurable. Instruments and measurements are still deferred.

The model handles horizontal wrapping, bounded depth, ascent, waiting, exclusive
reservations, successful transmission and loss of range. Collection resumes at
the current surface position after a transmission; descent depends on the chosen
exploration strategy. Start/Pause affects all these behaviors together.

## Build and tests

The IntelliJ configuration and local Nicellipse library are unchanged. Run
`ModelCheck.main()` and `SimulationCheck.main()` from the existing `tests` folder.
No external test framework or `-ea` option is needed.

From the project root:

```sh
mkdir -p out/app
find src Nicellipse/src -name '*.java' > out/app-sources.txt
javac --release 21 -encoding UTF-8 -d out/app @out/app-sources.txt
java -cp out/app Main
```

```sh
javac --release 21 -encoding UTF-8 -cp out/app -d out/app tests/ModelCheck.java tests/SimulationCheck.java
java -cp out/app ModelCheck
java -Djava.awt.headless=true -cp out/app SimulationCheck
```

The model tests cover movements, bounds, state transitions, timing, reservations
and connection loss. The GUI tests verify direct model changes, connection
rendering, resizing and timer start/pause/resume. They write
`out/simulation-check.png`.

`demo.SimulationDemo` remains an optional console diagnostic using the same model.
Detailed rules are in [`.skills/MODELE_SIMULATION.md`](.skills/MODELE_SIMULATION.md).
