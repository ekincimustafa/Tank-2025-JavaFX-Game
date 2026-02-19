import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

import java.util.List;

public class PlayerTank {
    private double x;
    private double y;
    private double speed = 2;

    // List of walls reached by the tank for collision control.
    private List<Wall> walls;

    private Image[] tankFrames;               // Two different images to be used in the tank animation.
    private int currentFrame = 0;             // Which animation frame is being displayed (0 or 1).
    private long lastFrameChange = 0;         // When was the animation frame last changed?
    private long frameInterval = 200_000_000; // How many milliseconds between animation frames (200ms).

    private boolean moving = false;

    // Which direction was he looking in last (this direction is also taken into account when firing)?
    private KeyCode lastDirection = KeyCode.UP;

    public PlayerTank(double x, double y,List<Wall> walls) {
        this.x = x;
        this.y = y;
        this.walls = walls;

        tankFrames = new Image[] { new Image("file:assets/yellowTank1.png"),
                     new Image("file:assets/yellowTank2.png")
        };
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    // Checks whether the tank's new position is a collision.
    private boolean isColliding(double newX, double newY) {
        double width = tankFrames[0].getWidth();
        double height = tankFrames[0].getHeight();

        for (Wall wall : walls) {
            boolean overlapX = newX < wall.getX() + wall.getWidth() && newX + width > wall.getX();
            boolean overlapY = newY < wall.getY() + wall.getHeight() && newY + height > wall.getY();
            if (overlapX && overlapY) {
                return true; // There's a collision.
            }
        }
        return false;
    }

    public KeyCode getLastDirection() {
        return lastDirection;
    }

    // This function is called when the player presses an arrow key.
    public void move(KeyCode key) {
        moving = true;

        double newX = x;
        double newY = y;

        switch (key) {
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
            default:
                moving = false; // No movement unless the arrow key is pressed.
                return;
        }

        // If there is no collision with the wall at the new location, move the tank.
        if (!isColliding(newX, newY)) {
            x = newX;
            y = newY;
            lastDirection = key;
        }
    }

    // The bullet exit position is adjusted according to the direction of the tank.
    public double[] getBulletSpawnPosition() {
        double tankWidth = tankFrames[0].getWidth();
        double tankHeight = tankFrames[0].getHeight();

        double bulletX = x;
        double bulletY = y;

        switch (lastDirection) {
            case UP:
                bulletX = x + tankWidth / 2 -6;
                bulletY = y - 2; // Let the bullet come out a little higher.
                break;
            case DOWN:
                bulletX = x + tankWidth / 2 -6;
                bulletY = y + tankHeight + 2;
                break;
            case LEFT:
                bulletX = x - 2;
                bulletY = y + tankHeight / 2 -6;
                break;
            case RIGHT:
                bulletX = x + tankWidth + 2;
                bulletY = y + tankHeight / 2 -6;
                break;
        }
        return new double[] { bulletX, bulletY };
    }

    // Updates the animation by transitioning between frames.
    public void updateAnimation(long now) {
        if (moving && now - lastFrameChange > frameInterval) {
            currentFrame = (currentFrame + 1) % tankFrames.length;
            lastFrameChange = now;
        }
        moving = false; // If there is no movement in this frame, remain still.
    }

    // Draws the tank on the screen (camera position is taken into account).
    public void draw(GraphicsContext gc, double cameraX, double cameraY) {
        Image currentImage = tankFrames[currentFrame];

        double imgWidth = currentImage.getWidth();
        double imgHeight = currentImage.getHeight();

        // Keep the original graphic transformation.
        gc.save();

        // Move the drawing point so that the tank is centered on the screen.
        gc.translate(x - cameraX + imgWidth / 2, y - cameraY + imgHeight / 2);

        // Determine the angle of rotation according to lastDirection.
        double angle = 0;
        switch (lastDirection) {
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
                // There is no default because lastDirection can only take 4 fixed values.

        }
        gc.rotate(angle); // Rotate the tank at the calculated angle.

        // Draw the tank relative to the center (since the drawing point is the upper left corner, it must be centered).
        gc.drawImage(currentImage, -imgWidth / 2, -imgHeight / 2);

        // Restore the original graphic conversion that was hidden.
        // This way, the rotation in this drawing does not affect other drawings.
        gc.restore();
    }
}