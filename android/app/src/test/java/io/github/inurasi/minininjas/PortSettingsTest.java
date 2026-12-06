package io.github.inurasi.minininjas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PortSettingsTest {

    @Test
    public void recommendationFollowsTier() {
        PortSettings high = PortSettings.recommendedFor(GpuProfile.classify("", "Adreno (TM) 740", "", "qcom"));
        assertEquals(PortSettings.FpsMode.FPS_60, high.fpsMode);
        assertEquals(PortSettings.RenderScale.PERCENT_100, high.renderScale);

        PortSettings mid = PortSettings.recommendedFor(GpuProfile.classify("", "Mali-G57 MC2", "", "mt6789"));
        assertEquals(PortSettings.FpsMode.FPS_30, mid.fpsMode);
        assertEquals(PortSettings.RenderScale.PERCENT_100, mid.renderScale);

        PortSettings low = PortSettings.recommendedFor(GpuProfile.classify("", "PowerVR GE8320", "", "mt6765"));
        assertEquals(PortSettings.FpsMode.FPS_30, low.fpsMode);
        assertEquals(PortSettings.RenderScale.PERCENT_100, low.renderScale);
    }

    @Test
    public void recommendationNeverUsesAnUnimplementedOption() {
        PortSettings[] all = {
                PortSettings.recommendedFor(GpuProfile.classify("", "Adreno (TM) 740", "", "qcom")),
                PortSettings.recommendedFor(GpuProfile.classify("", "Mali-G57 MC2", "", "mt6789")),
                PortSettings.recommendedFor(GpuProfile.classify("", "PowerVR GE8320", "", "mt6765")),
                PortSettings.recommendedFor(null),
        };
        for (PortSettings s : all) {
            assertTrue(s.renderScale.isImplemented());
            assertTrue(s.renderer.isImplemented());
        }
    }

    @Test
    public void onlyImplementedOptionsAreMarked() {
        assertTrue(PortSettings.RenderScale.PERCENT_100.isImplemented());
        assertFalse(PortSettings.RenderScale.PERCENT_85.isImplemented());
        assertFalse(PortSettings.RenderScale.PERCENT_75.isImplemented());
        assertTrue(PortSettings.Renderer.VULKAN.isImplemented());
        assertFalse(PortSettings.Renderer.OPENGL_ES.isImplemented());
    }

    @Test
    public void applicableReplacesUnimplementedOptions() {
        PortSettings saved = new PortSettings(
                PortSettings.FpsMode.FPS_60, PortSettings.RenderScale.PERCENT_75, PortSettings.Renderer.OPENGL_ES, true);
        PortSettings applied = saved.applicable();
        assertEquals(PortSettings.FpsMode.FPS_60, applied.fpsMode);
        assertEquals(PortSettings.RenderScale.PERCENT_100, applied.renderScale);
        assertEquals(PortSettings.Renderer.VULKAN, applied.renderer);
        assertTrue(applied.showFpsCounter);
    }

    @Test
    public void recommendationIsVulkanAndNeverOpenGlYet() {
        PortSettings s = PortSettings.recommendedFor(null);
        assertEquals(PortSettings.Renderer.VULKAN, s.renderer);
    }

    @Test
    public void fps30WritesCapOf30() {
        String toml = MiniNinjasToml.render(new PortSettings(
                PortSettings.FpsMode.FPS_30, PortSettings.RenderScale.PERCENT_100, PortSettings.Renderer.VULKAN, true));
        assertTrue(toml.contains("minininjas_fps_limit = 30\n"));
        assertTrue(toml.contains("minininjas_render_scale = 100\n"));
        assertTrue(toml.contains("minininjas_renderer = \"vulkan\"\n"));
        assertTrue(toml.contains("minininjas_show_fps = true\n"));
    }

    @Test
    public void fps60WritesUncappedLimitZero() {
        String toml = MiniNinjasToml.render(new PortSettings(
                PortSettings.FpsMode.FPS_60, PortSettings.RenderScale.PERCENT_75, PortSettings.Renderer.OPENGL_ES, false));
        assertTrue(toml.contains("minininjas_fps_limit = 0\n"));
        assertTrue(toml.contains("minininjas_render_scale = 75\n"));
        assertTrue(toml.contains("minininjas_renderer = \"opengles\"\n"));
        assertTrue(toml.contains("minininjas_show_fps = false\n"));
    }

    @Test
    public void tuningDefaultsMatchReferenceDefaults() {
        String toml = MiniNinjasToml.render(PortSettings.recommendedFor(null));
        assertTrue(toml.contains("minininjas_worker_wait = true\n"));
        assertTrue(toml.contains("minininjas_local_regs = true\n"));
        assertTrue(toml.contains("minininjas_native_ramp = false\n"));
        assertTrue(toml.contains("minininjas_precise_frame_limiter = false\n"));
        assertTrue(toml.contains("minininjas_mali_workarounds = \"auto\"\n"));
    }

    @Test
    public void renderScaleValuesAreTheThreeOffered() {
        assertEquals(100, PortSettings.RenderScale.PERCENT_100.percent);
        assertEquals(85, PortSettings.RenderScale.PERCENT_85.percent);
        assertEquals(75, PortSettings.RenderScale.PERCENT_75.percent);
    }

    @Test
    public void withersKeepOtherFields() {
        PortSettings base = PortSettings.recommendedFor(null);
        PortSettings changed = base.withShowFpsCounter(true).withFpsMode(PortSettings.FpsMode.FPS_60);
        assertTrue(changed.showFpsCounter);
        assertEquals(PortSettings.FpsMode.FPS_60, changed.fpsMode);
        assertEquals(base.renderScale, changed.renderScale);
        assertFalse(base.showFpsCounter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullFpsModeIsRejected() {
        new PortSettings(null, PortSettings.RenderScale.PERCENT_100, PortSettings.Renderer.VULKAN, false);
    }
}
