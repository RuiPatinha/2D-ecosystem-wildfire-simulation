package DuckCompany.Animals;

public record Position(int x, int y) {

    public int distanceTo(Position other) {
        return Math.max(Math.abs(x - other.x), Math.abs(y - other.y));
    }

    // Tells apart straight and diagonal steps, which distanceTo counts as equal
    int squaredDistanceTo(Position other) {
        int dx = x - other.x;
        int dy = y - other.y;
        return dx * dx + dy * dy;
    }
}
