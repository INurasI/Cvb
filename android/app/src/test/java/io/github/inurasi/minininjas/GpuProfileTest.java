package io.github.inurasi.minininjas;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GpuProfileTest {

    @Test
    public void adreno650OnQualcommIsHighTier() {
        GpuProfile p = GpuProfile.classify("Qualcomm", "Adreno (TM) 650", "SM8350", "qcom");
        assertEquals(GpuProfile.GpuFamily.ADRENO, p.gpuFamily);
        assertEquals(GpuProfile.SocBrand.QUALCOMM, p.socBrand);
        assertEquals(650, p.adrenoNumber);
        assertEquals(GpuProfile.Tier.HIGH, p.tier);
    }

    @Test
    public void adreno615IsMidTier() {
        GpuProfile p = GpuProfile.classify("Qualcomm", "Adreno (TM) 615", "", "qcom");
        assertEquals(615, p.adrenoNumber);
        assertEquals(GpuProfile.Tier.MID, p.tier);
    }

    @Test
    public void helioWithMaliG57IsMidTier() {
        GpuProfile p = GpuProfile.classify("ARM", "Mali-G57 MC2", "", "mt6789");
        assertEquals(GpuProfile.GpuFamily.MALI, p.gpuFamily);
        assertEquals(GpuProfile.SocBrand.MEDIATEK_HELIO, p.socBrand);
        assertEquals(57, p.maliNumber);
        assertEquals(GpuProfile.Tier.MID, p.tier);
        assertEquals("MediaTek Helio · Mali-G57 MC2", p.displayName());
    }

    @Test
    public void helioWithMaliG52IsMidTier() {
        GpuProfile p = GpuProfile.classify("ARM", "Mali-G52 MC2", "", "mt6785");
        assertEquals(GpuProfile.Tier.MID, p.tier);
    }

    @Test
    public void maliG710IsHighTier() {
        GpuProfile p = GpuProfile.classify("ARM", "Mali-G710 MC10", "", "gs101");
        assertEquals(GpuProfile.GpuFamily.MALI, p.gpuFamily);
        assertEquals(710, p.maliNumber);
        assertEquals(GpuProfile.Tier.HIGH, p.tier);
    }

    @Test
    public void immortalisIsMali() {
        GpuProfile p = GpuProfile.classify("ARM", "Immortalis-G720 MC12", "", "");
        assertEquals(GpuProfile.GpuFamily.MALI, p.gpuFamily);
        assertEquals(720, p.maliNumber);
        assertEquals(GpuProfile.Tier.HIGH, p.tier);
    }

    @Test
    public void helioWithPowerVrIsLowTier() {
        GpuProfile p = GpuProfile.classify("Imagination Technologies", "PowerVR Rogue GE8320", "", "mt6765");
        assertEquals(GpuProfile.GpuFamily.POWERVR, p.gpuFamily);
        assertEquals(GpuProfile.SocBrand.MEDIATEK_HELIO, p.socBrand);
        assertEquals(GpuProfile.Tier.LOW, p.tier);
    }

    @Test
    public void exynosWithMaliG78IsHighTier() {
        GpuProfile p = GpuProfile.classify("ARM", "Mali-G78 MP20", "Exynos2100", "exynos2100");
        assertEquals(GpuProfile.SocBrand.SAMSUNG_EXYNOS, p.socBrand);
        assertEquals(GpuProfile.Tier.HIGH, p.tier);
    }

    @Test
    public void unknownStringsGiveLowTierAndUnknownNames() {
        GpuProfile p = GpuProfile.classify(null, null, null, null);
        assertEquals(GpuProfile.GpuFamily.UNKNOWN, p.gpuFamily);
        assertEquals(GpuProfile.SocBrand.UNKNOWN, p.socBrand);
        assertEquals(GpuProfile.Tier.LOW, p.tier);
        assertEquals("Unknown GPU", p.displayName());
    }

    @Test
    public void socModelWithoutRendererStillFindsFamily() {
        // Some devices report the GPU only through the SoC model string.
        GpuProfile p = GpuProfile.classify("", "", "SM8650", "qcom");
        assertEquals(GpuProfile.SocBrand.QUALCOMM, p.socBrand);
    }
}
