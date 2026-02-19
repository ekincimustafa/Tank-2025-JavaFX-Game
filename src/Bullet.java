import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

    /*
        Why do we use KeyCode?
        Because it represents the same type for both player movement and bullet direction.
        This allows us to directly obtain the bullet's direction from the player.
     */

public class Bullet {
    private double x;
    private double y;
    private double speed = 4;
    private KeyCode direction;  // The direction the bullet went (which key direction it was fired in).
    private Image bulletImage;
    private boolean isPlayerOwned; // Does this bullet belong to the player or the enemy?

    public Bullet(double x, double y, KeyCode direction,boolean isPlayerOwned) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.isPlayerOwned = isPlayerOwned;
        this.bulletImage = new Image("file:assets/bullet.png");
        // Bullet is loading from the official assets' folder.
    }

    public boolean isPlayerOwned() {
        return isPlayerOwned;
    }

    // Provides the movement of the bullet (called in every frame).
    public void update() {
        switch (direction) {
            case UP:
                y -= speed;
                break;
            case DOWN:
                y += speed;
                break;
            case LEFT:
                x -= speed;
                break;
            case RIGHT:
                x += speed;
                break;
        }
    }

    // Draws the bullet on the screen (with cameraX and cameraY offsets).
    public void draw(GraphicsContext gc, double cameraX, double cameraY) {
        gc.save();

        // Calculate position on screen (taking camera drift into account).
        gc.translate(x - cameraX + bulletImage.getWidth() / 2, y - cameraY + bulletImage.getHeight() / 2);

        double angle = 0;
        switch (direction) {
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

        // Rotate the bullet according to its direction.
        gc.rotate(angle);

        // Draw the bullet centered.
        gc.drawImage(bulletImage, -bulletImage.getWidth() / 2, -bulletImage.getHeight() / 2);
        gc.restore(); // Restore the conversion to its previous state
    }

    // Get methods for external classes to learn the position and size of the bullet.
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return bulletImage.getWidth();
    }

    public double getHeight() {
        return bulletImage.getHeight();
    }
}
