import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class Main extends Application {

    // The width and height of the screen (window) are defined as fixed.
    public static final int WIDTH = 1280;
    public static final int HEIGHT = 768;

    @Override
    public void start(Stage primaryStage) {
        // We are creating the area to be drawn on the game stage.
        // We used canvas because we are developing a real-time game, and canvas provides us with manual drawing control.
        // We use Canvas because we need to redraw the scene in every frame.
        Canvas canvas = new Canvas(WIDTH, HEIGHT);

        Pane root = new Pane(canvas);
        root.setStyle("-fx-background-color: black;"); // This guarantees a black background.

        Scene scene = new Scene(root);

        primaryStage.setTitle("Tank 2025");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);      // Window size should not change.
        primaryStage.show();

        // We are starting the class that will manage the game logic (the entire game revolves around this).
        new GameManager(canvas, scene,primaryStage,root);
    }

    public static void main(String[] args) {
        launch(args);  // The launch() method starts JavaFX.
    }
}
