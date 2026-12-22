package DuckCompany.Ui;

import DuckCompany.Animals.AnimalManager;
import DuckCompany.Animals.AnimalType;
import DuckCompany.Environment.Weather;
import DuckCompany.Simulation.Simulation;
import DuckCompany.Simulation.SimulationClock;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.Random;

public class GameWindow {

    private static final int START_SPEED = 2; // ticks per second
    private static final int SPACE_FOR_BARS = 90; // the title bar and the control bar

    private final BorderPane root = new BorderPane();
    private final Label status = new Label();
    private final Button pauseButton = createButton("Pause (Space)", this::togglePause);

    private int columns;
    private int rows;
    private Simulation simulation;
    private GridRenderer renderer;
    private SimulationClock clock;

    public void initializeAndStart(Stage stage) {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        columns = (int) (screen.getWidth() / GridRenderer.CELL_SIZE);
        rows = (int) ((screen.getHeight() - SPACE_FOR_BARS) / GridRenderer.CELL_SIZE);

        root.setStyle("-fx-background-color: #1F2A1C;");
        root.setTop(createControlBar());
        startNewWorld();

        clock = new SimulationClock(START_SPEED, () -> simulation.step(), this::drawFrame);

        Scene scene = new Scene(root, screen.getWidth(), screen.getHeight() - 40);
        scene.setOnKeyPressed(event -> handleKey(event.getCode()));

        stage.setTitle("DuckCompany - Ecosystem & Wildfire Simulator");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
        clock.start();
    }

    private void startNewWorld() {
        simulation = new Simulation(columns, rows, new Random());
        renderer = new GridRenderer(simulation);
        root.setCenter(renderer);
    }

    private void drawFrame(double progress) {
        renderer.draw(progress);

        AnimalManager animals = simulation.getAnimals();
        status.setText("Rabbits: %d    Foxes: %d    Wind: %s    Event: %s    Speed: %dx    Tick: %d".formatted(
                animals.count(AnimalType.RABBIT), animals.count(AnimalType.FOX),
                simulation.getWeather().getWind(), simulation.getWeather().getEvent().getLabel(), clock.getTicksPerSecond(), simulation.getTick()));
    }

    private HBox createControlBar() {
        status.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        HBox bar = new HBox(8,
                status,
                space,
                new Label("Click the map to start a fire"),
                createButton("Random fire (F)", () -> simulation.startRandomFire()),
                createButton("Wind (W)", this::changeWind),
                createButton("Slower (-)", () -> clock.slower()),
                createButton("Faster (+)", () -> clock.faster()),
                pauseButton,
                createButton("New world (N)", this::startNewWorld));
        bar.getChildren().get(2).setStyle("-fx-text-fill: #C9D6C2;");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(6, 10, 6, 10));
        return bar;
    }

    private static Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setFocusTraversable(false); // so the space bar always means pause
        button.setOnAction(event -> action.run());
        return button;
    }

    private void handleKey(KeyCode key) {
        switch (key) {
            case SPACE -> togglePause();
            case F -> simulation.startRandomFire();
            case W -> changeWind();
            case N -> startNewWorld();
            case PLUS, EQUALS, ADD -> clock.faster();
            case MINUS, SUBTRACT -> clock.slower();
            default -> { }
        }
    }

    private void changeWind() {
        Weather weather = simulation.getWeather();
        weather.setWind(weather.getWind().next());
    }

    private void togglePause() {
        clock.togglePause();
        pauseButton.setText(clock.isPaused() ? "Play (Space)" : "Pause (Space)");
    }
}
