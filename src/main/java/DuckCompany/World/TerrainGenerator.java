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

                boolean nearCenter =
                        Math.abs(x - cols / 2) <= 1 &&
                                Math.abs(y - rows / 2) <= 1;

                if (!nearCenter && random.nextDouble() < IMPASSABLE_CHANCE) {
                    cell.setType(CellType.IMPASSABLE);
                } else {
                    cell.setType(CellType.GRASS);
                }
            }
        }

        world.getCell(cols / 2, rows / 2).setType(CellType.GRASS);
    }
}