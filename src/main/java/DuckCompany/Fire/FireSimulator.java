package DuckCompany.Fire;

import DuckCompany.Environment.Weather;
import DuckCompany.Environment.Wind;
import DuckCompany.World.Cell;
import DuckCompany.World.CellType;

public class FireSimulator {

    public static void updateFire(Cell[][] grid, Weather weather) { //added Weather version 0.4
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

                        Wind fireDirection = getFireDirection(grid, x, y);

                        if (fireDirection != Wind.NONE) {

                            double chance = getFireSpreadChance(fireDirection, weather);

                            if (Math.random() < chance) {
                                nextTypes[x][y] = CellType.STRONG_FIRE;
                            }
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

    // version 0.4!! fire control!!
    private static double getFireSpreadChance(Wind fireDirection, Weather weather) {

        Wind wind = weather.getWind();

        if (wind == Wind.NONE) {
            return 0.5;
        }

        if (fireDirection == wind) {
            return 0.8;
        }

        if (isOppositeDirection(fireDirection, wind)) {
            return 0.2;
        }

        return 0.5;
    }

    private static boolean isOppositeDirection(Wind first, Wind second) {

        return (first == Wind.NORTH && second == Wind.SOUTH) ||
                (first == Wind.SOUTH && second == Wind.NORTH) ||
                (first == Wind.EAST && second == Wind.WEST) ||
                (first == Wind.WEST && second == Wind.EAST);
    }



    private static Wind getFireDirection(Cell[][] grid, int x, int y) {

        // Check if the fire is on the left
        if (isBurning(grid, x - 1, y)) {
            return Wind.EAST;
        }

        // Check if the fire is on the right
        if (isBurning(grid, x + 1, y)) {
            return Wind.WEST;
        }

        // Check if the fire is above
        if (isBurning(grid, x, y - 1)) {
            return Wind.SOUTH;
        }

        // Check if the fire is below
        if (isBurning(grid, x, y + 1)) {
            return Wind.NORTH;
        }

        return Wind.NONE;
    }

    private static boolean isBurning(Cell[][] grid, int x, int y) {

        if (x < 0 || x >= grid.length ||
                y < 0 || y >= grid[0].length) {
            return false;
        }

        CellType type = grid[x][y].getType();

        return type == CellType.STRONG_FIRE ||
                type == CellType.MEDIUM_FIRE ||
                type == CellType.WEAK_FIRE;
    }

//    private static boolean isDownwindFromFire(Cell[][] grid, int x, int y, Wind wind) {
//
//        switch (wind) {
//
//            case EAST:
//                return isBurning(grid, x - 1, y);
//
//            case WEST:
//                return isBurning(grid, x + 1, y);
//
//            case NORTH:
//                return isBurning(grid, x, y + 1);
//
//            case SOUTH:
//                return isBurning(grid, x, y - 1);
//
//            default:
//                return false;
//        }
//    }
//
//    private static boolean isUpwindFromFire(Cell[][] grid, int x, int y, Wind wind) {
//
//        switch (wind) {
//
//            case EAST:
//                return isBurning(grid, x + 1, y);
//
//            case WEST:
//                return isBurning(grid, x - 1, y);
//
//            case NORTH:
//                return isBurning(grid, x, y - 1);
//
//            case SOUTH:
//                return isBurning(grid, x, y + 1);
//
//            default:
//                return false;
//        }
//    }

    // we used this method for version 0.0 until 0.4 , we will change because we need to now whether one exist not just which neighbour is burning
//    private static boolean hasBurningNeighbor(Cell[][] grid, int x, int y) {
//        int[] dx = {-1, 1, 0, 0};
//        int[] dy = {0, 0, -1, 1};
//
//        for (int i = 0; i < 4; i++) {
//            int nx = x + dx[i];
//            int ny = y + dy[i];
//
//            if (nx >= 0 && nx < grid.length && ny >= 0 && ny < grid[0].length) {
//                CellType neighborType = grid[nx][ny].getType();
//
//                if (neighborType == CellType.STRONG_FIRE ||
//                        neighborType == CellType.MEDIUM_FIRE ||
//                        neighborType == CellType.WEAK_FIRE) {
//                    return true;
//                }
//            }
//        }
//        return false;
//    }
//
//}

// version  0.4 WEATHER AND WIND
}






