import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.*;
import java.util.List;

public class GameManager {

    private Stage stage;    // We need this window to close the game when you press the Escape key.
    private GraphicsContext gc;

    private PlayerTank player;

    //Follows the keys that are held down. Continuous movement is provided while the key is pressed.
    private Set<KeyCode> keysPressed = new HashSet<>();

    private List<Wall> walls = new ArrayList<>();
    private List<Bullet> bullets = new ArrayList<>();
    private List<EnemyTank> enemies = new ArrayList<>();
    private List<Explosion> explosions = new ArrayList<>();

    private long lastEnemySpawnTime = 0;
    private long enemySpawnInterval = 3_000_000_000L; // 3 saniye

    // It records the time when the last enemy was killed.
    // It is used to time the respawn of enemies after they have been killed.
    private long lastEnemyKilledTime = -1;
    private int maxEnemies = 15;

    private int lives = 3;
    private boolean gameOver = false;
    private int score = 0;

    // When you die, enemies that will spawn after a certain period of time are put on hold.
    // They spawn when the time is up.
    private Queue<Long> pendingEnemySpawns = new LinkedList<>();

    private boolean paused = false;

    // Pane objects for pause menu visibility and main scene root.
    private Pane pauseMenu;
    private Pane root;

    // Actual size of the map. The camera cannot go beyond these dimensions.
    public static final int MAP_WIDTH = 1440;
    public static final int MAP_HEIGHT = 900;

    // Camera positions that control screen movement. The player appears to be stationary in the center.
    private double cameraX = 0;
    private double cameraY = 0;

    public GameManager(Canvas canvas, Scene scene,Stage stage,Pane root) {
        this.gc = canvas.getGraphicsContext2D();
        this.stage = stage;
        this.root = root;
        this.player = new PlayerTank(720, 450, walls);
        enemies.add(new EnemyTank(100, 100, walls)); // Example enemy

        createPauseMenu(root);  // A pause screen is created.
        setupInput(scene);      // Keyboard keys are adjustable.
        createWalls();          // Map walls are installed.
        startGameLoop();        // The game cycle is started.
    }

    private void setupInput(Scene scene) {
        scene.setOnKeyPressed(e -> {
            KeyCode code = e.getCode(); // Which key is pressed is taken.
            keysPressed.add(code);
            //We add it to the keysPressed set so that the movement continues as long as the key is held down.

            // P key pause or resume the game.
            if (code == KeyCode.P && !gameOver) {
                paused = !paused;              // If paused is true, set it to false; otherwise, set it to true.
                pauseMenu.setVisible(paused);  // Make the menu visible/invisible.
            }

            // R key restart game.
            // If the game is over or paused.
            if (code == KeyCode.R && (gameOver || paused)) {
                restartGame();                  // All data is reset.
                pauseMenu.setVisible(false);
                paused = false;
            }

            // The Escape key closes the game completely.
            if (code == KeyCode.ESCAPE) {
                stage.close();  // The window closes.
            }

            // The X key fires a bullet.
            if (code == KeyCode.X && !paused && !gameOver) {
                double[] spawn = player.getBulletSpawnPosition();
                bullets.add(new Bullet(spawn[0], spawn[1], player.getLastDirection(), true));
                /*
                    spawn[0], spawn[1] = the starting position of the bullet
                    player.getLastDirection() =  the direction in which to fire
                    true = this bullet belongs to the player, not the enemy
                 */
            }
        });
        scene.setOnKeyReleased(e -> {
            keysPressed.remove(e.getCode());
            // When we release the button, it is removed from the list. The tank stops moving.
        });

        /*
            Why did we use keyPressed?
            This structure allows the player to press multiple keys at the same time.
            It also provides continuous movement when the key is held down.
         */
    }

    /*
         In JavaFX, AnimationTimer is used to update the screen in each frame.
         This allows for continuous updating and drawing operations.
     */

