package DuckCompany.World;

import java.util.Random;

/**
 * Plants grow back: eaten grass quickly, burned grass slowly and burned trees last.
 * After the waiting time each cell has a small chance per tick, so the green returns little by little.
 */
public class Vegetation {

    static final int EATEN_GRASS_TICKS = 12;
    static final int BURNED_GRASS_TICKS = 100;
    static final int BURNED_TREE_TICKS = 200;
    private static final double GROW_CHANCE = 0.1;

    public static void update(World world, Random random) {
        for (int x = 0; x < world.getColumns(); x++) {
            for (int y = 0; y < world.getRows(); y++) {
                Cell cell = world.getCell(x, y);

                if (isReadyToGrow(cell) && random.nextDouble() < GROW_CHANCE) {
                    cell.setType(cell.isForest() ? CellType.TREE : CellType.GRASS);
                }
            }
        }
    }

    private static boolean isReadyToGrow(Cell cell) {
        return switch (cell.getType()) {
            case DIRT -> cell.getAge() >= EATEN_GRASS_TICKS;
            case BURNED -> cell.getAge() >= (cell.isForest() ? BURNED_TREE_TICKS : BURNED_GRASS_TICKS);
            default -> false;
        };
    }
}
