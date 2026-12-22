package DuckCompany.Animals;

import DuckCompany.World.World;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Knows where every animal is. There is never more than one animal in a cell. */
public class AnimalManager {

    private final Map<Position, Animal> animals = new LinkedHashMap<>();

    public void addAnimal(Animal animal) {
        if (animals.putIfAbsent(animal.getPosition(), animal) != null) {
            throw new IllegalArgumentException("There is already an animal at " + animal.getPosition());
        }
    }

    public void removeAnimal(Animal animal) {
        animals.remove(animal.getPosition(), animal);
    }

    public Collection<Animal> getAnimals() {
        return Collections.unmodifiableCollection(animals.values());
    }

    public Animal getAt(Position position) {
        return animals.get(position);
    }

    public boolean isAt(Position position, AnimalType type) {
        Animal animal = animals.get(position);
        return animal != null && animal.getType() == type;
    }

    public int count(AnimalType type) {
        return (int) animals.values().stream().filter(a -> a.getType() == type).count();
    }

    void move(Animal animal, Position next) {
        removeAnimal(animal);
        animal.moveTo(next);
        addAnimal(animal);
    }

    public void update(World world, Random random) {
        animals.values().removeIf(a ->
                world.getCell(a.getPosition().x(), a.getPosition().y()).isBurning());

        for (Animal animal : List.copyOf(animals.values())) {
            if (animals.get(animal.getPosition()) != animal) {
                continue; // eaten earlier in this tick
            }
            animal.live(world, this, random);
            if (animal.isDead()) {
                removeAnimal(animal);
            }
        }
    }
}
