package DuckCompany.Animals;

import DuckCompany.World.Cell;
import DuckCompany.World.CellType;
import DuckCompany.World.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

/**
 * What every animal shares: energy, age, looking around and moving.
 * Each species decides what to do with its turn in {@link #act}.
 */
public abstract class Animal {

    private static final int FIRE_SIGHT = 4;
    private static final int MAX_NEIGHBOURS = 3; // of its own species, to still have room for a baby

    private Position position;
    private Position previousPosition; // where it was a tick ago, so it can be drawn moving smoothly
    private Direction direction = Direction.DOWN;
    private boolean running;

    private int energy;
    private int age;
    private int ticksUntilBreeding;
    private int ticksUntilBirth; // 0 when it is not expecting babies

    protected Animal(int x, int y, int energy) {
        this.position = new Position(x, y);
        this.previousPosition = position;
        this.energy = energy;
        this.ticksUntilBreeding = getBreedingPause();
    }

    public abstract AnimalType getType();

    protected abstract int getMaxEnergy();

    protected abstract int getMaxAge();

    protected abstract int getBreedingEnergy();

    protected abstract int getBreedingPause();

    protected abstract int getPregnancyTicks();

    protected abstract int getMaxLitter();

    /** How far apart the species spreads out. */
    protected abstract int getTerritory();

    protected abstract Animal createBaby(int x, int y);

    protected abstract void act(World world, AnimalManager animals, Random random);

    /** One tick of its life. Fire always comes first. */
    void live(World world, AnimalManager animals, Random random) {
        previousPosition = position;
        running = false;
        energy--;
        age++;
        ticksUntilBreeding--;

        if (isPregnant()) {
            ticksUntilBirth--;
            if (ticksUntilBirth == 0) {
                giveBirth(world, animals, random);
            }
        }

        Position fire = findNearest(FIRE_SIGHT, random, p -> world.contains(p.x(), p.y())
                && world.getCell(p.x(), p.y()).isBurning());
        if (fire != null) {
            runAwayFrom(fire, world, animals, random);
        } else if (!findPartner(world, animals, random)) {
            act(world, animals, random);
        }
    }

    boolean isDead() {
        return energy <= 0 || age > getMaxAge();
    }

    // ── Breeding ────────────────────────────────────────────────

    private boolean canBreed() {
        return energy >= getBreedingEnergy() && ticksUntilBreeding <= 0 && !isPregnant();
    }

    private boolean isPregnant() {
        return ticksUntilBirth > 0;
    }

    /** Looks for a partner and walks to it. The babies are born later, see {@link #giveBirth}. */
    private boolean findPartner(World world, AnimalManager animals, Random random) {
        if (!canBreed() || countOwnSpecies(getTerritory(), animals) > MAX_NEIGHBOURS) {
            return false;
        }
        Position partner = findNearest(3 * getTerritory(), random,
                p -> animals.isAt(p, getType()) && animals.getAt(p).canBreed());
        if (partner == null) {
            return false;
        }
        if (position.distanceTo(partner) > 2) {
            walkTowards(partner, world, animals, random);
            return true;
        }

        ticksUntilBirth = getPregnancyTicks();
        ticksUntilBreeding = getBreedingPause();
        animals.getAt(partner).ticksUntilBreeding = getBreedingPause();
        return true;
    }

    /** Every baby costs the mother energy, so a well-fed mother has more of them. */
    private void giveBirth(World world, AnimalManager animals, Random random) {
        for (int i = 0; i < getMaxLitter(); i++) {
            List<Position> nest = getFreeNeighbours(world, animals);
            if (nest.isEmpty()) {
                return;
            }
            Position place = nest.get(random.nextInt(nest.size()));
            Animal baby = createBaby(place.x(), place.y());
            int cost = baby.energy / 2;
            if (energy <= 2 * cost) {
                return;
            }
            energy -= cost;
            animals.addAnimal(baby);
        }
    }

