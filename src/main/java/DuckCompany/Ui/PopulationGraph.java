package DuckCompany.Ui;

import DuckCompany.Simulation.PopulationHistory;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.function.IntUnaryOperator;

/**
 * Rabbits above and foxes below, over the same time. Each has its own scale, because there are
 * many more rabbits. The lines grow from the left, and scroll once they reach the right side.
 * Move the mouse over it to read the numbers of a moment in the past.
 */
class PopulationGraph extends Canvas {

    private static final double WIDTH = 380;
    private static final double HEIGHT = 250;
    private static final double LEFT = 44;
    private static final double RIGHT = WIDTH - 14;
    private static final double PLOT_HEIGHT = 72;

    private static final int TICKS_SHOWN = 600;
    private static final int TICKS_AVERAGED = 12; // makes the line smooth; the written numbers are exact
    private static final double SCALE_SPEED = 0.08; // how fast the scale follows, for each drawn frame

    private static final Color PANEL = Color.web("#1F2A1C", 0.92);
    private static final Color TEXT = Color.web("#FFFFFF");
    private static final Color QUIET_TEXT = Color.web("#C9D6C2");
    private static final Color GRID = Color.web("#FFFFFF", 0.18);

    private static final Font TITLE_FONT = Font.font("System", FontWeight.BOLD, 13);
    private static final Font SMALL_FONT = Font.font("System", 11);

    private final Plot rabbits = new Plot("Rabbits", Color.web("#3987E5"), 32);
    private final Plot foxes = new Plot("Foxes", Color.web("#D95926"), 140);

    private PopulationHistory history;
    private double firstTick; // at the left side
    private double lastTick;  // where the lines end; it moves smoothly from one tick to the next
    private double mouseX = -1; // below 0 when the mouse is somewhere else

    PopulationGraph() {
        super(WIDTH, HEIGHT);
        setOnMouseMoved(event -> mouseX = event.getX());
        setOnMouseExited(event -> mouseX = -1);
    }

    /** @param progress how far we are into the current tick, from 0 to 1 */
    void draw(PopulationHistory history, double progress) {
        this.history = history;
        lastTick = Math.max(0, history.getLatestTick() - 1 + progress);
        firstTick = Math.max(0, lastTick - TICKS_SHOWN);

        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, WIDTH, HEIGHT);
        gc.setFill(PANEL);
        gc.fillRoundRect(0, 0, WIDTH, HEIGHT, 12, 12);

        double mouseTick = firstTick + (mouseX - LEFT) / (RIGHT - LEFT) * TICKS_SHOWN;
        boolean reading = mouseX >= LEFT && mouseX <= RIGHT && mouseTick <= lastTick;
        double selected = reading ? mouseTick : lastTick;

