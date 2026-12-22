package DuckCompany.Fire;

import DuckCompany.Environment.Weather;
import DuckCompany.Environment.Wind;
import DuckCompany.World.CellType;
import DuckCompany.World.World;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class FireSimulatorTest {

    private final Random random = new Random(42);

    private void tick(World world, Wind wind, int times) {
        for (int i = 0; i < times; i++) {
            world.growOlder();
            FireSimulator.updateFire(world.getGrid(), new Weather(wind), random);
        }
    }

    @Test
    void burningGrassGoesThroughEveryStage() {
        World world = new World(1, 1);
        world.getCell(0, 0).setType(CellType.STRONG_FIRE);

        tick(world, Wind.NONE, 1);
        assertEquals(CellType.MEDIUM_FIRE, world.getCell(0, 0).getType());
        tick(world, Wind.NONE, 1);
        assertEquals(CellType.WEAK_FIRE, world.getCell(0, 0).getType());
        tick(world, Wind.NONE, 1);
        assertEquals(CellType.BURNED, world.getCell(0, 0).getType());
    }

    @Test
    void treesBurnLongerThanGrass() {
        World world = new World(1, 1);
        world.getCell(0, 0).setType(CellType.TREE);
        world.getCell(0, 0).setType(CellType.STRONG_FIRE);

        tick(world, Wind.NONE, FireSimulator.TREE_STAGE_TICKS * 3 - 1);
        assertTrue(world.getCell(0, 0).isBurning());
        tick(world, Wind.NONE, 1);
        assertEquals(CellType.BURNED, world.getCell(0, 0).getType());
    }

    @Test
    void rocksAndDirtStopTheFire() {
        World world = new World(3, 1);
        world.getCell(0, 0).setType(CellType.DIRT);
        world.getCell(1, 0).setType(CellType.STRONG_FIRE);
        world.getCell(2, 0).setType(CellType.IMPASSABLE);

        tick(world, Wind.NONE, 10);

        assertEquals(CellType.DIRT, world.getCell(0, 0).getType());
        assertEquals(CellType.IMPASSABLE, world.getCell(2, 0).getType());
    }

    @Test
    void nothingBurnsWithoutAFire() {
        World world = new World(10, 10);

        tick(world, Wind.EAST, 20);

        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 10; y++) {
                assertEquals(CellType.GRASS, world.getCell(x, y).getType());
            }
        }
    }

    @Test
    void fireSpreadsMoreInTheDirectionOfTheWind() {
        assertTrue(countSpread(Wind.EAST, 2) > 2 * countSpread(Wind.EAST, 0));
        assertTrue(countSpread(Wind.WEST, 0) > 2 * countSpread(Wind.WEST, 2));
    }

    @Test
    void theMostDangerousNeighbourCounts() {
        // Fire on both sides: the west wind pushes the one on the right, so the chance is 0.8, not 0.2
        int caught = 0;
        for (int i = 0; i < 1000; i++) {
            World world = new World(3, 1);
            world.getCell(0, 0).setType(CellType.STRONG_FIRE);
            world.getCell(2, 0).setType(CellType.STRONG_FIRE);
            tick(world, Wind.WEST, 1);
            if (world.getCell(1, 0).isBurning()) caught++;
        }
        assertTrue(caught > 700, "caught " + caught);
    }

    // Lights the middle of three cells 1000 times and counts how often the given side catches fire
    private int countSpread(Wind wind, int side) {
        int caught = 0;
        for (int i = 0; i < 1000; i++) {
            World world = new World(3, 1);
            world.getCell(1, 0).setType(CellType.STRONG_FIRE);
            tick(world, wind, 1);
            if (world.getCell(side, 0).isBurning()) caught++;
        }
        return caught;
    }
}
