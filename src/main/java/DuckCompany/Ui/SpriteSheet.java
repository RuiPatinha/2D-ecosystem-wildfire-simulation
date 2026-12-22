package DuckCompany.Ui;

import DuckCompany.Animals.Direction;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.io.InputStream;
import java.util.List;

/** An animation picture: one row for each direction, one column for each frame. */
class SpriteSheet {

    static final int FRAME_SIZE = 32;
    private static final List<Direction> ROWS =
            List.of(Direction.DOWN, Direction.UP, Direction.LEFT, Direction.RIGHT);
    private static final List<Direction> ROWS_RIGHT_FIRST =
            List.of(Direction.DOWN, Direction.UP, Direction.RIGHT, Direction.LEFT);

    private final Image image;
    private final List<Direction> rows;
    private final int frames;

    private SpriteSheet(String file, List<Direction> rows) {
        this.image = loadImage("Without_shadow/" + file);
        this.rows = rows;
        this.frames = (int) image.getWidth() / FRAME_SIZE;
    }

    static SpriteSheet load(String file) {
        return new SpriteSheet(file, ROWS);
    }

    /** Some sheets have the left and right rows the other way around. */
    static SpriteSheet loadRightFirst(String file) {
        return new SpriteSheet(file, ROWS_RIGHT_FIRST);
    }

    static Image loadImage(String file) {
        InputStream stream = SpriteSheet.class.getResourceAsStream("/DuckCompany/Resources/PNG/" + file);
        if (stream == null) {
            throw new IllegalStateException("Picture not found: " + file);
        }
        return new Image(stream);
    }

    void draw(GraphicsContext gc, Direction direction, long frame, double x, double y) {
        double sourceX = (frame % frames) * FRAME_SIZE;
        double sourceY = rows.indexOf(direction) * FRAME_SIZE;
        gc.drawImage(image, sourceX, sourceY, FRAME_SIZE, FRAME_SIZE, x, y, FRAME_SIZE, FRAME_SIZE);
    }
}
