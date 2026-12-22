package DuckCompany.World;

public class World {

    private final int rows;
    private final int columns;
    private final Cell[][] cells; // the main grid: [column][row], so [x][y]

    public World(int columns, int rows) {
        this.columns = columns;
        this.rows = rows;
        this.cells = new Cell[columns][rows];

        for (int x = 0; x < columns; x++) {
            for (int y = 0; y < rows; y++) {
                cells[x][y] = new Cell(y, x, CellType.GRASS);
            }
        }
    }

    public boolean contains(int x, int y) {
        return x >= 0 && x < columns && y >= 0 && y < rows;
    }

    public Cell getCell(int x, int y) {
        return cells[x][y];
    }

    public Cell[][] getGrid() {
        return cells;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public void growOlder() {
        for (Cell[] column : cells) {
            for (Cell cell : column) {
                cell.growOlder();
            }
        }
    }
}
