Please add the balises to the GUI alongside the satellites, using Java Swing
and the local Nicellipse library.

Use our project context to make the visualization meaningful:

- Show several balises in the water at different positions and depths.
- Simulate horizontal, vertical, stationary or sinusoidal movement.
- Display each balise’s identifier and its current state: collecting, rising,
  waiting at the surface or transmitting.
- Show a visible connection between a balise at the surface and an available
  satellite while transmission is in progress.
- Allow the user to start and pause the animation for both balises and satellites.

Keep using local mock data so the GUI remains independent of the current data
layer. Structure the code so we can connect it to the real simulation later.
Reuse the existing GUI and project configuration, and do not use Java records.

Compile the project and launch the interface if the environment allows it.
Explain the changes and how the balises and communication are simulated.