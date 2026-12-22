package DuckCompany.Environment;

/** The direction the wind blows towards. */
public enum Wind {

    NORTH,
    EAST,
    SOUTH,
    WEST,
    NONE;

    public Wind opposite() {
        return switch (this) {
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case EAST -> WEST;
            case WEST -> EAST;
            case NONE -> NONE;
        };
    }

    /** People name the wind after where it comes from: a west wind blows towards the east. */
    public String describe() {
        return switch (this) {
            case NORTH -> "from the south";
            case SOUTH -> "from the north";
            case EAST -> "from the west";
            case WEST -> "from the east";
            case NONE -> "none";
        };
    }

    public Wind next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
