package DuckCompany.Animals;

public enum Direction {
    DOWN,
    UP,
    LEFT,
    RIGHT;

    static Direction between(Position from, Position to) {
        int dx = to.x() - from.x();
        int dy = to.y() - from.y();

        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx < 0 ? LEFT : RIGHT;
        }
        return dy < 0 ? UP : DOWN;
    }
}
