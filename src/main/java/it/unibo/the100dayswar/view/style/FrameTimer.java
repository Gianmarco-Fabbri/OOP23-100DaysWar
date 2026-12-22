package it.unibo.the100dayswar.view.style;

import java.util.function.BooleanSupplier;

import javax.swing.Timer;

/**
 * Class that repeats the frames of an animation and stops by itself when it is over.
 */
public class FrameTimer {
    private static final int PERIOD = 16;

    private final Timer timer;

    /**
     * Constructor of the timer.
     *
     * @param frame what to do at each frame, it returns true if the animation goes on
     */
    public FrameTimer(final BooleanSupplier frame) {
        this.timer = new Timer(PERIOD, null);
        this.timer.addActionListener(event -> {
            if (!frame.getAsBoolean()) {
                this.timer.stop();
            }
        });
    }

    /**
     * Starts the animation, if it is not already running.
     */
    public void start() {
        if (!this.timer.isRunning()) {
            this.timer.start();
        }
    }
}
