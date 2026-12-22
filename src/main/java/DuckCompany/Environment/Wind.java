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

    public Wind next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
