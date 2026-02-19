import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

import java.util.List;
import java.util.Random;

public class EnemyTank {
    private double x;
    private double y;
    private double speed = 1.0; // Movement speed (slightly slower than the player).

    private List<Wall> walls;

    private Image[] tankFrames;
    private int currentFrame = 0;
    private long lastFrameChange = 0;
    private long frameInterval = 200_000_000;

    private boolean moving = true;
    private KeyCode currentDirection = KeyCode.UP;
    // The tank's current direction (randomly changing).

    private long lastDirectionChange = 0;
    private long directionChangeInterval = 1_000_000_000; // 1 saniye

    // Random object for randomness.
    private Random random = new Random();

    // Fire time control.
    private long lastFireTime = 0;
    private long nextFireInterval = getRandomFireInterval();

    public EnemyTank(double x, double y, List<Wall> walls) {
        this.x = x;
        this.y = y;
        this.walls = walls;

        tankFrames = new Image[] { new Image("file:assets/whiteTank1.png"),
                     new Image("file:assets/whiteTank2.png")
        };
        currentDirection = getRandomDirection(); // The starting direction is chosen randomly.
    }

    // To select a random direction.
    private KeyCode getRandomDirection() {
        KeyCode[] directions = {KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT};
        return directions[random.nextInt(directions.length)];
    }
    // Random firing interval (between 1 and 4 seconds).
    private long getRandomFireInterval() {
        return (1 + random.nextInt(4)) * 1_000_000_000L; // 1–4 seconds
    }

    // Should the tank fire in this frame? (checked)
    public boolean shouldFire(long now) {
        if (now - lastFireTime > nextFireInterval) {
            lastFireTime = now;
            nextFireInterval = getRandomFireInterval(); // New random time set.
            return true;
        }
        return false;
    }

    // The point of departure of the bullet (adjusted according to the direction of the tank).
    public double[] getBulletSpawnPosition() {
        double width = tankFrames[0].getWidth();
        double height = tankFrames[0].getHeight();

        double bulletX = x;
        double bulletY = y;

        switch (currentDirection) {
            case UP:
                bulletX = x + width / 2 -6;
                bulletY = y - 2;
                break;
            case DOWN:
                bulletX = x + width / 2 -6;
                bulletY = y + height + 2;
                break;
            case LEFT:
                bulletX = x - 2;
                bulletY = y + height / 2 -6;
                break;
            case RIGHT:
                bulletX = x + width + 2;
                bulletY = y + height / 2 -6;
                break;
        }
        return new double[] { bulletX, bulletY };
    }

    // Controls the tank's movement and direction changes.
    public void move(long now) {
        // The direction changes randomly at regular intervals.
        if (now - lastDirectionChange > directionChangeInterval) {
            currentDirection = getRandomDirection();
            lastDirectionChange = now;
        }

        // New locations to move to.
        double newX = x;
        double newY = y;

        switch (currentDirection) {
            case UP:
                newY -= speed;
                break;
            case DOWN:
                newY += speed;
                break;
            case LEFT:
                newX -= speed;
                break;
            case RIGHT:
                newX += speed;
                break;
        }

        // If the new position does not cause a collision, move to it; otherwise, change direction.
        if (!isColliding(newX, newY)) {
            x = newX;
            y = newY;
        } else {
                currentDirection = getRandomDirection(); // Change direction if there is a collision.
        }
    }

    // Does the new location collide with the wall? (collision check).
    private boolean isColliding(double newX, double newY) {
        double width = tankFrames[0].getWidth();
        double height = tankFrames[0].getHeight();

        for (Wall wall : walls) {
            boolean overlapX = newX < wall.getX() + wall.getWidth() && newX + width > wall.getX();
            boolean overlapY = newY < wall.getY() + wall.getHeight() && newY + height > wall.getY();
            if (overlapX && overlapY) {
                return true;
            }
        }
        return false;
    }

    // The tank image changes at regular intervals to create an animation effect.
    public void updateAnimation(long now) {
        if (moving && now - lastFrameChange > frameInterval) {
            currentFrame = (currentFrame + 1) % tankFrames.length;
            lastFrameChange = now;
        }
    }

    // Draws the tank on the screen (camera offset is taken into account).
    public void draw(GraphicsContext gc, double cameraX, double cameraY) {
        Image currentImage = tankFrames[currentFrame];
        double imgWidth = currentImage.getWidth();
        double imgHeight = currentImage.getHeight();

        gc.save();
        gc.translate(x - cameraX + imgWidth / 2, y - cameraY + imgHeight / 2);

        double angle = 0;
        switch (currentDirection) {
            case UP:
                angle = 270;
                break;
            case DOWN:
                angle = 90;
                break;
            case LEFT:
                angle = 180;
                break;
            case RIGHT:
                angle = 0;
                break;
        }

        gc.rotate(angle);
        gc.drawImage(currentImage, -imgWidth / 2, -imgHeight / 2);
        gc.restore();
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public KeyCode getDirection() {
        return currentDirection;
    }
}