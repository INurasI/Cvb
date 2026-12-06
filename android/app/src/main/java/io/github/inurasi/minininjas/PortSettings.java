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

        /** The native runtime applies only 100 % today. 85 and 75 need a fractional SDK render scale. */
        public boolean isImplemented() {
            return this == PERCENT_100;
        }
    }

    public enum Renderer {
        VULKAN("vulkan"),
        OPENGL_ES("opengles");

        public final String key;

        Renderer(String key) {
            this.key = key;
        }

        /** OpenGL ES is not implemented in the native runtime yet. */
        public boolean isImplemented() {
            return this == VULKAN;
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
     * Only options that the native runtime applies are recommended: scale 100 % and Vulkan.
     * Lower tiers get the 30 FPS cap, not a lower scale, until a reduced scale is implemented.
     */
    public static PortSettings recommendedFor(GpuProfile gpu) {
        GpuProfile.Tier tier = gpu == null ? GpuProfile.Tier.LOW : gpu.tier;
        FpsMode fps = tier == GpuProfile.Tier.HIGH ? FpsMode.FPS_60 : FpsMode.FPS_30;
        return new PortSettings(fps, RenderScale.PERCENT_100, Renderer.VULKAN, false);
    }

    /**
     * The same settings with unimplemented options replaced by what the runtime does. Used when
     * showing saved values, so a stale 85 % or OpenGL choice cannot be shown as if it were applied.
     */
    public PortSettings applicable() {
        return new PortSettings(
                fpsMode,
                renderScale.isImplemented() ? renderScale : RenderScale.PERCENT_100,
                renderer.isImplemented() ? renderer : Renderer.VULKAN,
                showFpsCounter);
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
