# Tank 2025 - JavaFX Game

This project is a JavaFX-based tank combat game developed as part of the **BBM 104 - Introduction to Programming Laboratory II** course at Hacettepe University. The game challenges the player to survive against enemy tanks while accumulating points through strategic combat.

## 🎮 Gameplay and Controls

The player controls a yellow tank and must navigate the map to destroy enemy units while avoiding incoming fire.

* **Movement:** Use **Arrow Keys** (Up, Down, Left, Right) to navigate.
* **Fire:** Press the **X** key to shoot bullets.
* **Pause:** Press the **P** key to toggle the pause menu.
* **Restart:** Press the **R** key to restart after a Game Over or while paused.
* **Exit:** Press the **ESC** key to close the game immediately.

## ✨ Key Features

* **Dynamic Camera (Scrolling):** Implements both horizontal and vertical scrolling, allowing the player to explore a map larger than the window size (Bonus Feature).
* **Artificial Intelligence:** Enemy tanks move in cardinal directions and fire at random intervals to create a dynamic challenge.
* **Collision System:** Robust AABB collision detection prevents tanks from passing through walls and manages bullet-to-object interactions.
* **Visual Effects:** Includes smooth tread movement animations and explosion effects for both wall impacts and tank destruction.
* **Score & Lives:** Players start with 3 lives. Each enemy destroyed increases the score displayed in the HUD.

## 🛠️ Technical Specifications

* **Language:** Java 8 (Oracle).
* **Framework:** JavaFX (Strictly no FXML or external CSS used, as per requirements).
* **Architecture:** Utilizes a centralized `GameManager` with an `AnimationTimer` loop for real-time rendering and logic updates.
* **Graphics:** High-performance manual rendering using the JavaFX `Canvas` API.

## 🚀 How to Run

1.  Ensure you have **Java 8 SDK** installed on your system.
2.  Navigate to the project directory.
3.  Compile the source files:
    ```bash
    javac Main.java
    ```
4.  Run the application:
    ```bash
    java Main
    ```
