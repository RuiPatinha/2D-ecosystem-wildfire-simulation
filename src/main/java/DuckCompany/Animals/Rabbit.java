package DuckCompany.Animals;

import DuckCompany.World.Cell;
import DuckCompany.World.CellType;
import DuckCompany.World.World;

import java.util.Random;

/** Eats grass, runs from foxes and is safe from them among the trees. */
public class Rabbit extends Animal {

    private static final int START_ENERGY = 20;
    private static final int GRASS_ENERGY = 12;
    private static final int FOX_SIGHT = 3;
    private static final int GRASS_SIGHT = 4;
    private static final double WANDER_CHANCE = 0.4;

    public Rabbit(int x, int y) {
        super(x, y, START_ENERGY);
    }

    @Override
    protected void act(World world, AnimalManager animals, Random random) {
        Cell cell = world.getCell(getPosition().x(), getPosition().y());

        Position fox = findNearest(FOX_SIGHT, random, p -> animals.isAt(p, AnimalType.FOX));
        if (fox != null && cell.getType() != CellType.TREE) {
            runAwayFrom(fox, world, animals, random);
            return;
        }

        if (getEnergy() <= getMaxEnergy() - GRASS_ENERGY) {
            if (cell.getType() == CellType.GRASS) {
                cell.setType(CellType.DIRT);
                eat(GRASS_ENERGY);
                return;
            }
            Position grass = findNearest(GRASS_SIGHT, random, p -> world.contains(p.x(), p.y())
                    && world.getCell(p.x(), p.y()).getType() == CellType.GRASS
                    && animals.getAt(p) == null);
            if (grass != null) {
                walkTowards(grass, world, animals, random);
                return;
            }
        }

        if (random.nextDouble() < WANDER_CHANCE) {
            wander(world, animals, random);
        }
    }

    @Override
    public AnimalType getType() {
        return AnimalType.RABBIT;
    }

    @Override
    protected int getMaxEnergy() {
        return 40;
    }

    @Override
    protected int getMaxAge() {
        return 250;
    }

    @Override
    protected int getBreedingEnergy() {
        return 28;
    }

    @Override
    protected int getBreedingPause() {
        return 14;
    }

    @Override
    protected int getPregnancyTicks() {
        return 8;
    }

    @Override
    protected int getMaxLitter() {
        return 3;
    }

    @Override
    protected int getTerritory() {
        return 4;
    }

    @Override
    protected Animal createBaby(int x, int y) {
        return new Rabbit(x, y);
    }
}
