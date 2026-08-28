package DuckCompany.World;

public class World {
    private final int rows;
    private final int columns;
    private final Cell[][] cells; // This will act as our main grid [columns][rows]

    public World(int columns, int rows) {
        this.columns = columns;
        this.rows = rows;

        // Initialize grid with columns as first dimension (X) and rows as second dimension (Y)
        this.cells = new Cell[columns][rows];

        initialize();
    }

    private void initialize() {
        for (int x = 0; x < columns; x++) {
            for (int y = 0; y < rows; y++) {
                cells[x][y] = new Cell(x, y, CellType.GRASS);
            }
        }
    }

    public Cell getCell(int x, int y) {
        return cells[x][y];
    }

    // This replaces getGrid() so it returns the actual initialized array
    public Cell[][] getGrid() {
        return cells;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }
}