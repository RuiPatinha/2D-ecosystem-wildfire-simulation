package DuckCompany.Simulation;

import DuckCompany.Animals.Animal;
import DuckCompany.Animals.AnimalType;
import DuckCompany.Animals.Position;
import DuckCompany.World.CellType;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {

    private String describe(Simulation simulation) {
        StringBuilder text = new StringBuilder();
        for (Animal animal : simulation.getAnimals().getAnimals()) {
            text.append(animal.getType()).append(animal.getPosition()).append(animal.getEnergy());
        }
        return text.toString();
    }

    @Test
    void theSameSeedGivesTheSameStory() {
        Simulation first = new Simulation(40, 30, new Random(7));
        Simulation second = new Simulation(40, 30, new Random(7));
        for (int i = 0; i < 100; i++) {
            first.step();
            second.step();
        }
        assertEquals(describe(first), describe(second));
    }

    @Test
    void rabbitsAndFoxesLiveTogetherForALongTime() {
        Simulation simulation = new Simulation(96, 50, new Random(1));
        for (int i = 0; i < 1000; i++) {
            simulation.step();
            assertTrue(simulation.getAnimals().count(AnimalType.RABBIT) > 0, "no rabbits at tick " + i);
            assertTrue(simulation.getAnimals().count(AnimalType.FOX) > 0, "no foxes at tick " + i);
        }
    }

    @Test
    void animalsStayOnTheMapAndOutOfRocksAndFire() {
        Simulation simulation = new Simulation(40, 30, new Random(3));
        for (int i = 0; i < 300; i++) {
            if (i % 50 == 0) {
                simulation.startRandomFire();
            }
            simulation.step();

            Set<Position> used = new HashSet<>();
            for (Animal animal : simulation.getAnimals().getAnimals()) {
                Position p = animal.getPosition();
                assertTrue(simulation.getWorld().contains(p.x(), p.y()));
                assertTrue(used.add(p), "two animals at " + p);

                var cell = simulation.getWorld().getCell(p.x(), p.y());
                assertNotEquals(CellType.IMPASSABLE, cell.getType());
                assertFalse(cell.isBurning());
            }
        }
    }

    @Test
    void onlyPlantsCanBeSetOnFire() {
        Simulation simulation = new Simulation(10, 10, new Random(1));
        simulation.getWorld().getCell(2, 2).setType(CellType.GRASS);
        simulation.getWorld().getCell(3, 3).setType(CellType.IMPASSABLE);

        assertTrue(simulation.startFire(2, 2));
        assertFalse(simulation.startFire(3, 3));
        assertFalse(simulation.startFire(-1, 50));
    }
}
