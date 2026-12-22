package DuckCompany.World;

import DuckCompany.Environment.Event;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class VegetationTest {

    private final Random random = new Random(42);

    private void tick(World world, int times) {
        tick(world, Event.NONE, times);
    }

    private void tick(World world, Event event, int times) {
        for (int i = 0; i < times; i++) {
            world.growOlder();
            Vegetation.update(world, event, random);
        }
    }

    @Test
    void eatenGrassGrowsBackAfterAWhile() {
        World world = new World(1, 1);
        world.getCell(0, 0).setType(CellType.DIRT);

        tick(world, Vegetation.EATEN_GRASS_TICKS - 1);
        assertEquals(CellType.DIRT, world.getCell(0, 0).getType());
        tick(world, 100);
        assertEquals(CellType.GRASS, world.getCell(0, 0).getType());
    }

    @Test
    void aBurnedTreeGrowsBackAsATree() {
        World world = new World(1, 1);
        world.getCell(0, 0).setType(CellType.TREE);
        world.getCell(0, 0).setType(CellType.BURNED);

        tick(world, Vegetation.BURNED_TREE_TICKS - 1);
        assertEquals(CellType.BURNED, world.getCell(0, 0).getType());
        tick(world, 100);
        assertEquals(CellType.TREE, world.getCell(0, 0).getType());
    }

    @Test
    void newWorldsHaveGrassTreesAndRocks() {
        World world = new World(60, 40);
        new TerrainGenerator(random).generate(world);

        int trees = 0, rocks = 0, grass = 0;
        for (Cell[] column : world.getGrid()) {
            for (Cell cell : column) {
                switch (cell.getType()) {
                    case TREE -> trees++;
                    case IMPASSABLE -> rocks++;
                    case GRASS -> grass++;
                    default -> fail("unexpected " + cell.getType());
                }
            }
        }
        assertTrue(trees > 50, "trees " + trees);
        assertTrue(rocks > 50, "rocks " + rocks);
        assertTrue(grass > trees + rocks, "grass " + grass);
    }

    @Test
    void grassGrowsBackMoreSlowlyInADrought() {
        assertTrue(countGrassAfterGrazing(Event.DROUGHT) < countGrassAfterGrazing(Event.NONE) / 2);
    }

    private int countGrassAfterGrazing(Event event) {
        World world = new World(30, 30);
        for (Cell[] column : world.getGrid()) {
            for (Cell cell : column) {
                cell.setType(CellType.DIRT);
            }
        }
        tick(world, event, Vegetation.EATEN_GRASS_TICKS + 5);

        int grass = 0;
        for (Cell[] column : world.getGrid()) {
            for (Cell cell : column) {
                if (cell.getType() == CellType.GRASS) grass++;
            }
        }
        return grass;
    }
}
