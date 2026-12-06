package io.github.inurasi.minininjas;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CpuInfoTest {

    @Test
    public void fastestClusterComesFirstWhateverTheCoreOrder() {
        assertEquals("2 × 2.20 GHz + 2 × 1.80 GHz",
                CpuInfo.summarize(new int[] {1800000, 2200000, 1800000, 2200000}));
        assertEquals("2 × 2.20 GHz + 2 × 1.80 GHz",
                CpuInfo.summarize(new int[] {2200000, 2200000, 1800000, 1800000}));
    }

    @Test
    public void unknownFrequenciesAreCountedSeparately() {
        assertEquals("1 × 1.80 GHz + 1 × unknown", CpuInfo.summarize(new int[] {1800000, 0}));
        assertEquals("2 × unknown", CpuInfo.summarize(new int[] {0, 0}));
    }

    @Test
    public void emptyInputIsUnknown() {
        assertEquals("unknown", CpuInfo.summarize(null));
        assertEquals("unknown", CpuInfo.summarize(new int[0]));
    }
}
