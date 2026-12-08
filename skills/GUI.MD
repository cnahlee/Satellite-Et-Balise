In our existing Java project, create a first graphical interface to visualize
satellites using Java Swing and the local Nicellipse library in the project folder.

Start by examining the project structure and the Nicellipse library to understand
how to use it. Reuse the existing project configuration.

For this first version, the interface should:
- Display a simulation area with one or more satellites.
- Visually represent their movement around the Earth.
- Allow the user to start and pause the animation.
- Display each satellite’s identifier and its available or busy status.

Keep this interface independent from our current data layer. Use local mock
data for the demonstration and organize the code so we can connect it to our
model later.

Respect the existing build system and do not use Java records. Keep the code
readable and separate the responsibilities of the window, drawing and animation.

Verify that the project compiles and, if the environment allows it, launch the
interface. Then explain which files you created or modified and how to run the
demo from IntelliJ.