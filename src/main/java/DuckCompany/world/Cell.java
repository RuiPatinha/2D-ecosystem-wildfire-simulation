package DuckCompany.world;

public class Cell { //lets start to build the cells

    private final int row;
    private final int column;

    private CellType type;

    public  Cell(int row, int column, CellType type) {
        this.row= row;
        this.column= column;
        this.type= type;
    }

    public int getRow(){
        return row;
    }

    public int getColumn() {
        return column;
    }

    public CellType getType() {
        return type;
    }
    public void setType(CellType type){
        this.type= type;
    }
}

