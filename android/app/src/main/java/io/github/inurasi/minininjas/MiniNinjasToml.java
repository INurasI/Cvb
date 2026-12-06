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
        return b.toString();
    }
}
