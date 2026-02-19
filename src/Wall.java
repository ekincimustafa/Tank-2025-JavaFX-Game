import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Wall {
    private double x;
    private double y;
    private static Image wallImage;

    public Wall(double x, double y) {
        this.x = x;
        this.y = y;

        // wallImage is loaded only once (all walls use the same image).
        // This saves memory.
        if (wallImage == null) {
            wallImage = new Image("file:assets/wall.png");
        }
    }

    // Draws the wall on the screen (offset applied according to cameraX and cameraY).
    public void draw(GraphicsContext gc, double cameraX, double cameraY) {
        gc.drawImage(wallImage, x - cameraX, y - cameraY);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return wallImage.getWidth();
    }

    public double getHeight() {
        return wallImage.getHeight();
    }
}
