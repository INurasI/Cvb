package io.github.inurasi.minininjas;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import java.util.TreeMap;

/**
 * CPU description for the device card. Reads every core's maximum frequency from sysfs so that
 * big.LITTLE / DynamIQ layouts (Adreno, Mali and Helio SoCs) are shown with their clusters.
 */
public final class CpuInfo {

    private CpuInfo() {
    }

    /**
     * Reads {@code cpuinfo_max_freq} for cores 0..n-1. Missing or unreadable values are reported as 0.
     */
    public static int[] readMaxFrequenciesKhz(int cores) {
        int[] out = new int[Math.max(0, cores)];
        for (int i = 0; i < out.length; i++) {
            out[i] = readKhz(new File("/sys/devices/system/cpu/cpu" + i + "/cpufreq/cpuinfo_max_freq"));
        }
        return out;
    }

    private static int readKhz(File f) {
        try {
            String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim();
            return Integer.parseInt(s);
        } catch (IOException | RuntimeException e) {
            return 0;
        }
    }

    /**
     * Groups cores by maximum frequency, fastest first.
     * Example: {2200000, 2200000, 1800000, 1800000} → "2 × 2.20 GHz + 2 × 1.80 GHz".
     * Cores with unknown frequency are reported separately.
     */
    public static String summarize(int[] maxKhzPerCore) {
        if (maxKhzPerCore == null || maxKhzPerCore.length == 0) {
            return "unknown";
        }
        TreeMap<Integer, Integer> groups = new TreeMap<>((a, b) -> Integer.compare(b, a));
        int unknown = 0;
        for (int khz : maxKhzPerCore) {
            if (khz > 0) {
                groups.merge(khz, 1, Integer::sum);
            } else {
                unknown++;
            }
        }
        StringBuilder b = new StringBuilder();
        for (java.util.Map.Entry<Integer, Integer> e : groups.entrySet()) {
            if (b.length() > 0) {
                b.append(" + ");
            }
            b.append(e.getValue()).append(" × ").append(formatGhz(e.getKey()));
        }
        if (unknown > 0) {
            if (b.length() > 0) {
                b.append(" + ");
            }
            b.append(unknown).append(" × unknown");
        }
        return b.toString();
    }

    static String formatGhz(int khz) {
        return String.format(Locale.ROOT, "%.2f GHz", khz / 1_000_000.0);
    }
}
