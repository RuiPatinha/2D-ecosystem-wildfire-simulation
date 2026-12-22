package DuckCompany.Simulation;

/** Remembers how many rabbits and foxes there were in the last ticks. */
public class PopulationHistory {

    public static final int CAPACITY = 620;

    private final int[] rabbits = new int[CAPACITY];
    private final int[] foxes = new int[CAPACITY];
    private int recorded; // how many ticks were ever recorded; older ones are overwritten

    void record(int rabbitCount, int foxCount) {
        rabbits[recorded % CAPACITY] = rabbitCount;
        foxes[recorded % CAPACITY] = foxCount;
        recorded++;
    }

    /** The tick of the latest numbers. The first one is 0. */
    public int getLatestTick() {
        return recorded - 1;
    }

    public int size() {
        return Math.min(recorded, CAPACITY);
    }

    /** @param ticksAgo 0 for the latest numbers */
    public int getRabbits(int ticksAgo) {
        return rabbits[indexOf(ticksAgo)];
    }

    /** @param ticksAgo 0 for the latest numbers */
    public int getFoxes(int ticksAgo) {
        return foxes[indexOf(ticksAgo)];
    }

    private int indexOf(int ticksAgo) {
        if (ticksAgo < 0 || ticksAgo >= size()) {
            throw new IndexOutOfBoundsException("Nothing recorded " + ticksAgo + " ticks ago");
        }
        return (recorded - 1 - ticksAgo) % CAPACITY;
    }
}
