package io.github.inurasi.minininjas;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FpsCounterTest {

    private static final long SECOND = 1_000_000_000L;

    @Test
    public void steadySixtyHertzReadsAboutSixty() {
        FpsCounter c = new FpsCounter();
        long t = 0;
        for (int i = 0; i < 120; i++) {
            c.onFrame(t);
            t += 16_666_667L;
        }
        assertEquals(60.0, c.fps(t - 16_666_667L), 0.1);
    }

    @Test
    public void thirtyHertzReadsAboutThirty() {
        FpsCounter c = new FpsCounter();
        long t = 0;
        for (int i = 0; i < 60; i++) {
            c.onFrame(t);
            t += 33_333_333L;
        }
        assertEquals(30.0, c.fps(t - 33_333_333L), 0.1);
    }

    @Test
    public void fewerThanTwoFramesReadZero() {
        FpsCounter c = new FpsCounter();
        assertEquals(0.0, c.fps(0), 0.0);
        c.onFrame(0);
        assertEquals(0.0, c.fps(0), 0.0);
    }

    @Test
    public void oldFramesLeaveTheWindow() {
        FpsCounter c = new FpsCounter();
        c.onFrame(0);
        c.onFrame(SECOND / 2);
        assertEquals(2.0, c.fps(SECOND / 2), 0.01);
        // Both frames are older than one second now.
        assertEquals(0.0, c.fps(3 * SECOND), 0.0);
    }

    @Test
    public void resetClearsHistory() {
        FpsCounter c = new FpsCounter();
        c.onFrame(0);
        c.onFrame(SECOND / 10);
        c.reset();
        assertEquals(0.0, c.fps(SECOND / 10), 0.0);
    }
}
