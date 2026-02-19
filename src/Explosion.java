import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Explosion {
    private double x;
    private double y;
    private Image explosionImage;
    private long startTime;   // Keeps track of when the explosion started.

    // Indicates how long the explosion will last (in nanoseconds).
    // 500 million ns = 0.5 seconds.
    private long duration = 500_000_000;

    public Explosion(double x, double y, boolean big) {
        this.x = x;
        this.y = y;

        // If big is true, the big explosion image is loaded, otherwise the small explosion image is loaded.
        this.explosionImage = big ? new Image("file:assets/explosion.png") :
                                    new Image("file:assets/smallExplosion.png");
        this.startTime = System.nanoTime();
    }

    // Has the explosion expired? Check.
    public boolean isFinished(long now) {
        return now - startTime > duration;
    }

    // Draws the explosion effect on the screen.
    public void draw(GraphicsContext gc, double cameraX, double cameraY) {
        gc.drawImage(explosionImage, x - cameraX, y - cameraY);
    }
}
