package DuckCompany.ui;

import DuckCompany.world.Cell;
import DuckCompany.world.CellType;
import DuckCompany.world.World;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class GridRenderer {

    private final int cellSize;

    public GridRenderer(int cellSize) {
        this.cellSize = cellSize;
    }

    public void render(Canvas canvas, World world) {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Clear the canvas before every redraw
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int row = 0; row < world.getRows(); row++) {
            for (int col = 0; col < world.getColumns(); col++) {
                Cell cell = world.getCell(row, col);

                // Pick a color based on the cell type
                gc.setFill(getColorForCellType(cell.getType()));

                // Draw the rectangle for this cell
                gc.fillRect(col * cellSize, row * cellSize, cellSize, cellSize);

                // Draw a subtle grid border
                gc.setStroke(Color.web("#222222"));
                gc.strokeRect(col * cellSize, row * cellSize, cellSize, cellSize);
            }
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