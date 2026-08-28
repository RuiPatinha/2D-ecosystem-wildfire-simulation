package DuckCompany.Simulation;

import javafx.animation.AnimationTimer;


    public class SimulationClock extends AnimationTimer {
        private long LastUpdate = 0;
        private long intervalNanoseconds; // speed of the game in nanoseconds
        private Runnable onTick;

        public SimulationClock(int ticksPerSecond, Runnable onTick) {
            this.intervalNanoseconds = 1_000_000_000L / ticksPerSecond;
            this.onTick = onTick;
        }

        @Override
        public void handle(long now) {
            if (now - LastUpdate >= intervalNanoseconds) {
                onTick.run(); //executes the logic of the world update
                LastUpdate = now;
            }
        }
    }