        rabbits.draw(gc, history::getRabbits, selected, reading);
        foxes.draw(gc, history::getFoxes, selected, reading);
        drawTimeLabels(gc, selected, reading);
    }

    private void drawTimeLabels(GraphicsContext gc, double selected, boolean reading) {
        double y = HEIGHT - 16;
        double x = getX(selected);

        if (reading) {
            drawText(gc, getTicksAgo(selected) + " ticks ago",
                    Math.clamp(x, LEFT + 35, RIGHT - 35), y, TextAlignment.CENTER);
            return;
        }
        drawText(gc, "now", Math.clamp(x, LEFT + 12, RIGHT - 12), y, TextAlignment.CENTER);
        if (x > LEFT + 110) {
            drawText(gc, firstTick > 0 ? TICKS_SHOWN + " ticks ago" : "start", LEFT, y, TextAlignment.LEFT);
        }
    }

    private int getTicksAgo(double tick) {
        return (int) Math.round(history.getLatestTick() - tick);
    }

    private double getX(double tick) {
        return LEFT + (tick - firstTick) / TICKS_SHOWN * (RIGHT - LEFT);
    }

    private static void drawText(GraphicsContext gc, String text, double x, double y, TextAlignment alignment) {
        gc.setFill(QUIET_TEXT);
        gc.setFont(SMALL_FONT);
        gc.setTextBaseline(VPos.CENTER);
        gc.setTextAlign(alignment);
        gc.fillText(text, x, y);
    }

    // 10, 20, 50, 100, 200, 500... so the scale is easy to read and doesn't change all the time
    private static int roundUp(int number) {
        int[] steps = {10, 20, 50};
        for (int size = 1; ; size *= 10) {
            for (int step : steps) {
                if (number <= step * size) {
                    return step * size;
                }
            }
        }
    }

    private class Plot {

        private final String name;
        private final Color color;
        private final double top;
        private final double bottom;

        private double scale; // the number at the top line
        private IntUnaryOperator countTicksAgo;

        Plot(String name, Color color, double top) {
            this.name = name;
            this.color = color;
            this.top = top;
            this.bottom = top + PLOT_HEIGHT;
        }

        void draw(GraphicsContext gc, IntUnaryOperator countTicksAgo, double selected, boolean reading) {
            this.countTicksAgo = countTicksAgo;
            followScale();

            int count = countTicksAgo.applyAsInt(reading ? getTicksAgo(selected) : 0);
            drawFrame(gc, name + ": " + count);
            drawLine(gc);

            double x = getX(selected);
            if (reading) {
                gc.setStroke(QUIET_TEXT);
                gc.setLineWidth(1);
                gc.strokeLine(x, top, x, bottom);
            }
            gc.setFill(color);
            gc.fillOval(x - 4, getY(selected) - 4, 8, 8);
        }

        private void followScale() {
            int highest = 0;
            for (int i = 0; i < history.size(); i++) {
                highest = Math.max(highest, countTicksAgo.applyAsInt(i));
            }
            int target = roundUp(highest);
            scale = scale == 0 ? target : scale + (target - scale) * SCALE_SPEED;
        }

        private void drawFrame(GraphicsContext gc, String title) {
            gc.setFill(color);
            gc.fillRoundRect(LEFT, top - 17, 10, 10, 3, 3);
            gc.setFill(TEXT);
            gc.setFont(TITLE_FONT);
            gc.setTextBaseline(VPos.CENTER);
            gc.setTextAlign(TextAlignment.LEFT);
            gc.fillText(title, LEFT + 16, top - 12);

            gc.setStroke(GRID);
            gc.setLineWidth(1);
            gc.strokeLine(LEFT, top + 0.5, RIGHT, top + 0.5);
            gc.strokeLine(LEFT, bottom + 0.5, RIGHT, bottom + 0.5);
            drawText(gc, String.valueOf(Math.round(scale)), LEFT - 8, top, TextAlignment.RIGHT);
            drawText(gc, "0", LEFT - 8, bottom, TextAlignment.RIGHT);
        }

        private void drawLine(GraphicsContext gc) {
            gc.setStroke(color);
            gc.setLineWidth(2);
            gc.beginPath();
            gc.moveTo(LEFT, getY(firstTick));
            for (int tick = (int) firstTick + 1; tick < lastTick; tick++) {
                gc.lineTo(getX(tick), getY(tick));
            }
            gc.lineTo(getX(lastTick), getY(lastTick));
            gc.stroke();
        }

        private double getY(double tick) {
            int before = (int) tick;
            double count = getAverage(before);
            if (tick > before) {
                count += (getAverage(before + 1) - count) * (tick - before);
            }
            return Math.max(top, bottom - count / scale * PLOT_HEIGHT);
        }

        // Of this tick and the ones before it, so the line never changes afterwards
        private double getAverage(int tick) {
            int first = Math.max(0, tick - TICKS_AVERAGED + 1);
            double sum = 0;
            for (int i = first; i <= tick; i++) {
                sum += countTicksAgo.applyAsInt(history.getLatestTick() - i);
            }
            return sum / (tick - first + 1);
        }
    }
}
