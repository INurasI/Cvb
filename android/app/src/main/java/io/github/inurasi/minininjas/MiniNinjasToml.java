package io.github.inurasi.minininjas;

/**
 * Writes the runtime configuration file beside the game data.
 *
 * <p>{@code minininjas_fps_limit} has the same meaning as in mini-ninjas-nx (30 by default,
 * 0 = uncapped). The other keys are new for this Android port; the native runtime that reads
 * them is not written yet.
 */
public final class MiniNinjasToml {

    public static final String FILE_NAME = "minininjas.toml";

    private MiniNinjasToml() {
    }

    public static String render(PortSettings s) {
        StringBuilder b = new StringBuilder();
        b.append("# Mini Ninjas Android runtime settings. Place beside the game files.\n");
        b.append("# Restart the game after changing a value.\n");
        b.append("\n");
        b.append("# 30 = cap at 30 FPS. 0 = target 60 and run uncapped above it.\n");
        b.append("minininjas_fps_limit = ").append(s.fpsMode.fpsLimit).append('\n');
        b.append("\n");
        b.append("# Scene render-target scale in percent: 100, 85 or 75. HUD keeps full size.\n");
        b.append("minininjas_render_scale = ").append(s.renderScale.percent).append('\n');
        b.append("\n");
        b.append("# Graphics API: \"vulkan\" (default) or \"opengles\" (not implemented yet).\n");
        b.append("minininjas_renderer = \"").append(s.renderer.key).append("\"\n");
        b.append("\n");
        b.append("# On-screen FPS counter.\n");
        b.append("minininjas_show_fps = ").append(s.showFpsCounter).append('\n');
        b.append(TUNING);
        return b.toString();
    }

    /**
     * Tuning defaults copied from reference ports. Sources and reasons: docs/OPTIMIZATIONS.md.
     * Values follow the reference defaults; experiments that are off by default stay off.
     */
    static final String TUNING =
            "\n"
            + "# --- Tuning copied from reference ports (docs/OPTIMIZATIONS.md) ---\n"
            + "# mini-ninjas-nx: audio workers sleep instead of spinning.\n"
            + "minininjas_worker_wait = true\n"
            + "# mini-ninjas-nx: registers kept in host registers in hot routines.\n"
            + "minininjas_local_regs = true\n"
            + "# mini-ninjas-nx: grass shader alpha test before colour work.\n"
            + "minininjas_foliage_fast_alpha = true\n"
            + "# mini-ninjas-nx: NEON routine shipped off (it was slower in their test).\n"
            + "minininjas_native_ramp = false\n"
            + "# MarathonRecomp-Android: pin game threads to big cores when little cores exist.\n"
            + "minininjas_thread_affinity = true\n"
            + "minininjas_thread_affinity_main_render = true\n"
            + "# MarathonRecomp-Android experiment: off by default.\n"
            + "minininjas_precise_frame_limiter = false\n"
            + "# MarathonRecomp-Android: disk caches and Vulkan features on by default.\n"
            + "minininjas_pipeline_cache = true\n"
            + "minininjas_texture_cache = true\n"
            + "minininjas_performance_hint = true\n"
            + "minininjas_render_pass_optimizations = true\n"
            + "minininjas_prerotation = true\n"
            + "# \"auto\" = Mali workarounds on for Mali GPUs. true / false forces them.\n"
            + "minininjas_mali_workarounds = \"auto\"\n";
}
