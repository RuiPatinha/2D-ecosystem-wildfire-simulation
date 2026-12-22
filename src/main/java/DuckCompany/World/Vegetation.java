package DuckCompany.World;

import DuckCompany.Environment.Event;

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
    private static final double DROUGHT_GROW_CHANCE = 0.03;

    public static void update(World world, Event event, Random random) {
        double growChance = event == Event.DROUGHT ? DROUGHT_GROW_CHANCE : GROW_CHANCE;

        for (int x = 0; x < world.getColumns(); x++) {
            for (int y = 0; y < world.getRows(); y++) {
                Cell cell = world.getCell(x, y);

                if (isReadyToGrow(cell) && random.nextDouble() < growChance) {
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
