package DuckCompany.Simulation;

import javafx.animation.AnimationTimer;

import java.util.function.DoubleConsumer;

/** Runs the simulation at its own speed and draws in between, so movement looks smooth. */
public class SimulationClock extends AnimationTimer {

    private static final int MIN_SPEED = 1;
    private static final int MAX_SPEED = 16;

    private final Runnable onTick;
    private final DoubleConsumer onFrame; // receives how far we are into the current tick, from 0 to 1

    private int ticksPerSecond;
    private boolean paused;
    private long lastFrame;
    private double progress;

    public SimulationClock(int ticksPerSecond, Runnable onTick, DoubleConsumer onFrame) {
        this.ticksPerSecond = ticksPerSecond;
        this.onTick = onTick;
        this.onFrame = onFrame;
    }

    @Override
    public void handle(long now) {
        double seconds = lastFrame == 0 ? 0 : (now - lastFrame) / 1_000_000_000.0;
        lastFrame = now;

        if (!paused) {
            progress += seconds * ticksPerSecond;
            if (progress >= 1) {
                onTick.run();
                progress %= 1; // after a long pause, continue instead of catching up
            }
        }
        onFrame.accept(progress);
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public boolean isPaused() {
        return paused;
    }

    public void faster() {
        ticksPerSecond = Math.min(MAX_SPEED, ticksPerSecond * 2);
    }

    public void slower() {
        ticksPerSecond = Math.max(MIN_SPEED, ticksPerSecond / 2);
    }

    public int getTicksPerSecond() {
        return ticksPerSecond;
    }
}