    private void startGameLoop() {  //  It works like an endless loop, refreshing the screen every frame.
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) { // 'now' the current time of the system.
                // This value is used for frame timing (to calculate animation delay).
                if (!gameOver && !paused) {
                    update();       // The status of all objects in the game is updated.
                    player.updateAnimation(now);
                }
                render();
            }
        };
        timer.start();
        // When the timer is started, the handle() method automatically starts running continuously in the background.
    }

    // Works when the R key is pressed when the game is over or paused.
    // Resets everything and respawns playerTank.
    private void restartGame() {
        lives = 3;
        score = 0;
        gameOver = false;
        bullets.clear();
        enemies.clear();
        explosions.clear();
        player = new PlayerTank(720, 450, walls);
    }

    // This method creates a semi-transparent pause menu that appears on the screen when the player presses the P key.
    private void createPauseMenu(Pane root) {
        pauseMenu = new Pane();
        pauseMenu.setPrefSize(Main.WIDTH, Main.HEIGHT);
        pauseMenu.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        javafx.scene.text.Text pausedText = new javafx.scene.text.Text("PAUSED");
        pausedText.setFill(Color.WHITE);
        pausedText.setFont(new Font("Arial", 52));
        pausedText.setX(Main.WIDTH / 2 - 95);
        pausedText.setY(Main.HEIGHT / 2 - 50);

        javafx.scene.text.Text infoText = new javafx.scene.text.Text("Press R to restart or ESC to exit");
        infoText.setFill(Color.LIGHTGRAY);
        infoText.setFont(new Font("Arial", 24));
        infoText.setX(Main.WIDTH / 2 - 165);
        infoText.setY(Main.HEIGHT / 2 + 10);

        // Text is added to the menu panel (graphic components).
        pauseMenu.getChildren().addAll(pausedText, infoText);

        // The menu is hidden when the game starts.
        // Only visible when the ‘P’ key is pressed.
        pauseMenu.setVisible(false);

        // The menu is on the main stage but hidden.
        // So it stays on top of the canvas where the drawing will be done,
        // but it remains invisible while the player continues to play.
        root.getChildren().add(pauseMenu);
    }

    private void update() {

        // The camera position is adjusted according to the player's position.
        cameraX = player.getX() - Main.WIDTH / 2.0;
        cameraY = player.getY() - Main.HEIGHT / 2.0;

        // Borders are set so that the camera does not extend beyond the screen.
        cameraX = Math.max(0, Math.min(cameraX, MAP_WIDTH - Main.WIDTH));
        cameraY = Math.max(0, Math.min(cameraY, MAP_HEIGHT - Main.HEIGHT));

        // The player is moved according to each key pressed.
        for (KeyCode key : keysPressed) {
            player.move(key);
        }

        for (Bullet bullet : bullets) {
            bullet.update();
        }

        long now = System.nanoTime(); // The current system time is used for time-based operations.

        // If the number of enemies is less than the maximum, new enemies can be spawned.
        if (enemies.size() < maxEnemies) {
            boolean enoughTimePassed = lastEnemyKilledTime == -1 || now - lastEnemyKilledTime > enemySpawnInterval;

            // If enough time has passed since the last enemy was killed and the last birth took place.
            if (enoughTimePassed && now - lastEnemySpawnTime > enemySpawnInterval) {
                spawnEnemyTank();
                lastEnemySpawnTime = now;
                lastEnemyKilledTime = -1; // Reset so that it does not start again after birth.
            }
        }

        // Enemy tank movement and firing behavior.
        for (EnemyTank enemy : new ArrayList<>(enemies)) {
            enemy.move(now);
            enemy.updateAnimation(now);

            // If it is necessary to fire in this frame, a bullet is created.
            if (enemy.shouldFire(now)) {
                double[] spawn = enemy.getBulletSpawnPosition();
                bullets.add(new Bullet(spawn[0], spawn[1], enemy.getDirection(),false));
            }
        }

        // Bullet impact control.
        List<Bullet> bulletsToRemove = new ArrayList<>();
        List<EnemyTank> enemiesToRemove = new ArrayList<>();

        for (Bullet bullet : bullets) {
            boolean isPlayerBullet = bullet.isPlayerOwned();

            // Are bullets hitting the walls?
            for (Wall wall : walls) {
                if (checkCollision(
                        bullet.getX(), bullet.getY(), bullet.getWidth(), bullet.getHeight(),
                        wall.getX(), wall.getY(), wall.getWidth(), wall.getHeight())) {

                    explosions.add(new Explosion(bullet.getX(), bullet.getY(), false)); // Small explosion
                    bulletsToRemove.add(bullet);
                    break; // hitting a wall is enough.
                }
            }

            // Did the player's bullet hit the enemy?
            if (isPlayerBullet) {
                for (EnemyTank enemy : enemies) {
                    if (checkCollision(
                            bullet.getX(), bullet.getY(), bullet.getWidth(), bullet.getHeight(),
                            enemy.getX(), enemy.getY(), 32, 32)) {
                        explosions.add(new Explosion(enemy.getX(), enemy.getY(), true)); // Small explosion
                        bulletsToRemove.add(bullet);
                        enemiesToRemove.add(enemy);
                        lastEnemyKilledTime = System.nanoTime(); // The time when the last enemy is killed is updated.
                        pendingEnemySpawns.add(System.nanoTime() + enemySpawnInterval);
                        // Last dreamNew enemy added to the queue
                        score += 100;
                    }
                }
            }

            // Did the enemy bullet hit the player?
            else {
                if (checkCollision(
                        bullet.getX(), bullet.getY(), bullet.getWidth(), bullet.getHeight(),
                        player.getX(), player.getY(), 32, 32)) {
                    explosions.add(new Explosion(player.getX(), player.getY(), true)); // Big explosion
                    bulletsToRemove.add(bullet);
                    lives--;

                    // If the player is still alive, they respawn; otherwise, the game ends.
                    if (lives > 0) {
                        player = new PlayerTank(720, 450, walls);
                    } else {
                        gameOver = true;
                    }
                }
            }
        }

        // Collided bullets and enemies are eliminated.
        bullets.removeAll(bulletsToRemove);
        enemies.removeAll(enemiesToRemove);

        // If the explosion effects are complete, they are deleted.
        explosions.removeIf(explosion -> explosion.isFinished(now));

        // The spawn times of enemies in the queue are checked, and enemies whose time has come are spawned.
        while (!pendingEnemySpawns.isEmpty() && pendingEnemySpawns.peek() <= now && enemies.size() < maxEnemies) {
            spawnEnemyTank();
            pendingEnemySpawns.poll(); // Get out of the queue.
        }
    }

    private void render() {
        // Deletes previous drawings and clears the screen.
        gc.clearRect(0, 0, Main.WIDTH, Main.HEIGHT);

        // Objects are drawn in sequence.
        for (Wall wall : walls) {
            wall.draw(gc, cameraX, cameraY);
        }
        for (Bullet bullet : bullets) {
            bullet.draw(gc, cameraX, cameraY);
        }
        for (EnemyTank enemy : enemies) {
            enemy.draw(gc, cameraX, cameraY);
        }
        for (Explosion explosion : explosions) {
            explosion.draw(gc, cameraX, cameraY);
        }

        player.draw(gc, cameraX, cameraY);

        // Score and health indicator.
        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 18));
        gc.fillText("Score: " + score, 17, 29);
        gc.fillText("Lives: " + lives, 17, 49);

        // Text displayed when the game is over.
        if (gameOver) {
            gc.setFill(Color.RED);
            gc.setFont(new Font("Arial", 38));
            gc.fillText("GAME OVER!", Main.WIDTH / 2 - 120, Main.HEIGHT / 2 - 20);

            gc.setFont(new Font("Arial", 26));
            gc.fillText("Your Score: " + score, Main.WIDTH / 2 - 85, Main.HEIGHT / 2 + 20);
            gc.fillText("Press R to restart!", Main.WIDTH / 2 - 110, Main.HEIGHT / 2 + 60);
        }
    }

    private void createWalls() {
        int tileWidth = 16;
        int tileHeight = 14;

        // The dimensions of each wall piece are specified. This is used to place the walls neatly on the grid.

        int cols = MAP_WIDTH  / tileWidth;
        int rows = MAP_HEIGHT  / tileHeight;

        // Top edge
        for (int col = 0; col < cols; col++) {
            walls.add(new Wall(col * tileWidth, 0));
        }

        // Bottom edge
        for (int col = 0; col < cols; col++) {
            walls.add(new Wall(col * tileWidth, MAP_HEIGHT - tileHeight));
        }

        // Left edge
        for (int row = 0; row < rows; row++) {
            walls.add(new Wall(0, row * tileHeight));
        }

        // Right edge
        for (int row = 0; row < rows; row++) {
            walls.add(new Wall(MAP_WIDTH - tileWidth, row * tileHeight));
        }

        // Center wall
        for (int col = 37; col < 54; col++) {
            walls.add(new Wall(col * 16, 410));
        }
        // Left vertical wall
        for (int row = 22; row < 43; row++) {
            walls.add(new Wall(350, row * 14));
            walls.add(new Wall(364, row * 14));
        }

        // Right vertical wall
        for (int row = 22; row < 43; row++) {
            walls.add(new Wall(1090, row * 14));
            walls.add(new Wall(1076, row * 14));
        }
    }

    /*
        This method checks whether two rectangles collide.
        The most commonly used collision detection technique in games is AABB (Axis-Aligned Bounding Box).

        There are four conditions; if all four conditions are true, then there is a collision.

        It has been used in the project to check the following:
        - Tank collision with wall.
        - Bullet collision with enemy.
        - Player collision with enemy.
     */

    private boolean checkCollision(double x1, double y1, double w1, double h1,
                                   double x2, double y2, double w2, double h2) {
        return x1 < x2 + w2 && x1 + w1 > x2 &&
                y1 < y2 + h2 && y1 + h1 > y2;
    }

    private void spawnEnemyTank() {
        Random rand = new Random();
        int attempts = 0;

        while (attempts < 10) {
            double x = rand.nextInt(GameManager.MAP_WIDTH - 32);
            double y = rand.nextInt(GameManager.MAP_HEIGHT - 32);
            // Enemy tanks are restricted so that they cannot go outside the map by not going over the edges.

            boolean collides = false;

            // Wall collision detection.
            for (Wall wall : walls) {
                if (checkCollision(x, y, 32, 32, wall.getX(), wall.getY(), wall.getWidth(), wall.getHeight())) {
                    collides = true;
                    break;
                }
            }

            // Collision control with other enemies.
            for (EnemyTank enemy : enemies) {
                if (checkCollision(x, y, 32, 32, enemy.getX(), enemy.getY(), 32, 32)) {
                    collides = true;
                    break;
                }
            }

            //  If there is no collision, create an enemy tank and add it to the list.
            if (!collides) {
                enemies.add(new EnemyTank(x, y, walls));
                break;
            }
            attempts++;

            /*
                Why did we use ‘attempts’?
                It is used to avoid entering an infinite loop and to set a safety limit.

                It tries to find a valid position, but:

                - The map may be completely full.
                - Random coordinates may not be valid.
                - It may enter an infinite loop.

                The number 10 was chosen purely for performance reasons.
             */
        }
    }
}