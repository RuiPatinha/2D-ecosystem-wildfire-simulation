package DuckCompany.world;

public class World { //after the cells are build, we used to build our world

    private final int rows;
    private final int columns;

    private final Cell [][] cells;

    public World(int rows, int columns)  {
        this.rows = rows;
        this.columns = columns;

        cells = new Cell[rows][columns];

        initialize();
    }

    private void initialize() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++){

                cells[row][column] = new Cell(row, column, CellType.GRASS);
            }
        }
    }

    public Cell getCell(int row, int column) {
        return cells[row][column];
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }
}
