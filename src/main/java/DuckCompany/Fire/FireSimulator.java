package DuckCompany.Fire;

import DuckCompany.World.Cell;
import DuckCompany.World.CellType;

import static DuckCompany.World.CellType.GRASS;
import static DuckCompany.World.CellType.TREE;

public class FireSimulator {

    public static void updateFire(Cell[][] grid) {
        int width = grid.length;
        int height = grid[0].length;

        CellType[][] nextTypes = new CellType[width][height]; // temporary grid to calculate the next state

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                nextTypes[x][y] = grid[x][y].getType();
            }
        }


        for (int x = 0; x < width; x++) { // lets apply the same rules to the fire transition
            for (int y = 0; y < height; y++) {
                CellType current = grid[x][y].getType();

                switch (current) {

                    case GRASS:
                    case TREE:

                        if (hasBurningNeighbor(grid, x, y)) { // if there are neighbors burning, the tile starts to burn
                            nextTypes[x][y] = CellType.STRONG_FIRE;
                        }
                        break;

                    case STRONG_FIRE:
                        nextTypes[x][y] = CellType.MEDIUM_FIRE;
                        break;

                    case MEDIUM_FIRE:
                        nextTypes[x][y] = CellType.WEAK_FIRE;
                        break;

                    case WEAK_FIRE:
                        nextTypes[x][y] = CellType.BURNED;
                        break;

                    default: // burned and impassable stay as they are
                        break;
                }
            }
        }


        for (int x = 0; x < width; x++) { // now we apply the new state to the real grid
            for (int y = 0; y < height; y++) {
                grid[x][y].setType(nextTypes[x][y]);
            }
        }
    }
    private static boolean hasBurningNeighbor(Cell[][] grid, int x, int y) {
        int[] dx = {-1, 1, 0, 0};
        int[] dy = {0, 0, -1, 1};

        for (int i = 0; i < 4; i++) {
            int nx = x + dx[i];
            int ny = y + dy[i];

            if (nx >= 0 && nx < grid.length && ny >= 0 && ny < grid[0].length) {
                CellType neighborType = grid[nx][ny].getType();

                if (neighborType == CellType.STRONG_FIRE ||
                        neighborType == CellType.MEDIUM_FIRE ||
                        neighborType == CellType.WEAK_FIRE) {
                    return true;
                }
            }
        }
        return false;
    }

}

