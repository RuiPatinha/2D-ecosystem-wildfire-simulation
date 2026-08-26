package DuckCompany;

import DuckCompany.ui.GridRenderer;
import DuckCompany.world.TerrainGenerator;
import DuckCompany.world.World;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("DuckCompany - Wildfire Simulator");

        // 1. Create a world of 25 rows by 40 columns
        int rows = 25;
        int columns = 40;
        int cellSize = 20; // Each cell is 20x20 pixels

        World world = new World(rows, columns);

        // 2. Generate initial terrain (Grass + 10% Impassable obstacles)
        TerrainGenerator generator = new TerrainGenerator();
        generator.generate(world);

        // 3. Create the JavaFX Canvas matching the world size
        Canvas canvas = new Canvas(columns * cellSize, rows * cellSize);

        // 4. Render the grid onto the canvas
        GridRenderer renderer = new GridRenderer(cellSize);
        renderer.render(canvas, world);

        // 5. Setup layout and scene
        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);

        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}