package DuckCompany.Fire;

import DuckCompany.Environment.Event;
import DuckCompany.Environment.Weather;
import DuckCompany.Environment.Wind;
import DuckCompany.World.Cell;
import DuckCompany.World.CellType;

import java.util.Random;

public class FireSimulator {

    private static final double NORMAL_CHANCE = 0.5;
    private static final double DOWNWIND_CHANCE = 0.8;
    private static final double UPWIND_CHANCE = 0.2;

    // Trees catch fire less easily than grass, but each fire stage lasts longer
    private static final double TREE_CHANCE_FACTOR = 0.6;
    private static final double DROUGHT_CHANCE_FACTOR = 1.2;
    static final int GRASS_STAGE_TICKS = 1;
    static final int TREE_STAGE_TICKS = 3;

    public static void updateFire(Cell[][] grid, Weather weather, Random random) {
        int width = grid.length;
        int height = grid[0].length;

        // Work out the next state on a separate grid, so a new fire can't spread again in the same tick
        CellType[][] nextTypes = new CellType[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                nextTypes[x][y] = getNextType(grid, x, y, weather, random);
            }
        }

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y].setType(nextTypes[x][y]);
            }
        }
    }

    private static CellType getNextType(Cell[][] grid, int x, int y, Weather weather, Random random) {
        Cell cell = grid[x][y];
        CellType type = cell.getType();

        if (type == CellType.GRASS || type == CellType.TREE) {
            double chance = getCatchFireChance(grid, x, y, weather.getWind());
            if (type == CellType.TREE) {
                chance *= TREE_CHANCE_FACTOR;
            }
            if (weather.getEvent() == Event.DROUGHT) {
                chance *= DROUGHT_CHANCE_FACTOR;
            }
            return random.nextDouble() < chance ? CellType.STRONG_FIRE : type;
        }

        int stageTicks = cell.isForest() ? TREE_STAGE_TICKS : GRASS_STAGE_TICKS;
        if (!cell.isBurning() || cell.getAge() < stageTicks) {
            return type;
        }

        return switch (type) {
            case STRONG_FIRE -> CellType.MEDIUM_FIRE;
            case MEDIUM_FIRE -> CellType.WEAK_FIRE;
            default -> CellType.BURNED;
        };
    }

    // Looks at the four neighbours and keeps the most dangerous one
    private static double getCatchFireChance(Cell[][] grid, int x, int y, Wind wind) {
        double chance = 0;

        if (isBurning(grid, x - 1, y)) chance = Math.max(chance, getSpreadChance(Wind.EAST, wind));
        if (isBurning(grid, x + 1, y)) chance = Math.max(chance, getSpreadChance(Wind.WEST, wind));
        if (isBurning(grid, x, y - 1)) chance = Math.max(chance, getSpreadChance(Wind.SOUTH, wind));
        if (isBurning(grid, x, y + 1)) chance = Math.max(chance, getSpreadChance(Wind.NORTH, wind));

        return chance;
    }

    private static double getSpreadChance(Wind fireDirection, Wind wind) {
        if (wind == Wind.NONE) {
            return NORMAL_CHANCE;
        }
        if (fireDirection == wind) {
            return DOWNWIND_CHANCE;
        }
        if (fireDirection == wind.opposite()) {
            return UPWIND_CHANCE;
        }
        return NORMAL_CHANCE;
    }

    private static boolean isBurning(Cell[][] grid, int x, int y) {
        return x >= 0 && x < grid.length &&
                y >= 0 && y < grid[0].length &&
                grid[x][y].isBurning();
    }
}
