package DuckCompany.Animals;

import DuckCompany.World.CellType;
import DuckCompany.World.World;

import java.util.Random;

/**
 * Hunts rabbits when it is hungry. It can't see the ones hiding among the trees.
 * When rabbits are scarce it lives on insects and berries: enough to survive for longer, but not to breed.
 */
public class Fox extends Animal {

    private static final int START_ENERGY = 40;
    private static final int RABBIT_ENERGY = 30;
    private static final int RABBIT_SIGHT = 4; // short, so the last few rabbits are hard to find
    private static final int STEPS_WHEN_HUNTING = 2; // faster than a rabbit, or it would never catch one
    private static final double CATCH_CHANCE = 0.25;
    private static final int HUNGRY = 30;
    private static final int SNACK_ENERGY = 2;
    private static final double SNACK_CHANCE = 0.3; // gives less than the 1 energy it uses each tick
    private static final double WANDER_CHANCE = 0.6;

    public Fox(int x, int y) {
        super(x, y, START_ENERGY);
    }

    @Override
    protected void act(World world, AnimalManager animals, Random random) {
        if (getEnergy() <= getMaxEnergy() - RABBIT_ENERGY && hunt(world, animals, random)) {
            return;
        }
        if (getEnergy() < HUNGRY && random.nextDouble() < SNACK_CHANCE) {
            eat(SNACK_ENERGY);
        }
        if (random.nextDouble() < WANDER_CHANCE) {
            wander(world, animals, random);
        }
    }

    private boolean hunt(World world, AnimalManager animals, Random random) {
        Position rabbit = findNearest(RABBIT_SIGHT, random, p -> animals.isAt(p, AnimalType.RABBIT)
                && world.getCell(p.x(), p.y()).getType() != CellType.TREE);
        if (rabbit == null) {
            return false;
        }

        setRunning();
        for (int step = 0; step < STEPS_WHEN_HUNTING; step++) {
            if (getPosition().distanceTo(rabbit) == 1) {
                if (random.nextDouble() >= CATCH_CHANCE) {
                    return true; // it got away this time
                }
                animals.removeAnimal(animals.getAt(rabbit));
                animals.move(this, rabbit);
                eat(RABBIT_ENERGY);
                return true;
            }
            walkTowards(rabbit, world, animals, random);
        }
        return true;
    }

    @Override
    public AnimalType getType() {
        return AnimalType.FOX;
    }

    @Override
    protected int getMaxEnergy() {
        return 80;
    }

    @Override
    protected int getMaxAge() {
        return 500;
    }

    @Override
    protected int getBreedingEnergy() {
        return 60;
    }

    @Override
    protected int getBreedingPause() {
        return 60;
    }

    @Override
    protected int getPregnancyTicks() {
        return 25;
    }

    @Override
    protected int getMaxLitter() {
        return 3;
    }

    @Override
    protected int getTerritory() {
        return 7;
    }

    @Override
    protected Animal createBaby(int x, int y) {
        return new Fox(x, y);
    }
}
