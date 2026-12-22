package DuckCompany.Simulation;

import DuckCompany.Environment.Wind;

import java.util.Random;

/** What a new world starts with. */
public record Settings(int rabbits, int foxes, Wind wind) {

    public static final int MIN_RABBITS = 10;
    public static final int MAX_RABBITS = 600;
    public static final int MIN_FOXES = 0;
    public static final int MAX_FOXES = 150;

    private static final int CELLS_PER_RABBIT = 25;
    private static final int CELLS_PER_FOX = 90;

    public Settings {
        if (rabbits < 0 || foxes < 0) {
            throw new IllegalArgumentException("There can't be fewer than 0 animals");
        }
    }

    /** A balanced start for a map of this size. */
    public static Settings balanced(int columns, int rows) {
        int cells = columns * rows;
        return new Settings(cells / CELLS_PER_RABBIT, cells / CELLS_PER_FOX, Wind.EAST);
    }

    public static Settings random(Random random) {
        Wind[] winds = Wind.values();
        return new Settings(
                random.nextInt(MIN_RABBITS, MAX_RABBITS + 1),
                random.nextInt(MIN_FOXES, MAX_FOXES + 1),
                winds[random.nextInt(winds.length)]);
    }
}
