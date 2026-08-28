//package DuckCompany.Simulation;
//
//import DuckCompany.Fire.FireSimulator;
//import DuckCompany.Ui.GameWindow;
//import DuckCompany.World.Cell;
//import DuckCompany.World.CellType;
//import javafx.application.Application;
//import javafx.stage.Stage;
//
//public class Simulation extends Application {
//
//    @Override
//    public void start(Stage primaryStage) {
//        int width = 7;
//        int height = 6;
//        Cell[][] grid = new Cell[width][height];
//
//        CellType[][] layout = {
//                {CellType.GRASS, CellType.GRASS, CellType.GRASS, CellType.IMPASSABLE, CellType.GRASS, CellType.GRASS, CellType.GRASS},
//                {CellType.GRASS, CellType.TREE, CellType.GRASS, CellType.IMPASSABLE, CellType.GRASS, CellType.GRASS, CellType.GRASS},
//                {CellType.GRASS, CellType.GRASS, CellType.MEDIUM_FIRE, CellType.MEDIUM_FIRE, CellType.WEAK_FIRE, CellType.GRASS, CellType.GRASS},
//                {CellType.IMPASSABLE, CellType.IMPASSABLE, CellType.STRONG_FIRE, CellType.STRONG_FIRE, CellType.MEDIUM_FIRE, CellType.GRASS, CellType.GRASS},
//                {CellType.GRASS, CellType.GRASS, CellType.STRONG_FIRE, CellType.STRONG_FIRE, CellType.WEAK_FIRE, CellType.TREE, CellType.GRASS},
//                {CellType.GRASS, CellType.GRASS, CellType.BURNED, CellType.BURNED, CellType.GRASS, CellType.GRASS, CellType.GRASS}
//        };
//
//        for (int x = 0; x < width; x++) {
//            for (int y = 0; y < height; y++) {
//                grid[x][y] = new Cell(y, x, layout[y][x]);
//            }
//        }
//
//        GameWindow window = new GameWindow();
//        window.start(primaryStage, grid);
//
//        // Criar o relógio (2 atualizações por segundo)
//        SimulationClock clock = new SimulationClock(2, () -> {
//            FireSimulator.updateFire(grid); // Atualiza a lógica do fogo
//            window.getRenderer().draw();    // Redesenha o ecrã
//        });
//
//        clock.start(); // Inicia o loop
//    }
//
//    public static void main(String[] args) {
//        launch(args);
//    }
//}