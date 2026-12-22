package DuckCompany;

import DuckCompany.Ui.GameWindow;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        new GameWindow().initializeAndStart(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
