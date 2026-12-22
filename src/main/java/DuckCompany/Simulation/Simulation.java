package DuckCompany.Simulation;

import DuckCompany.Animals.Animal;
import DuckCompany.Animals.AnimalManager;
import DuckCompany.Animals.AnimalType;
import DuckCompany.Animals.Fox;
import DuckCompany.Animals.Position;
import DuckCompany.Animals.Rabbit;
import DuckCompany.Environment.Weather;
import DuckCompany.Fire.FireSimulator;
import DuckCompany.World.Cell;
import DuckCompany.World.CellType;
import DuckCompany.World.TerrainGenerator;
import DuckCompany.World.Vegetation;
import DuckCompany.World.World;

import java.util.Random;

/**
 * The whole simulation, without any drawing, so it can run in a window or in a test.
 * The same seed in the Random always gives the same story.
 */
public class Simulation {

    // Animals from outside the map move in when a species is nearly gone, and foxes follow plenty of food
    private static final double ARRIVAL_CHANCE = 0.02;
    private static final int RABBITS_ARRIVING = 6;
    private static final int FOXES_ARRIVING = 3;
    private static final int TOO_FEW_RABBITS = 10;
    private static final int RABBITS_TO_ATTRACT_FOXES = 25; // for each fox that already lives here

    private final World world;
    private final Weather weather;
    private final AnimalManager animals = new AnimalManager();
    private final PopulationHistory history = new PopulationHistory();
    private final Random random;
    private int tick;

    public Simulation(int columns, int rows, Random random) {
        this(columns, rows, Settings.balanced(columns, rows), random);
    }

    public Simulation(int columns, int rows, Settings settings, Random random) {
        this.world = new World(columns, rows);
        this.weather = new Weather(settings.wind());
        this.random = random;

        new TerrainGenerator(random).generate(world);

        addAnimals(AnimalType.RABBIT, settings.rabbits(), 0, columns);
        addAnimals(AnimalType.FOX, settings.foxes(), 0, columns);
        recordPopulation();
    }

    public void step() {
        tick++;
        weather.update(random);
        world.growOlder();
        FireSimulator.updateFire(world.getGrid(), weather, random);
        Vegetation.update(world, weather.getEvent(), random);
        animals.update(world, weather.getEvent(), random);
        welcomeNewAnimals();
        recordPopulation();
    }

    private void recordPopulation() {
        history.record(animals.count(AnimalType.RABBIT), animals.count(AnimalType.FOX));
    }

    /** Lights a cell. Only grass and trees can burn. */
    public boolean startFire(int x, int y) {
        if (!world.contains(x, y)) {
            return false;
        }
        Cell cell = world.getCell(x, y);
        if (cell.getType() != CellType.GRASS && cell.getType() != CellType.TREE) {
            return false;
        }
        cell.setType(CellType.STRONG_FIRE);
        return true;
    }

    public void startRandomFire() {
        for (int tries = 0; tries < 100; tries++) {
            if (startFire(random.nextInt(world.getColumns()), random.nextInt(world.getRows()))) {
                return;
            }
        }
    }

    private void welcomeNewAnimals() {
        if (random.nextDouble() >= ARRIVAL_CHANCE) {
            return;
        }
        int edge = Math.max(1, world.getColumns() / 10);
        int from = random.nextBoolean() ? 0 : world.getColumns() - edge;
        int rabbits = animals.count(AnimalType.RABBIT);

        int foxes = animals.count(AnimalType.FOX);

        if (rabbits < TOO_FEW_RABBITS) {
            addAnimals(AnimalType.RABBIT, RABBITS_ARRIVING, from, edge);
        } else if (rabbits >= RABBITS_TO_ATTRACT_FOXES * (foxes + 1)) {
            addAnimals(AnimalType.FOX, FOXES_ARRIVING, from, edge);
        }
    }

    private void addAnimals(AnimalType type, int amount, int fromColumn, int width) {
        int maxTries = amount * 100; // in case there is no room left
        for (int tries = 0; amount > 0 && tries < maxTries; tries++) {
            int x = fromColumn + random.nextInt(width);
            int y = random.nextInt(world.getRows());

            if (world.getCell(x, y).getType() == CellType.GRASS && animals.getAt(new Position(x, y)) == null) {
                Animal animal = type == AnimalType.RABBIT ? new Rabbit(x, y) : new Fox(x, y);
                animals.addAnimal(animal);
                amount--;
            }
        }
    }

    public PopulationHistory getHistory() {
        return history;
    }

    public World getWorld() {
        return world;
    }

    public Weather getWeather() {
        return weather;
    }

    public AnimalManager getAnimals() {
        return animals;
    }

    public int getTick() {
        return tick;
    }
}
