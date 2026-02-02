# Procedural Dungeon Generator

A Java-based Procedural Dungeon Generator that uses a Binary Space Partitioning (BSP) algorithm to create random, connected dungeon layouts.

## Features
- **Procedural Generation**: Generates a unique dungeon layout every time.
- **Visual Interface**: View the generated map with clear differentiation between walls and floors.
- **Easy to Use**: Simple "Generate New Dungeon" button to instantly create new maps.

## How to Run

### Method 1: The Easy Way (Executable)
We have packaged the application as a standalone executable.
1. Go to the `dist/DungeonGenerator` folder.
2. Double-click `DungeonGenerator.exe`.

### Method 2: The Script (Source)
If you want to compile and run from source, you can use the provided batch script.
1. Run `run.bat` in the project root directory.
   ```powershell
   .\run.bat
   ```
   This will automatically compile the Java code and launch the application.
### Preview
![image.png](image.png)
## Requirements
- **Java Development Kit (JDK) 25** (if running from source/batch script).
- The executable version comes with its own runtime and does not require a pre-installed JDK.

## Project Structure
- `src/`: Contains the Java source code (`DungeonGenerator`, `DungeonPanel`, `MainFrame`).
- `run.bat`: Helper script to compile and run.
- `dist/`: Contains the compiled executable production build.
