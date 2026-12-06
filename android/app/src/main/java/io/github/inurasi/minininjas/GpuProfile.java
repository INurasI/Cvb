package io.github.inurasi.minininjas;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Identifies the GPU family, the SoC brand and a rough performance tier from the strings
 * that Android reports (GLES vendor/renderer, Build.SOC_MODEL, Build.HARDWARE).
 *
 * <p>Pure Java with no Android imports, so it runs in JVM unit tests. Adapted from the
 * approach of MarathonRecomp-Android {@code DeviceHardwareProfile.java} (GPLv3).
 *
 * <p>The tier is a recommendation input only. It is not a measured FPS result.
 */
public final class GpuProfile {

    public enum GpuFamily { ADRENO, MALI, POWERVR, UNKNOWN }

    /** SoC brand. Helio is MediaTek's brand; its GPU is usually Mali or PowerVR. */
    public enum SocBrand { QUALCOMM, MEDIATEK_HELIO, SAMSUNG_EXYNOS, UNKNOWN }

    public enum Tier { HIGH, MID, LOW }

    private static final Pattern ADRENO_NUMBER = Pattern.compile("adreno\\D*(\\d{3})");
    private static final Pattern MALI_NUMBER = Pattern.compile("(?:mali|immortalis)-g(\\d{2,3})");
    private static final Pattern MEDIATEK_MODEL = Pattern.compile("\\bmt\\d{4}[a-z]?\\b");
    private static final Pattern QUALCOMM_MODEL = Pattern.compile("\\bsm\\d{4}\\b");
    private static final Pattern EXYNOS_MODEL = Pattern.compile("\\bs5e\\d{4}\\b");

    public final GpuFamily gpuFamily;
    public final SocBrand socBrand;
    /** Adreno model number, e.g. 650 for "Adreno (TM) 650". 0 when unknown. */
    public final int adrenoNumber;
    /** Mali model number, e.g. 57 for "Mali-G57 MC2". 0 when unknown. */
    public final int maliNumber;
    public final Tier tier;
    public final String glRenderer;
    public final String socName;

    private GpuProfile(GpuFamily gpuFamily, SocBrand socBrand, int adrenoNumber, int maliNumber,
                       String glRenderer, String socName) {
        this.gpuFamily = gpuFamily;
        this.socBrand = socBrand;
        this.adrenoNumber = adrenoNumber;
        this.maliNumber = maliNumber;
        this.glRenderer = glRenderer;
        this.socName = socName;
        this.tier = computeTier(gpuFamily, adrenoNumber, maliNumber);
    }

    /**
     * @param glVendor   GL_VENDOR string, may be empty
     * @param glRenderer GL_RENDERER string, may be empty
     * @param socModel   Build.SOC_MODEL (API 31+), may be empty
     * @param hardware   Build.HARDWARE, may be empty
     */
    public static GpuProfile classify(String glVendor, String glRenderer, String socModel, String hardware) {
        String vendor = norm(glVendor);
        String renderer = norm(glRenderer);
        String soc = norm(socModel);
        String hw = norm(hardware);

        GpuFamily family = familyOf(renderer + " " + vendor);
        if (family == GpuFamily.UNKNOWN) {
            family = familyOf(soc + " " + hw);
        }

        SocBrand brand = socBrandOf(soc + " " + hw);
        if (brand == SocBrand.UNKNOWN && family == GpuFamily.ADRENO) {
            brand = SocBrand.QUALCOMM;
        }

        int adreno = 0;
        Matcher am = ADRENO_NUMBER.matcher(renderer);
        if (am.find()) {
            adreno = Integer.parseInt(am.group(1));
        }

        int mali = 0;
        Matcher mm = MALI_NUMBER.matcher(renderer);
        if (mm.find()) {
            mali = Integer.parseInt(mm.group(1));
        }

        String shownSoc = !soc.isEmpty() ? soc : hw;
        return new GpuProfile(family, brand, adreno, mali, glRenderer == null ? "" : glRenderer.trim(), shownSoc);
    }

    /** Short name for the UI, e.g. "MediaTek Helio · Mali-G57 MC2". */
    public String displayName() {
        String brand;
        if (socBrand == SocBrand.MEDIATEK_HELIO) {
            brand = "MediaTek Helio";
        } else if (socBrand == SocBrand.QUALCOMM) {
            brand = "Qualcomm";
        } else if (socBrand == SocBrand.SAMSUNG_EXYNOS) {
            brand = "Samsung Exynos";
        } else {
            brand = "";
        }
        String gpu;
        if (!glRenderer.isEmpty()) {
            gpu = glRenderer;
        } else if (gpuFamily != GpuFamily.UNKNOWN) {
            gpu = gpuFamily.name();
        } else {
            gpu = "";
        }
        if (brand.isEmpty() && gpu.isEmpty()) {
            return "Unknown GPU";
        }
        if (brand.isEmpty()) {
            return gpu;
        }
        if (gpu.isEmpty()) {
            return brand;
        }
        return brand + " · " + gpu;
    }

    private static String norm(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }

    static GpuFamily familyOf(String text) {
        if (text.contains("adreno") || text.contains("qualcomm")) {
            return GpuFamily.ADRENO;
        }
        if (text.contains("mali") || text.contains("immortalis")) {
            return GpuFamily.MALI;
        }
        if (text.contains("powervr") || text.contains("imagination")) {
            return GpuFamily.POWERVR;
        }
        return GpuFamily.UNKNOWN;
    }

    static SocBrand socBrandOf(String text) {
        if (text.contains("helio") || text.contains("mediatek") || MEDIATEK_MODEL.matcher(text).find()) {
            return SocBrand.MEDIATEK_HELIO;
        }
        if (text.contains("qcom") || text.contains("qualcomm") || text.contains("snapdragon")
                || QUALCOMM_MODEL.matcher(text).find()) {
            return SocBrand.QUALCOMM;
        }
        if (text.contains("exynos") || EXYNOS_MODEL.matcher(text).find()) {
            return SocBrand.SAMSUNG_EXYNOS;
        }
        return SocBrand.UNKNOWN;
    }

    static Tier computeTier(GpuFamily family, int adrenoNumber, int maliNumber) {
        switch (family) {
            case ADRENO:
                if (adrenoNumber >= 650) {
                    return Tier.HIGH;
                }
                return Tier.MID;
            case MALI:
                if (maliNumber >= 70) {
                    return Tier.HIGH;
                }
                if (maliNumber >= 52) {
                    return Tier.MID;
                }
                return Tier.LOW;
            default:
                return Tier.LOW;
        }
    }
}
