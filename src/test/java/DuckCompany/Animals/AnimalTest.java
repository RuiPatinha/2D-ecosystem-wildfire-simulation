package DuckCompany.Animals;

import DuckCompany.Environment.Event;
import DuckCompany.World.CellType;
import DuckCompany.World.World;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {

    private final Random random = new Random(42);
    private final World world = new World(20, 20);
    private final AnimalManager animals = new AnimalManager();

    private <T extends Animal> T add(T animal) {
        animals.addAnimal(animal);
        return animal;
    }

    private void tick(int times) {
        for (int i = 0; i < times; i++) {
            animals.update(world, Event.NONE, random);
        }
    }

    private void fillWorld(CellType type) {
        for (int x = 0; x < 20; x++) {
            for (int y = 0; y < 20; y++) {
                world.getCell(x, y).setType(type);
            }
        }
    }

    @Test
    void aHungryRabbitEatsTheGrassUnderIt() {
        Rabbit rabbit = add(new Rabbit(5, 5));
        int before = rabbit.getEnergy();

        tick(1);

        assertTrue(rabbit.getEnergy() > before);
        assertEquals(CellType.DIRT, world.getCell(5, 5).getType());
    }

    @Test
    void aRabbitWithoutFoodStarves() {
        fillWorld(CellType.DIRT);
        Rabbit rabbit = add(new Rabbit(5, 5));

        tick(rabbit.getEnergy());

        assertEquals(0, animals.count(AnimalType.RABBIT));
    }

    @Test
    void aRabbitRunsFromAFox() {
        Rabbit rabbit = add(new Rabbit(10, 10));
        Position fox = add(new Fox(8, 10)).getPosition();

        rabbit.live(world, animals, random);

        assertTrue(rabbit.isRunning());
        assertTrue(rabbit.getPosition().distanceTo(fox) > 2);
    }

    @Test
    void animalsRunFromFireAndNeverEnterIt() {
        world.getCell(10, 10).setType(CellType.STRONG_FIRE);
        Rabbit rabbit = add(new Rabbit(11, 10));
        Fox fox = add(new Fox(9, 10));

        tick(1);

        assertTrue(rabbit.getPosition().x() > 11);
        assertTrue(fox.getPosition().x() < 9);
    }

    @Test
    void animalsCaughtByTheFireDie() {
        add(new Rabbit(5, 5));
        world.getCell(5, 5).setType(CellType.STRONG_FIRE);

        tick(1);

        assertTrue(animals.getAnimals().isEmpty());
    }

    @Test
    void aFoxCatchesRabbitsInTheOpenButNotAmongTheTrees() {
        assertTrue(rabbitsLeftNextToAHungryFox(CellType.DIRT) < 100);
        assertEquals(100, rabbitsLeftNextToAHungryFox(CellType.TREE));
    }

    private int rabbitsLeftNextToAHungryFox(CellType ground) {
        fillWorld(ground);
        int left = 0;
        for (int i = 0; i < 100; i++) {
            AnimalManager pair = new AnimalManager();
            Fox fox = new Fox(5, 5);
            pair.addAnimal(fox);
            pair.addAnimal(new Rabbit(6, 5));
            fox.live(world, pair, random);
            left += pair.count(AnimalType.RABBIT);
        }
        return left;
    }

    @Test
    void babiesAreBornSomeTimeAfterTheParentsMeet() {
        Rabbit first = add(new Rabbit(5, 5));
        Rabbit second = add(new Rabbit(6, 5));

        int ticks = 0;
        while (animals.count(AnimalType.RABBIT) == 2 && ticks < 100) {
            first.eat(100);
            second.eat(100);
            tick(1);
            ticks++;
        }

        assertTrue(animals.count(AnimalType.RABBIT) > 2);
        assertEquals(first.getBreedingPause() + first.getPregnancyTicks(), ticks, 1);
    }

    @Test
    void aHungryFoxDoesNotBreed() {
        fillWorld(CellType.DIRT);
        add(new Fox(5, 5));
        add(new Fox(6, 5));

        for (int i = 0; i < 300; i++) {
            tick(1);
            assertTrue(animals.count(AnimalType.FOX) <= 2);
        }
    }

    @Test
    void aFoxLivesLongerThanItsEnergyThanksToOtherFood() {
        fillWorld(CellType.DIRT);
        Fox fox = add(new Fox(5, 5));
        tick(fox.getEnergy());
        assertEquals(1, animals.count(AnimalType.FOX));

        tick(200);
        assertEquals(0, animals.count(AnimalType.FOX), "but it can't live like that forever");
    }

    @Test
    void aFullFoxLeavesRabbitsAlone() {
        fillWorld(CellType.DIRT);
        for (int i = 0; i < 100; i++) {
            AnimalManager pair = new AnimalManager();
            Fox fox = new Fox(5, 5);
            fox.eat(100);
            pair.addAnimal(fox);
            pair.addAnimal(new Rabbit(6, 5));
            fox.live(world, pair, random);
            assertEquals(1, pair.count(AnimalType.RABBIT));
        }
    }

    @Test
    void diseaseKillsRabbitsButNotFoxes() {
        assertTrue(countSurvivors(AnimalType.RABBIT, Event.DISEASE) < countSurvivors(AnimalType.RABBIT, Event.NONE));
        assertEquals(countSurvivors(AnimalType.FOX, Event.NONE), countSurvivors(AnimalType.FOX, Event.DISEASE));
    }

    @Test
    void aHarshWinterCostsMoreEnergy() {
        assertTrue(energyAfterTenTicks(Event.HARSH_WINTER) < energyAfterTenTicks(Event.NONE));
    }

    private int countSurvivors(AnimalType type, Event event) {
        AnimalManager group = new AnimalManager();
        for (int x = 0; x < 20; x++) {
            for (int y = 0; y < 20; y += 2) {
                group.addAnimal(type == AnimalType.RABBIT ? new Rabbit(x, y) : new Fox(x, y));
            }
        }
        for (int i = 0; i < 10; i++) {
            group.update(world, event, random);
        }
        return group.count(type);
    }

    private int energyAfterTenTicks(Event event) {
        AnimalManager alone = new AnimalManager();
        Fox fox = new Fox(5, 5);
        alone.addAnimal(fox);
        for (int i = 0; i < 10; i++) {
            alone.update(world, event, random);
        }
        return fox.getEnergy();
    }

    @Test
    void aRabbitAloneHasNoBabies() {
        Rabbit rabbit = add(new Rabbit(5, 5));
        for (int i = 0; i < 100; i++) {
            rabbit.eat(100);
            tick(1);
        }
        assertEquals(1, animals.count(AnimalType.RABBIT));
    }

    @Test
    void twoAnimalsCantShareACell() {
        add(new Rabbit(5, 5));
        assertThrows(IllegalArgumentException.class, () -> animals.addAnimal(new Fox(5, 5)));
    }

    @Test
    void findsTheNearestOfSeveral() {
        Rabbit rabbit = add(new Rabbit(10, 10));
        add(new Fox(13, 13));
        add(new Fox(14, 10));
        add(new Fox(7, 7));

        // Straight 4 away is nearer than 3 away on the diagonal
        assertEquals(new Position(14, 10), rabbit.findNearest(6, random, p -> animals.isAt(p, AnimalType.FOX)));
        assertNull(rabbit.findNearest(2, random, p -> animals.isAt(p, AnimalType.FOX)));
    }

    @Test
    void hungryRabbitsSpreadOutInEveryDirection() {
        int[] steps = new int[4];
        for (int i = 0; i < 400; i++) {
            world.getCell(10, 10).setType(CellType.DIRT);
            AnimalManager alone = new AnimalManager();
            Rabbit rabbit = new Rabbit(10, 10);
            alone.addAnimal(rabbit);
            rabbit.live(world, alone, random);
            steps[rabbit.getDirection().ordinal()]++;
        }
        for (int count : steps) {
            assertTrue(count > 60, "one direction was only chosen " + count + " times");
        }
    }
}
