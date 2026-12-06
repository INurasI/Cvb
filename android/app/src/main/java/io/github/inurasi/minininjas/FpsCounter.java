package io.github.inurasi.minininjas;

import java.util.ArrayDeque;

/**
 * Sliding-window FPS measurement from frame timestamps (nanoseconds, monotonic clock).
 *
 * <p>The native runtime will report one timestamp per presented frame; this class turns them
 * into the number shown by the FPS counter. Pure Java so it is unit-tested on the JVM.
 */
public final class FpsCounter {

    private final long windowNanos;
    private final ArrayDeque<Long> frames = new ArrayDeque<>();

    public FpsCounter(long windowNanos) {
        if (windowNanos <= 0) {
            throw new IllegalArgumentException("window must be positive");
        }
        this.windowNanos = windowNanos;
    }

    /** Default window of one second. */
    public FpsCounter() {
        this(1_000_000_000L);
    }

    /** Records a presented frame at {@code nowNanos}. Timestamps must not decrease. */
    public void onFrame(long nowNanos) {
        frames.addLast(nowNanos);
        while (!frames.isEmpty() && nowNanos - frames.peekFirst() > windowNanos) {
            frames.pollFirst();
        }
    }

    /**
     * Frames per second over the window ending at {@code nowNanos}.
     * Returns 0 until two frames are inside the window.
     */
    public double fps(long nowNanos) {
        while (!frames.isEmpty() && nowNanos - frames.peekFirst() > windowNanos) {
            frames.pollFirst();
        }
        if (frames.size() < 2) {
            return 0.0;
        }
        long span = frames.peekLast() - frames.peekFirst();
        if (span <= 0) {
            return 0.0;
        }
        return (frames.size() - 1) * 1_000_000_000.0 / span;
    }

    public void reset() {
        frames.clear();
    }
}