    private int countOwnSpecies(int distance, AnimalManager animals) {
        int count = 0;
        for (int dx = -distance; dx <= distance; dx++) {
            for (int dy = -distance; dy <= distance; dy++) {
                Position p = new Position(position.x() + dx, position.y() + dy);
                if (!p.equals(position) && animals.isAt(p, getType())) {
                    count++;
                }
            }
        }
        return count;
    }

    // ── Looking around ──────────────────────────────────────────

    /** The nearest other position that matches (a random one if several are as near), or null if none is in sight. */
    protected Position findNearest(int sight, Random random, Predicate<Position> matches) {
        Position nearest = null;
        int nearestDistance = Integer.MAX_VALUE;
        int equallyNear = 0;

        // Search in growing squares, and stop as soon as nothing further out can be nearer
        for (int ring = 1; ring <= sight && ring * ring <= nearestDistance; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                // The first and last columns are searched whole, the others only at the top and bottom
                int step = Math.abs(dx) == ring ? 1 : 2 * ring;
                for (int dy = -ring; dy <= ring; dy += step) {
                    int distance = dx * dx + dy * dy;
                    if (distance > nearestDistance) {
                        continue;
                    }
                    Position p = new Position(position.x() + dx, position.y() + dy);
                    if (!matches.test(p)) {
                        continue;
                    }
                    equallyNear = distance < nearestDistance ? 1 : equallyNear + 1;
                    if (random.nextInt(equallyNear) == 0) {
                        nearest = p;
                    }
                    nearestDistance = distance;
                }
            }
        }
        return nearest;
    }

    private List<Position> getFreeNeighbours(World world, AnimalManager animals) {
        List<Position> free = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                Position p = new Position(position.x() + dx, position.y() + dy);
                if (canEnter(p, world) && animals.getAt(p) == null) {
                    free.add(p);
                }
            }
        }
        return free;
    }

    private static boolean canEnter(Position p, World world) {
        if (!world.contains(p.x(), p.y())) {
            return false;
        }
        Cell cell = world.getCell(p.x(), p.y());
        return cell.getType() != CellType.IMPASSABLE && !cell.isBurning();
    }

    // ── Moving ──────────────────────────────────────────────────

    protected void wander(World world, AnimalManager animals, Random random) {
        List<Position> free = getFreeNeighbours(world, animals);
        if (!free.isEmpty()) {
            animals.move(this, free.get(random.nextInt(free.size())));
        }
    }

    /** One step closer. If something is in the way, it wanders to get around it. */
    protected void walkTowards(Position target, World world, AnimalManager animals, Random random) {
        Position best = position;
        for (Position p : getFreeNeighbours(world, animals)) {
            if (p.squaredDistanceTo(target) < best.squaredDistanceTo(target)) {
                best = p;
            }
        }
        if (best.equals(position)) {
            wander(world, animals, random);
        } else {
            animals.move(this, best);
        }
    }

    protected void runAwayFrom(Position danger, World world, AnimalManager animals, Random random) {
        running = true;
        List<Position> free = getFreeNeighbours(world, animals);
        if (free.isEmpty()) {
            return;
        }
        // Start from a random step, so animals don't all pick the same way out
        Position best = free.get(random.nextInt(free.size()));
        for (Position p : free) {
            if (p.squaredDistanceTo(danger) > best.squaredDistanceTo(danger)) {
                best = p;
            }
        }
        if (best.squaredDistanceTo(danger) >= position.squaredDistanceTo(danger)) {
            animals.move(this, best);
        }
    }

    void moveTo(Position next) {
        direction = Direction.between(position, next);
        position = next;
    }

    protected void setRunning() {
        running = true;
    }

    // ── State ───────────────────────────────────────────────────

    void loseEnergy(int amount) {
        energy -= amount;
    }

    protected void eat(int amount) {
        energy = Math.min(getMaxEnergy(), energy + amount);
    }

    public int getEnergy() {
        return energy;
    }

    public Position getPosition() {
        return position;
    }

    public Position getPreviousPosition() {
        return previousPosition;
    }

    public Direction getDirection() {
        return direction;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isMoving() {
        return !position.equals(previousPosition);
    }
}
