# FOCUS FLOW

A student productivity desktop app built with **Java 17+ and Swing only** (custom Graphics2D painting,
Swing Timer, Java Serialization). No external libraries.

Screens: Dashboard, Focus Garden (8 hand-drawn plants, 6 growth stages), Study Planner, Assignment Calendar,
Settings (6 themes + display name).

## Run in Visual Studio Code

1. Install a JDK 17 or newer (`java -version` and `javac -version` must both work).
2. In VS Code install the **Extension Pack for Java** (Microsoft).
3. `File > Open Folder...` and choose the `FOCUS-FLOW` folder (the one containing `src`).
4. Open `src/Main.java` and click **Run** above `public static void main`
   (or press F5). VS Code treats `src` as the source folder automatically.

### Or from a terminal (inside FOCUS-FLOW)

    # macOS / Linux
    mkdir -p out && javac -d out $(find src -name "*.java") && java -cp out Main

    # Windows (PowerShell)
    mkdir out -Force; javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName; java -cp out Main

## Data

Saved automatically to `focusflow-data.ser` in the folder you launch from (the project root when
run from VS Code). Delete this file to reset the app. A corrupted file is renamed to
`focusflow-data.ser.corrupt-<time>` and a fresh one is created.

## Tips

* Focus length: 1 minute to 12 hours (hours + minutes steppers, or presets). Use 1 minute to see a whole growth cycle quickly.
* A plant is only added to the garden when the timer reaches 100%. Reset or Finish early awards nothing.
* Click a calendar date to add a task or assignment; click a task chip to edit it.
