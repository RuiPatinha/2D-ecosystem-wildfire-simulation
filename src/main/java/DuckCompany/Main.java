package DuckCompany;

import DuckCompany.Fire.FireSimulator;
import DuckCompany.Simulation.SimulationClock;
import DuckCompany.Ui.GameWindow;
import DuckCompany.Ui.GridRenderer;
import DuckCompany.World.Cell;
import DuckCompany.World.CellType;
import DuckCompany.World.TerrainGenerator;
import DuckCompany.World.World;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;


public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // Hand off everything to the GameWindow / Simulation setup
        GameWindow window = new GameWindow();
        window.initializeAndStart(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}