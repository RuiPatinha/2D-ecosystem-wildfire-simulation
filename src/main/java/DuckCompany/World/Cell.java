package DuckCompany.World;

public class Cell {

    private final int row;
    private final int column;

    private CellType type;
    private int age;        // ticks since the type last changed
    private boolean forest; // a tree grows here, even while it is burning or burned

    public Cell(int row, int column, CellType type) {
        this.row = row;
        this.column = column;
        setType(type);
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public CellType getType() {
        return type;
    }

    public void setType(CellType type) {
        if (type != this.type) {
            age = 0;
        }
        if (type == CellType.TREE) {
            forest = true;
        }
        this.type = type;
    }

    public boolean isForest() {
        return forest;
    }

    public boolean isBurning() {
        return type == CellType.STRONG_FIRE ||
                type == CellType.MEDIUM_FIRE ||
                type == CellType.WEAK_FIRE;
    }

    public int getAge() {
        return age;
    }

    public void growOlder() {
        age++;
    }
}
