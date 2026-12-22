package DuckCompany.Ui;

import DuckCompany.Environment.Wind;
import DuckCompany.Simulation.Settings;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Random;
import java.util.function.Consumer;

/** Where the player chooses what the next world starts with. It covers the map while it is open. */
class SettingsMenu extends StackPane {

    private static final String TEXT = "-fx-text-fill: white; -fx-font-size: 14px;";
    private static final String QUIET_TEXT = "-fx-text-fill: #C9D6C2; -fx-font-size: 13px;";

    private final Slider rabbits = new Slider(Settings.MIN_RABBITS, Settings.MAX_RABBITS, 0);
    private final Slider foxes = new Slider(Settings.MIN_FOXES, Settings.MAX_FOXES, 0);
    private final ToggleGroup winds = new ToggleGroup();
    private final Button backButton = new Button("Back to the game");
    private final Random random = new Random();

    SettingsMenu(Consumer<Settings> onStart, Runnable onBack) {
        Label title = new Label("New world");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        Label hint = new Label("Click the map during the game to start a fire. If rabbits or foxes run out, "
                + "new ones can move in from outside.");
        hint.setStyle(QUIET_TEXT);
        hint.setWrapText(true);

        VBox panel = new VBox(18,
                title,
                createSliderRow("Rabbits at the start", rabbits),
                createSliderRow("Foxes at the start", foxes),
                createWindRow(),
                hint,
                createButtons(onStart, onBack));
        panel.setPadding(new Insets(28));
        panel.setMaxSize(480, Region.USE_PREF_SIZE);
        panel.setStyle("-fx-background-color: #1F2A1C; -fx-background-radius: 14;");

        setStyle("-fx-background-color: rgba(10, 16, 8, 0.6);");
        getChildren().add(panel);
    }

    void show(Settings settings, boolean canGoBack) {
        rabbits.setValue(settings.rabbits());
        foxes.setValue(settings.foxes());
        winds.getToggles().stream()
                .filter(toggle -> toggle.getUserData() == settings.wind())
                .forEach(winds::selectToggle);
        backButton.setVisible(canGoBack);
        backButton.setManaged(canGoBack);
        setVisible(true);
        rabbits.requestFocus();
    }

    private Settings getSettings() {
        return new Settings((int) Math.round(rabbits.getValue()), (int) Math.round(foxes.getValue()),
                (Wind) winds.getSelectedToggle().getUserData());
    }

    private static Node createSliderRow(String name, Slider slider) {
        Label label = new Label(name);
        label.setStyle(TEXT);
        label.setLabelFor(slider);
        Label value = new Label();
        value.setStyle(TEXT + "-fx-font-weight: bold;");
        value.textProperty().bind(slider.valueProperty().asString("%.0f"));
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        slider.setBlockIncrement(10);
        return new VBox(8, new HBox(label, space, value), slider);
    }

    private Node createWindRow() {
        Label label = new Label("Wind comes from");
        label.setStyle(TEXT);

        // The simulation stores where the wind blows to, the opposite of where it comes from
        HBox choices = new HBox(8,
                createWindChoice("North", Wind.SOUTH),
                createWindChoice("East", Wind.WEST),
                createWindChoice("South", Wind.NORTH),
                createWindChoice("West", Wind.EAST),
                createWindChoice("No wind", Wind.NONE));

        // Clicking the chosen one again must not leave the wind empty
        winds.selectedToggleProperty().addListener((property, before, now) -> {
            if (now == null) {
                winds.selectToggle(before);
            }
        });
        return new VBox(8, label, choices);
    }

    private ToggleButton createWindChoice(String name, Wind wind) {
        ToggleButton choice = new ToggleButton(name);
        choice.setUserData(wind);
        choice.setToggleGroup(winds);
        choice.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(choice, Priority.ALWAYS);

        choice.styleProperty().bind(Bindings.when(choice.selectedProperty())
                .then("-fx-base: #D95926; -fx-text-fill: white; -fx-font-weight: bold;")
                .otherwise(""));
        return choice;
    }

    private Node createButtons(Consumer<Settings> onStart, Runnable onBack) {
        Button randomButton = new Button("Random settings");
        randomButton.setOnAction(event -> show(Settings.random(random), backButton.isVisible()));

        backButton.setCancelButton(true); // Escape
        backButton.setOnAction(event -> onBack.run());

        Button startButton = new Button("Start");
        startButton.setDefaultButton(true); // Enter
        startButton.setOnAction(event -> onStart.accept(getSettings()));

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox buttons = new HBox(8, randomButton, space, backButton, startButton);
        buttons.setAlignment(Pos.CENTER);
        return buttons;
    }
}
