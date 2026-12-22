package DuckCompany.Environment;

/** Hard times that come at random and make life more difficult for a while. */
public enum Event {

    NONE("None", 0),
    DROUGHT("Drought", 80),            // grass grows back slowly and burns easily
    HARSH_WINTER("Harsh winter", 50),  // animals need more energy
    DISEASE("Rabbit disease", 40);     // some rabbits die

    private final String label;
    private final int ticks;

    Event(String label, int ticks) {
        this.label = label;
        this.ticks = ticks;
    }

    public String getLabel() {
        return label;
    }

    int getTicks() {
        return ticks;
    }
}
