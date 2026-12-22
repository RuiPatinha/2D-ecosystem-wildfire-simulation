package DuckCompany.World;

import java.util.Random;

public class TerrainGenerator {

    private static final double IMPASSABLE_CHANCE = 0.05;
    private static final int CELLS_PER_FOREST = 150; // one forest for every 150 cells
    private static final int MIN_FOREST_RADIUS = 2;
    private static final int MAX_FOREST_RADIUS = 5;

    private final Random random;

    public TerrainGenerator(Random random) {
        this.random = random;
    }

    public void generate(World world) {
        placeRocks(world);

        int forests = world.getColumns() * world.getRows() / CELLS_PER_FOREST;
        for (int i = 0; i < forests; i++) {
            placeForest(world);
        }
    }

    private void placeRocks(World world) {
        for (int x = 0; x < world.getColumns(); x++) {
            for (int y = 0; y < world.getRows(); y++) {
                boolean rock = random.nextDouble() < IMPASSABLE_CHANCE;
                world.getCell(x, y).setType(rock ? CellType.IMPASSABLE : CellType.GRASS);
            }
        }
    }

    // A forest is dense in the middle and thins out towards its edge
    private void placeForest(World world) {
        int centerX = random.nextInt(world.getColumns());
        int centerY = random.nextInt(world.getRows());
        int radius = random.nextInt(MIN_FOREST_RADIUS, MAX_FOREST_RADIUS + 1);

        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = centerY - radius; y <= centerY + radius; y++) {
                if (!world.contains(x, y) || world.getCell(x, y).getType() != CellType.GRASS) {
                    continue;
                }
                double distance = Math.hypot(x - centerX, y - centerY);
                double treeChance = 0.8 * (1 - distance / (radius + 1));

                if (random.nextDouble() < treeChance) {
                    world.getCell(x, y).setType(CellType.TREE);
                }
            }
        }
    }
}
