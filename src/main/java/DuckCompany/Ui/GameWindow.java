package DuckCompany.Ui;

import DuckCompany.Animals.AnimalManager;
import DuckCompany.Animals.Rabbit;
import DuckCompany.Environment.Weather;
import DuckCompany.Environment.Wind;
import DuckCompany.Fire.FireSimulator;
import DuckCompany.Simulation.SimulationClock;
import DuckCompany.World.CellType;
import DuckCompany.World.TerrainGenerator;
import DuckCompany.World.Vegetation;
import DuckCompany.World.World;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.scene.input.KeyCode;

import java.util.Random;


public class GameWindow {
    private GridRenderer renderer;
    private final Random random = new Random();
    private static final int CELL_SIZE = 20;

    public void initializeAndStart(Stage primaryStage) {
        primaryStage.setTitle("DuckCompany - Ecosystem & Wildfire Simulator");

        // 1. Calculate screen dimensions for full-screen grid filling
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        int cols = (int) (screenBounds.getWidth() / CELL_SIZE);
        int rows = (int) (screenBounds.getHeight() / CELL_SIZE);

        // 2. Use your World and TerrainGenerator classes
        World world = new World(cols, rows);
        AnimalManager animalManager = new AnimalManager();
        animalManager.addAnimal(new Rabbit(cols / 2 , rows / 2));

        TerrainGenerator generator = new TerrainGenerator(random);
        generator.generate(world);
        Weather weather = new  Weather(Wind.EAST);//added version 0.4 wind control

        // 3. Setup Renderer and UI Scene
        renderer = new GridRenderer(world.getGrid(), animalManager); // Pass the Cell[][] grid
//        StackPane root = new StackPane(renderer); changes on the 0.4 version
        Label windLabel = new Label("wind: " + weather.getWind());
        StackPane root = new StackPane(renderer);
        root.getChildren().add(windLabel);

        Scene scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F) {

                int x;
                int y;

                do {
                    x = (int) (Math.random() * world.getColumns());
                    y = (int) (Math.random() * world.getRows());
                    } while (world.getCell(x,y).getType() != CellType.GRASS);

                world.getCell(x,y).setType(CellType.STRONG_FIRE);
                renderer.draw();
            }
        });

        // 4. Start Simulation Clock
        SimulationClock clock = new SimulationClock(2, () -> {
            world.growOlder();
            FireSimulator.updateFire(world.getGrid(), weather, random);
            Vegetation.update(world, random);
            renderer.draw();                           // Redraw screen
        });

        clock.start();
    }

    public GridRenderer getRenderer() {
        return renderer;
    }
}