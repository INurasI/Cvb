package io.github.inurasi.minininjas;

/**
 * User-facing options of the port. Written to {@code minininjas.toml} by {@link MiniNinjasToml}.
 */
public final class PortSettings {

    /** 30 = cap at 30 FPS. 60 = target 60, uncapped above it (limit 0, as in mini-ninjas-nx). */
    public enum FpsMode {
        FPS_30(30),
        FPS_60(0);

        /** Value for {@code minininjas_fps_limit}. 0 disables the limiter. */
        public final int fpsLimit;

        FpsMode(int fpsLimit) {
            this.fpsLimit = fpsLimit;
        }
    }

    /** Scene render-target scale. The HUD and the final image keep full screen size. */
    public enum RenderScale {
        PERCENT_100(100),
        PERCENT_85(85),
        PERCENT_75(75);

        public final int percent;

        RenderScale(int percent) {
            this.percent = percent;
        }
    }

    public enum Renderer {
        VULKAN("vulkan"),
        OPENGL_ES("opengles");

        public final String key;

        Renderer(String key) {
            this.key = key;
        }
    }

    public final FpsMode fpsMode;
    public final RenderScale renderScale;
    public final Renderer renderer;
    public final boolean showFpsCounter;

    public PortSettings(FpsMode fpsMode, RenderScale renderScale, Renderer renderer, boolean showFpsCounter) {
        if (fpsMode == null || renderScale == null || renderer == null) {
            throw new IllegalArgumentException("settings must not be null");
        }
        this.fpsMode = fpsMode;
        this.renderScale = renderScale;
        this.renderer = renderer;
        this.showFpsCounter = showFpsCounter;
    }

    /**
     * Recommended defaults for a GPU tier. These are starting points, not measured results.
     * Vulkan is always recommended; OpenGL ES is not implemented yet.
     */
    public static PortSettings recommendedFor(GpuProfile gpu) {
        GpuProfile.Tier tier = gpu == null ? GpuProfile.Tier.LOW : gpu.tier;
        switch (tier) {
            case HIGH:
                return new PortSettings(FpsMode.FPS_60, RenderScale.PERCENT_100, Renderer.VULKAN, false);
            case MID:
                return new PortSettings(FpsMode.FPS_30, RenderScale.PERCENT_85, Renderer.VULKAN, false);
            default:
                return new PortSettings(FpsMode.FPS_30, RenderScale.PERCENT_75, Renderer.VULKAN, false);
        }
    }

    public PortSettings withFpsMode(FpsMode mode) {
        return new PortSettings(mode, renderScale, renderer, showFpsCounter);
    }

    public PortSettings withRenderScale(RenderScale scale) {
        return new PortSettings(fpsMode, scale, renderer, showFpsCounter);
    }

    public PortSettings withRenderer(Renderer r) {
        return new PortSettings(fpsMode, renderScale, r, showFpsCounter);
    }

    public PortSettings withShowFpsCounter(boolean show) {
        return new PortSettings(fpsMode, renderScale, renderer, show);
    }

    @Override
    public String toString() {
        return "PortSettings{fps=" + fpsMode + ", scale=" + renderScale.percent + "%, renderer="
                + renderer.key + ", fpsCounter=" + showFpsCounter + "}";
    }
}
