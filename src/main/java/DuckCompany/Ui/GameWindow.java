package DuckCompany.Ui;

import DuckCompany.Fire.FireSimulator;
import DuckCompany.Simulation.SimulationClock;
import DuckCompany.World.Cell;
import DuckCompany.World.TerrainGenerator;
import DuckCompany.World.World;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class GameWindow {
    private GridRenderer renderer;
    private static final int CELL_SIZE = 40;

    public void initializeAndStart(Stage primaryStage) {
        primaryStage.setTitle("DuckCompany - Ecosystem & Wildfire Simulator");

        // 1. Calculate screen dimensions for full-screen grid filling
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        int cols = (int) (screenBounds.getWidth() / CELL_SIZE);
        int rows = (int) (screenBounds.getHeight() / CELL_SIZE);

        // 2. Use your World and TerrainGenerator classes
        World world = new World(cols, rows);
        TerrainGenerator generator = new TerrainGenerator();
        generator.generate(world);

        // 3. Setup Renderer and UI Scene
        renderer = new GridRenderer(world.getGrid()); // Pass the Cell[][] grid
        StackPane root = new StackPane(renderer);

        Scene scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();

        // 4. Start Simulation Clock
        SimulationClock clock = new SimulationClock(2, () -> {
            FireSimulator.updateFire(world.getGrid()); // Update fire logic
            renderer.draw();                           // Redraw screen
        });

        clock.start();
    }

    public GridRenderer getRenderer() {
        return renderer;
    }
}