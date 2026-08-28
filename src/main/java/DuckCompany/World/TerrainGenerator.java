package DuckCompany.World;

import java.util.Random;

public class TerrainGenerator {

    private final Random random = new Random();

    private static final double IMPASSABLE_CHANCE = 0.10;

    public void generate(World world) {

        int cols = world.getColumns();
        int rows = world.getRows();

        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {

                Cell cell = world.getCell(x, y);

                // Create a forest area in the middle
                boolean isForest =
                        x >= cols / 3 &&
                                x <= (cols / 3) * 2 &&
                                y >= rows / 3 &&
                                y <= (rows / 3) * 2;

                // Keep some space around the fire so it can spread
                boolean nearFire =
                        Math.abs(x - cols / 2) <= 1 &&
                                Math.abs(y - rows / 2) <= 1;

                // Randomly create impassable terrain
                if (!nearFire && random.nextDouble() < IMPASSABLE_CHANCE) {
                    cell.setType(CellType.IMPASSABLE);
                }

                // Create the forest
                else if (isForest) {
                    cell.setType(CellType.TREE);
                }

                // Everything else is grass
                else {
                    cell.setType(CellType.GRASS);
                }
            }
        }

        // Ignite the center cell to start the fire simulation
        world.getCell(cols / 2, rows / 2).setType(CellType.STRONG_FIRE);
    }
}