package DuckCompany.Ui;

import DuckCompany.Animals.Animal;
import DuckCompany.Animals.AnimalType;
import DuckCompany.Animals.Position;
import DuckCompany.Simulation.Simulation;
import DuckCompany.World.Cell;
import DuckCompany.World.CellType;
import DuckCompany.World.World;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public class GridRenderer extends Canvas {

    static final int CELL_SIZE = 20;
    private static final int TREE_SIZE = 64;
    private static final long NANOS_PER_FRAME = 120_000_000;

    private static final Color[] GRASS = {Color.web("#6AAB4A"), Color.web("#66A647"), Color.web("#6FB04E")};
    private static final Color DIRT = Color.web("#A98A5B");
    private static final Color FOREST_FLOOR = Color.web("#4F8A3C");
    private static final Color ASH = Color.web("#3B3733");
    private static final Color ROCK = Color.web("#7C8790");
    private static final Color ROCK_LIGHT = Color.web("#A3ADB5");
    private static final Color ROCK_DARK = Color.web("#58626A");
    private static final Color FLAME_OUTER = Color.web("#E8471C");
    private static final Color FLAME_MIDDLE = Color.web("#FF9A1F");
    private static final Color FLAME_INNER = Color.web("#FFE46B");

    private final Image tree = SpriteSheet.loadImage("Assets_separately/Trees/Tree3.png");
    private final Image burnedTree = SpriteSheet.loadImage("Assets_separately/Trees/Burned_tree3.png");

    private final SpriteSheet rabbitIdle = SpriteSheet.load("Hare/Hare_Idle.png");
    private final SpriteSheet rabbitWalk = SpriteSheet.load("Hare/Hare_Walk.png");
    private final SpriteSheet rabbitRun = SpriteSheet.load("Hare/Hare_Run.png");
    private final SpriteSheet foxIdle = SpriteSheet.load("Fox/Fox_Idle.png");
    private final SpriteSheet foxWalk = SpriteSheet.load("Fox/Fox_walk.png");
    private final SpriteSheet foxRun = SpriteSheet.loadRightFirst("Fox/Fox_Run.png");

    private final Simulation simulation;

    public GridRenderer(Simulation simulation) {
        this.simulation = simulation;
        setWidth(simulation.getWorld().getColumns() * CELL_SIZE);
        setHeight(simulation.getWorld().getRows() * CELL_SIZE);
        getGraphicsContext2D().setImageSmoothing(false); // keeps pixel art sharp

        setOnMouseClicked(event -> simulation.startFire(
                (int) (event.getX() / CELL_SIZE), (int) (event.getY() / CELL_SIZE)));
    }

    /** @param progress how far we are into the current tick, from 0 to 1 */
    public void draw(double progress) {
        GraphicsContext gc = getGraphicsContext2D();
        World world = simulation.getWorld();
        long frame = System.nanoTime() / NANOS_PER_FRAME;

        for (int x = 0; x < world.getColumns(); x++) {
            for (int y = 0; y < world.getRows(); y++) {
                drawGround(gc, world.getCell(x, y));
            }
        }

        // From top to bottom, so whatever is lower on the screen is in front
        List<List<Animal>> animalsByRow = groupByRow(world.getRows(), progress);
        for (int y = 0; y < world.getRows(); y++) {
            for (int x = 0; x < world.getColumns(); x++) {
                drawPlantsAndFire(gc, world.getCell(x, y), frame);
            }
            for (Animal animal : animalsByRow.get(y)) {
                drawAnimal(gc, animal, progress, frame);
            }
        }
    }

    private List<List<Animal>> groupByRow(int rows, double progress) {
        List<List<Animal>> byRow = new ArrayList<>();
        for (int y = 0; y < rows; y++) {
            byRow.add(new ArrayList<>());
        }
        for (Animal animal : simulation.getAnimals().getAnimals()) {
            double y = between(animal.getPreviousPosition().y(), animal.getPosition().y(), progress);
            byRow.get((int) Math.round(y)).add(animal);
        }
        return byRow;
    }

    private void drawGround(GraphicsContext gc, Cell cell) {
        double x = cell.getColumn() * CELL_SIZE;
        double y = cell.getRow() * CELL_SIZE;

        gc.setFill(getGroundColor(cell));
        gc.fillRect(x, y, CELL_SIZE, CELL_SIZE);

        if (cell.getType() == CellType.IMPASSABLE) {
            gc.setFill(ROCK_DARK);
            gc.fillRoundRect(x + 1, y + 4, 18, 15, 9, 9);
            gc.setFill(ROCK);
            gc.fillRoundRect(x + 1, y + 2, 18, 14, 9, 9);
            gc.setFill(ROCK_LIGHT);
            gc.fillRoundRect(x + 4, y + 4, 8, 4, 4, 4);
        }
    }

    private Color getGroundColor(Cell cell) {
        return switch (cell.getType()) {
            case GRASS, IMPASSABLE -> GRASS[variety(cell, GRASS.length)];
            case TREE -> FOREST_FLOOR;
            case DIRT -> DIRT;
            case WEAK_FIRE, MEDIUM_FIRE, STRONG_FIRE, BURNED -> ASH;
        };
    }

    private void drawPlantsAndFire(GraphicsContext gc, Cell cell, long frame) {
        if (cell.getType() == CellType.TREE) {
            drawTree(gc, tree, 51, cell);
        } else if (cell.isForest()) {
            drawTree(gc, burnedTree, 51, cell);
        }

        switch (cell.getType()) {
            case STRONG_FIRE -> drawFlame(gc, cell, 26, frame);
            case MEDIUM_FIRE -> drawFlame(gc, cell, 18, frame);
            case WEAK_FIRE -> drawFlame(gc, cell, 10, frame);
            default -> { }
        }
    }

    // trunkBottom: how far down the picture the trunk ends, so the tree stands on its cell
    private void drawTree(GraphicsContext gc, Image image, int trunkBottom, Cell cell) {
        double x = cell.getColumn() * CELL_SIZE + CELL_SIZE / 2.0 - TREE_SIZE / 2.0;
        double y = (cell.getRow() + 1) * CELL_SIZE - trunkBottom;
        gc.drawImage(image, x, y);
    }

    private void drawFlame(GraphicsContext gc, Cell cell, double height, long frame) {
        double centerX = (cell.getColumn() + 0.5) * CELL_SIZE;
        double bottom = (cell.getRow() + 1) * CELL_SIZE - 1;
        boolean leansLeft = (frame + variety(cell, 7)) % 2 == 0;
        double flicker = (frame + variety(cell, 5)) % 3;

        fillFlame(gc, FLAME_OUTER, centerX, bottom, 16, height + flicker, leansLeft);
        fillFlame(gc, FLAME_MIDDLE, centerX, bottom, 11, height * 0.65 + flicker, !leansLeft);
        fillFlame(gc, FLAME_INNER, centerX, bottom, 6, height * 0.35, leansLeft);
    }

    private void fillFlame(GraphicsContext gc, Color color, double centerX, double bottom,
                           double width, double height, boolean leansLeft) {
        double tip = centerX + (leansLeft ? -2 : 2);
        gc.setFill(color);
        gc.beginPath();
        gc.moveTo(tip, bottom - height);
        gc.quadraticCurveTo(centerX + width, bottom - height * 0.3, centerX, bottom);
        gc.quadraticCurveTo(centerX - width, bottom - height * 0.3, tip, bottom - height);
        gc.fill();
    }

    private void drawAnimal(GraphicsContext gc, Animal animal, double progress, long frame) {
        Position from = animal.getPreviousPosition();
        Position to = animal.getPosition();
        double x = (between(from.x(), to.x(), progress) + 0.5) * CELL_SIZE - SpriteSheet.FRAME_SIZE / 2.0;
        double y = (between(from.y(), to.y(), progress) + 1) * CELL_SIZE - SpriteSheet.FRAME_SIZE + 4;

        getSheet(animal).draw(gc, animal.getDirection(), frame, Math.round(x), Math.round(y));
    }

    private SpriteSheet getSheet(Animal animal) {
        boolean rabbit = animal.getType() == AnimalType.RABBIT;
        if (!animal.isMoving()) {
            return rabbit ? rabbitIdle : foxIdle;
        }
        if (animal.isRunning()) {
            return rabbit ? rabbitRun : foxRun;
        }
        return rabbit ? rabbitWalk : foxWalk;
    }

    private static double between(double from, double to, double progress) {
        return from + (to - from) * progress;
    }

    // Always the same number for the same cell, but it looks random over the map
    private static int variety(Cell cell, int options) {
        return Math.floorMod(cell.getColumn() * 7919 ^ cell.getRow() * 104729, options);
    }
}
