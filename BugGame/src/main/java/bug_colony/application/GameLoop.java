package bug_colony.application;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.LockSupport;

import bug_colony.simulation.Simulation;

/**
 * Runs the simulation at a fixed timestep on a dedicated thread.
 *
 * The simulation thread is the sole owner of mutable simulation state while
 * running. Rendering and input must communicate with it through snapshots
 * and queued actions when those features are introduced.
 */
public final class GameLoop implements Runnable {

    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    private static final int DEFAULT_MAX_CATCH_UP_STEPS = 5;

    private final Simulation simulation;
    private final double fixedDeltaTime;
    private final int maxCatchUpSteps;

    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean paused = new AtomicBoolean(false);

    private volatile double speedMultiplier = 1.0;
    private volatile String failureMessage;
    private Thread thread;

    public GameLoop(Simulation simulation, double ticksPerSecond) {
        this(simulation, ticksPerSecond, DEFAULT_MAX_CATCH_UP_STEPS);
    }

    public GameLoop(
            Simulation simulation,
            double ticksPerSecond,
            int maxCatchUpSteps
    ) {
        this.simulation = Objects.requireNonNull(simulation);

        if (!Double.isFinite(ticksPerSecond) || ticksPerSecond <= 0) {
            throw new IllegalArgumentException(
                    "Ticks per second must be a positive finite number."
            );
        }
        if (maxCatchUpSteps < 1) {
            throw new IllegalArgumentException(
                    "Maximum catch-up steps must be at least one."
            );
        }

        this.fixedDeltaTime = 1.0 / ticksPerSecond;
        this.maxCatchUpSteps = maxCatchUpSteps;
    }

    public synchronized void start() {
        if (running.get()) {
            return;
        }

        running.set(true);
        thread = new Thread(this, "simulation-thread");
        thread.setDaemon(false);
        thread.start();
    }

    public void stop() {
        running.set(false);

        Thread currentThread;
        synchronized (this) {
            currentThread = thread;
        }

        if (currentThread != null && currentThread != Thread.currentThread()) {
            currentThread.interrupt();
            try {
                currentThread.join(2_000);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void run() {
        long previousTime = System.nanoTime();
        double accumulator = 0.0;

        try {
            while (running.get()) {
                long currentTime = System.nanoTime();
                double elapsedSeconds =
                        (currentTime - previousTime) / (double) NANOS_PER_SECOND;
                previousTime = currentTime;

                // Avoid a huge catch-up after a debugger pause or system suspension.
                elapsedSeconds = Math.min(elapsedSeconds, 0.25);

                if (paused.get()) {
                    accumulator = 0.0;
                    LockSupport.parkNanos(2_000_000L);
                    continue;
                }

                accumulator += elapsedSeconds * speedMultiplier;

                int steps = 0;
                while (accumulator >= fixedDeltaTime
                        && steps < maxCatchUpSteps
                        && running.get()
                        && !paused.get()) {

                    simulation.update(fixedDeltaTime);
                    accumulator -= fixedDeltaTime;
                    steps++;
                }

                // If the simulation cannot keep up, discard excess accumulated
                // time instead of entering an unbounded catch-up spiral.
                if (steps == maxCatchUpSteps && accumulator >= fixedDeltaTime) {
                    accumulator = 0.0;
                }

                LockSupport.parkNanos(1_000_000L);
            }
        } catch (RuntimeException exception) {
            failureMessage = exception.getClass().getSimpleName() + ": "
                    + (exception.getMessage() == null ? "No error message" : exception.getMessage());
            exception.printStackTrace(System.err);
            running.set(false);
        }
    }

    public void setPaused(boolean paused) {
        this.paused.set(paused);
    }

    public boolean isPaused() {
        return paused.get();
    }

    public void setSpeedMultiplier(double multiplier) {
        if (!Double.isFinite(multiplier) || multiplier <= 0.0) {
            throw new IllegalArgumentException(
                    "Speed multiplier must be a positive finite number."
            );
        }
        speedMultiplier = multiplier;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public boolean isRunning() {
        return running.get();
    }

    /** Returns the reason the loop stopped unexpectedly, or null if none. */
    public String getFailureMessage() {
        return failureMessage;
    }

    public double getFixedDeltaTime() {
        return fixedDeltaTime;
    }
}
