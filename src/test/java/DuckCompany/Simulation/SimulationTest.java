package DuckCompany.Simulation;

import DuckCompany.Animals.Animal;
import DuckCompany.Animals.AnimalType;
import DuckCompany.Animals.Position;
import DuckCompany.Environment.Wind;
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
        Simulation simulation = new Simulation(96, 53, new Random(1));
        int allRabbits = 0;
        int allFoxes = 0;
        for (int i = 0; i < 1500; i++) {
            simulation.step();
            int rabbits = simulation.getAnimals().count(AnimalType.RABBIT);
            int foxes = simulation.getAnimals().count(AnimalType.FOX);
            assertTrue(rabbits > 0, "no rabbits at tick " + i);
            assertTrue(foxes > 0, "no foxes at tick " + i);
            allRabbits += rabbits;
            allFoxes += foxes;
        }

        double rabbitsPerFox = (double) allRabbits / allFoxes;
        assertTrue(rabbitsPerFox > 2 && rabbitsPerFox < 8, "rabbits per fox: " + rabbitsPerFox);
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

    @Test
    void foxesFollowTheRabbitsWithADelay() {
        int ticks = 1500;
        int[] rabbits = new int[ticks];
        int[] foxes = new int[ticks];
        Simulation simulation = new Simulation(96, 53, new Random(1));
        for (int i = 0; i < ticks; i++) {
            simulation.step();
            rabbits[i] = simulation.getAnimals().count(AnimalType.RABBIT);
            foxes[i] = simulation.getAnimals().count(AnimalType.FOX);
        }

        double sameTime = correlation(rabbits, foxes, 0);
        double later = correlation(rabbits, foxes, 180);
        assertTrue(later > 0.5 && later > sameTime, "same time " + sameTime + ", later " + later);
    }

    // From -1 to 1: how closely the foxes follow what the rabbits did "delay" ticks before
    private double correlation(int[] rabbits, int[] foxes, int delay) {
        int count = rabbits.length - delay;
        double rabbitMean = 0;
        double foxMean = 0;
        for (int i = 0; i < count; i++) {
            rabbitMean += (double) rabbits[i] / count;
            foxMean += (double) foxes[i + delay] / count;
        }
        double together = 0;
        double rabbitSpread = 0;
        double foxSpread = 0;
        for (int i = 0; i < count; i++) {
            double r = rabbits[i] - rabbitMean;
            double f = foxes[i + delay] - foxMean;
            together += r * f;
            rabbitSpread += r * r;
            foxSpread += f * f;
        }
        return together / Math.sqrt(rabbitSpread * foxSpread);
    }

    @Test
    void aWorldStartsWithTheChosenSettings() {
        for (Settings settings : new Settings[]{
                new Settings(Settings.MAX_RABBITS, Settings.MAX_FOXES, Wind.NORTH),
                new Settings(Settings.MIN_RABBITS, Settings.MIN_FOXES, Wind.NONE)}) {
            Simulation simulation = new Simulation(60, 40, settings, new Random(1));

            assertEquals(settings.rabbits(), simulation.getAnimals().count(AnimalType.RABBIT));
            assertEquals(settings.foxes(), simulation.getAnimals().count(AnimalType.FOX));
            assertEquals(settings.wind(), simulation.getWeather().getWind());
        }
    }

    @Test
    void randomSettingsStayInsideTheLimitsOfTheMenu() {
        Random random = new Random(1);
        Set<Wind> winds = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            Settings settings = Settings.random(random);
            assertTrue(settings.rabbits() >= Settings.MIN_RABBITS && settings.rabbits() <= Settings.MAX_RABBITS);
            assertTrue(settings.foxes() >= Settings.MIN_FOXES && settings.foxes() <= Settings.MAX_FOXES);
            winds.add(settings.wind());
        }
        assertEquals(Wind.values().length, winds.size());
    }

    @Test
    void theHistoryKeepsTheLatestTicks() {
        PopulationHistory history = new PopulationHistory();
        for (int i = 0; i < PopulationHistory.CAPACITY + 50; i++) {
            history.record(i, 2 * i);
        }

        int last = PopulationHistory.CAPACITY + 49;
        assertEquals(PopulationHistory.CAPACITY, history.size());
        assertEquals(last, history.getRabbits(0));
        assertEquals(2 * (last - 10), history.getFoxes(10));
        assertEquals(50, history.getRabbits(PopulationHistory.CAPACITY - 1));
        assertThrows(IndexOutOfBoundsException.class, () -> history.getRabbits(PopulationHistory.CAPACITY));
    }
}
