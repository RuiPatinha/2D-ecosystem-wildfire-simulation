package DuckCompany.Ui;

import DuckCompany.Animals.Animal;
import DuckCompany.Animals.AnimalManager;
import DuckCompany.World.Cell;
import DuckCompany.World.CellType;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class GridRenderer extends Canvas {

    private Cell[][] grid;
    private static final int CELL_SIZE = 20;
    private AnimalManager animalManager;

    public GridRenderer(Cell[][] grid, AnimalManager animalManager) {
        this.grid = grid;
        this.animalManager= animalManager;
        setWidth(grid.length * CELL_SIZE);
        setHeight(grid[0].length * CELL_SIZE);
        draw();

        setOnMouseClicked(event -> {
            int x = (int) (event.getX() / CELL_SIZE);
            int y = (int) (event.getY() / CELL_SIZE);

            if (x >= 0 && x < grid.length &&
                    y >= 0 && y < grid[0].length) {

                if (grid[x][y].getType() == CellType.GRASS) {
                    grid[x][y].setType(CellType.STRONG_FIRE);
                    draw();
                }
            }
        });
    }

    public void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());

        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[x].length; y++) {
                Cell cell = grid[x][y];

                gc.setFill(getColorForCellType(cell.getType()));
                gc.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE - 2, CELL_SIZE - 2);

                gc.setStroke(Color.web("#222222"));
                gc.strokeRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE - 2, CELL_SIZE - 2);
            }
        }
        for (Animal animal : animalManager.getAnimals()) {
            gc.setFill(Color.WHITE);

            gc.fillOval(
                    animal.getX() * CELL_SIZE + 4,
                    animal.getY() * CELL_SIZE + 4,
                    CELL_SIZE - 8,
                    CELL_SIZE - 8
            );
        }
    }

    private Color getColorForCellType(CellType type) {
        switch (type) {
            case GRASS:
                return Color.web("#4CAF50");
            case IMPASSABLE:
                return Color.web("#607D8B");
            case DIRT:
                return Color.web("#8D6E63");
            case TREE:
                return Color.web("#2E7D32");
            case WEAK_FIRE:
                return Color.web("#FF9800");
            case MEDIUM_FIRE:
                return Color.web("#FF5722");
            case STRONG_FIRE:
                return Color.web("#F44336");
            case BURNED:
                return Color.web("#212121");
            default:
                return Color.WHITE;
        }
    }
}