package io.github.inurasi.minininjas;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.content.pm.FeatureInfo;
import android.content.pm.PackageManager;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.net.Uri;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Launcher screen: device card (GPU, SoC, CPU, RAM, Vulkan level), frame-rate, render scale,
 * graphics API and FPS counter options, and writing of {@code minininjas.toml}.
 */
public class MainActivity extends Activity {

    private static final String PREFS = "minininjas_launcher";
    private static final String KEY_GL_VENDOR = "gl_vendor";
    private static final String KEY_GL_RENDERER = "gl_renderer";
    private static final String KEY_FPS = "fps_mode";
    private static final String KEY_SCALE = "render_scale";
    private static final String KEY_RENDERER = "renderer";
    private static final String KEY_SHOW_FPS = "show_fps";
    private static final String KEY_GAME_IMAGE = "game_image_uri";
    private static final String KEY_GAME_IMAGE_NAME = "game_image_name";

    /** Intent extra with the chosen disc image (content:// URI) for MiniNinjasActivity. */
    static final String EXTRA_GAME_IMAGE = "io.github.inurasi.minininjas.GAME_IMAGE";
    private static final int REQUEST_PICK_IMAGE = 41;

    private static final int ID_FPS_30 = 1;
    private static final int ID_FPS_60 = 2;
    private static final int ID_SCALE_100 = 3;
    private static final int ID_SCALE_85 = 4;
    private static final int ID_SCALE_75 = 5;
    private static final int ID_VULKAN = 6;
    private static final int ID_OPENGL = 7;

    private final Handler ui = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private TextView deviceText;
    private Button probeButton;
    private RadioGroup fpsGroup;
    private RadioGroup scaleGroup;
    private RadioGroup rendererGroup;
    private CheckBox fpsCounterBox;
    private TextView isoText;
    private GpuProfile gpu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        buildUi();

        String cachedRenderer = prefs.getString(KEY_GL_RENDERER, "");
        if (!cachedRenderer.isEmpty()) {
            gpu = classifyDevice(prefs.getString(KEY_GL_VENDOR, ""), cachedRenderer);
        }
        applyToUi(loadSettings());
        refreshDeviceText();
        if (cachedRenderer.isEmpty()) {
            probeGpu();
        }
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText(R.string.title);
        title.setTextSize(20);
        root.addView(title);

        root.addView(section(R.string.section_device));
        deviceText = new TextView(this);
        deviceText.setText(R.string.device_unknown);
        root.addView(deviceText);

        probeButton = new Button(this);
        probeButton.setText(R.string.device_probe_button);
        probeButton.setOnClickListener(v -> probeGpu());
        root.addView(probeButton);

        root.addView(section(R.string.section_fps));
        fpsGroup = radioGroup(
                radio(ID_FPS_30, R.string.fps_30),
                radio(ID_FPS_60, R.string.fps_60));
        root.addView(fpsGroup);

        root.addView(section(R.string.section_scale));
        scaleGroup = radioGroup(
                radio(ID_SCALE_100, R.string.scale_100),
                unavailable(ID_SCALE_85, R.string.scale_85),
                unavailable(ID_SCALE_75, R.string.scale_75));
        root.addView(scaleGroup);

        root.addView(section(R.string.section_renderer));
        rendererGroup = radioGroup(
                radio(ID_VULKAN, R.string.renderer_vulkan),
                unavailable(ID_OPENGL, R.string.renderer_opengl));
        root.addView(rendererGroup);

        fpsCounterBox = new CheckBox(this);
        fpsCounterBox.setText(R.string.show_fps);
        root.addView(fpsCounterBox);

        TextView note = new TextView(this);
        note.setText(R.string.recommendation_note);
        root.addView(note);

        Button recommended = new Button(this);
        recommended.setText(R.string.recommended_button);
        recommended.setOnClickListener(v -> applyToUi(PortSettings.recommendedFor(gpu)));
        root.addView(recommended);

        Button save = new Button(this);
        save.setText(R.string.save_button);
        save.setOnClickListener(v -> saveSettings());
        root.addView(save);

        isoText = new TextView(this);
        root.addView(isoText);
        Button chooseIso = new Button(this);
        chooseIso.setText(R.string.choose_iso_button);
        chooseIso.setOnClickListener(v -> pickGameImage());
        root.addView(chooseIso);
        refreshIsoText();

        Button play = new Button(this);
        play.setText(R.string.play_button);
        play.setOnClickListener(v -> launchGame());
        root.addView(play);

        setContentView(scroll);
    }

    private TextView section(int textRes) {
        TextView t = new TextView(this);
        t.setText(textRes);
        t.setTextSize(16);
        t.setPadding(0, dp(16), 0, dp(4));
        return t;
    }

    private RadioButton radio(int id, int textRes) {
        RadioButton rb = new RadioButton(this);
        rb.setId(id);
        rb.setText(textRes);
        return rb;
    }

    /** Shown with its label, but cannot be chosen: the native runtime does not implement it yet. */
    private RadioButton unavailable(int id, int textRes) {
        RadioButton rb = radio(id, textRes);
        rb.setEnabled(false);
        return rb;
    }

    private RadioGroup radioGroup(RadioButton... buttons) {
        RadioGroup g = new RadioGroup(this);
        g.setOrientation(LinearLayout.VERTICAL);
        for (RadioButton b : buttons) {
            g.addView(b);
        }
        return g;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    // ---- settings ----------------------------------------------------------------------------

    private PortSettings loadSettings() {
        PortSettings base = PortSettings.recommendedFor(gpu);
        if (!prefs.contains(KEY_FPS)) {
            return base;
        }
        return new PortSettings(
                enumOr(PortSettings.FpsMode.class, prefs.getString(KEY_FPS, ""), base.fpsMode),
                enumOr(PortSettings.RenderScale.class, prefs.getString(KEY_SCALE, ""), base.renderScale),
                enumOr(PortSettings.Renderer.class, prefs.getString(KEY_RENDERER, ""), base.renderer),
                prefs.getBoolean(KEY_SHOW_FPS, base.showFpsCounter)).applicable();
    }

    private static <E extends Enum<E>> E enumOr(Class<E> type, String name, E fallback) {
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException | NullPointerException e) {
            return fallback;
        }
    }

    private void applyToUi(PortSettings settings) {
        PortSettings s = settings.applicable();
        fpsGroup.check(s.fpsMode == PortSettings.FpsMode.FPS_60 ? ID_FPS_60 : ID_FPS_30);
        switch (s.renderScale) {
            case PERCENT_85:
                scaleGroup.check(ID_SCALE_85);
                break;
            case PERCENT_75:
                scaleGroup.check(ID_SCALE_75);
                break;
            default:
                scaleGroup.check(ID_SCALE_100);
                break;
        }
        rendererGroup.check(s.renderer == PortSettings.Renderer.OPENGL_ES ? ID_OPENGL : ID_VULKAN);
        fpsCounterBox.setChecked(s.showFpsCounter);
    }

    private PortSettings readUi() {
        PortSettings.FpsMode fps = fpsGroup.getCheckedRadioButtonId() == ID_FPS_60
                ? PortSettings.FpsMode.FPS_60 : PortSettings.FpsMode.FPS_30;
        PortSettings.RenderScale scale;
        int checkedScale = scaleGroup.getCheckedRadioButtonId();
        if (checkedScale == ID_SCALE_85) {
            scale = PortSettings.RenderScale.PERCENT_85;
        } else if (checkedScale == ID_SCALE_75) {
            scale = PortSettings.RenderScale.PERCENT_75;
        } else {
            scale = PortSettings.RenderScale.PERCENT_100;
        }
        PortSettings.Renderer r = rendererGroup.getCheckedRadioButtonId() == ID_OPENGL
                ? PortSettings.Renderer.OPENGL_ES : PortSettings.Renderer.VULKAN;
        return new PortSettings(fps, scale, r, fpsCounterBox.isChecked());
    }

    private void launchGame() {
        saveSettings();
        String image = prefs.getString(KEY_GAME_IMAGE, "");
        if (image.isEmpty()) {
            Toast.makeText(this, R.string.iso_required, Toast.LENGTH_LONG).show();
            return;
        }
        try {
            startActivity(new Intent()
                    .setClassName(getPackageName(), getPackageName() + ".MiniNinjasActivity")
                    .putExtra(EXTRA_GAME_IMAGE, image));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, getString(R.string.play_failed, e.getMessage()), Toast.LENGTH_LONG).show();
        }
    }

    // ---- game disc image ---------------------------------------------------------------------

    /** The disc image is read in place: the user picks it, and it is never copied into app storage. */
    private void pickGameImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES,
                new String[] { "application/x-iso9660-image", "application/octet-stream" });
        startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PICK_IMAGE || resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        try {
            // Keep read access across restarts: the game reads the image on every launch.
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException | IllegalArgumentException e) {
            Toast.makeText(this, getString(R.string.iso_permission_failed, e.getMessage()), Toast.LENGTH_LONG).show();
            return;
        }
        prefs.edit()
                .putString(KEY_GAME_IMAGE, uri.toString())
                .putString(KEY_GAME_IMAGE_NAME, displayName(uri))
                .apply();
        refreshIsoText();
    }

    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri,
                new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                if (name != null && !name.isEmpty()) return name;
            }
        } catch (RuntimeException ignored) {
            // Fall through to the last path segment.
        }
        String last = uri.getLastPathSegment();
        return last != null ? last : uri.toString();
    }

    private void refreshIsoText() {
        String name = prefs.getString(KEY_GAME_IMAGE_NAME, "");
        isoText.setText(name.isEmpty() ? getString(R.string.iso_not_chosen) : getString(R.string.iso_chosen, name));
    }

    private void saveSettings() {
        PortSettings s = readUi();
        prefs.edit()
                .putString(KEY_FPS, s.fpsMode.name())
                .putString(KEY_SCALE, s.renderScale.name())
                .putString(KEY_RENDERER, s.renderer.name())
                .putBoolean(KEY_SHOW_FPS, s.showFpsCounter)
                .apply();

        File external = getExternalFilesDir(null);
        if (external == null) {
            Toast.makeText(this, getString(R.string.save_failed, "no external storage"), Toast.LENGTH_LONG).show();
            return;
        }
        File dir = new File(external, "MiniNinjas");
        File out = new File(dir, MiniNinjasToml.FILE_NAME);
        try {
            if (!dir.isDirectory() && !dir.mkdirs()) {
                throw new IOException("cannot create " + dir.getAbsolutePath());
            }
            try (OutputStream os = new FileOutputStream(out)) {
                os.write(MiniNinjasToml.render(s).getBytes(StandardCharsets.UTF_8));
            }
            Toast.makeText(this, getString(R.string.saved_to, out.getAbsolutePath()), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.save_failed, e.getMessage()), Toast.LENGTH_LONG).show();
        }
    }

    // ---- device probe ------------------------------------------------------------------------

    private GpuProfile classifyDevice(String vendor, String renderer) {
        return GpuProfile.classify(vendor, renderer, socModel(), Build.HARDWARE);
    }

    @SuppressLint("NewApi")
    private static String socModel() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? Build.SOC_MODEL : "";
    }

    private void probeGpu() {
        probeButton.setEnabled(false);
        deviceText.setText(R.string.device_probing);
        new Thread(() -> {
            String[] gl = probeGl();
            ui.post(() -> {
                gpu = classifyDevice(gl[0], gl[1]);
                prefs.edit()
                        .putString(KEY_GL_VENDOR, gl[0])
                        .putString(KEY_GL_RENDERER, gl[1])
                        .apply();
                if (!prefs.contains(KEY_FPS)) {
                    applyToUi(PortSettings.recommendedFor(gpu));
                }
                refreshDeviceText();
                probeButton.setEnabled(true);
            });
        }, "gpu-probe").start();
    }

    /**
     * Creates a 1×1 pbuffer GLES 2 context on a background thread and reads the GL strings.
     * Returns {vendor, renderer}; both empty when the probe fails.
     */
    static String[] probeGl() {
        String[] out = {"", ""};
        EGLDisplay display = EGL14.EGL_NO_DISPLAY;
        EGLContext ctx = EGL14.EGL_NO_CONTEXT;
        EGLSurface surf = EGL14.EGL_NO_SURFACE;
        try {
            display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
            int[] version = new int[2];
            if (display == EGL14.EGL_NO_DISPLAY || !EGL14.eglInitialize(display, version, 0, version, 1)) {
                return out;
            }
            int[] cfgAttr = {
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                    EGL14.EGL_RED_SIZE, 8,
                    EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8,
                    EGL14.EGL_ALPHA_SIZE, 8,
                    EGL14.EGL_NONE
            };
            EGLConfig[] configs = new EGLConfig[1];
            int[] num = new int[1];
            if (!EGL14.eglChooseConfig(display, cfgAttr, 0, configs, 0, 1, num, 0) || num[0] < 1) {
                return out;
            }
            int[] ctxAttr = {EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE};
            ctx = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttr, 0);
            int[] pbAttr = {EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE};
            surf = EGL14.eglCreatePbufferSurface(display, configs[0], pbAttr, 0);
            if (ctx == EGL14.EGL_NO_CONTEXT || surf == EGL14.EGL_NO_SURFACE
                    || !EGL14.eglMakeCurrent(display, surf, surf, ctx)) {
                return out;
            }
            String vendor = GLES20.glGetString(GLES20.GL_VENDOR);
            String renderer = GLES20.glGetString(GLES20.GL_RENDERER);
            out[0] = vendor == null ? "" : vendor;
            out[1] = renderer == null ? "" : renderer;
        } catch (RuntimeException e) {
            // Keep the empty result; the card shows "unknown".
        } finally {
            if (display != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
                if (surf != EGL14.EGL_NO_SURFACE) {
                    EGL14.eglDestroySurface(display, surf);
                }
                if (ctx != EGL14.EGL_NO_CONTEXT) {
                    EGL14.eglDestroyContext(display, ctx);
                }
                EGL14.eglTerminate(display);
            }
        }
        return out;
    }

    private void refreshDeviceText() {
        StringBuilder b = new StringBuilder();
        b.append("GPU: ").append(gpu == null ? "unknown" : gpu.displayName()).append('\n');
        if (gpu != null) {
            b.append("Tier: ").append(gpu.tier).append('\n');
            if (!gpu.socName.isEmpty()) {
                b.append("SoC / hardware: ").append(gpu.socName).append('\n');
            }
        }
        int cores = Runtime.getRuntime().availableProcessors();
        b.append("CPU: ").append(cores).append(" cores, ")
                .append(CpuInfo.summarize(CpuInfo.readMaxFrequenciesKhz(cores))).append('\n');
        b.append("RAM: ").append(totalRamText()).append('\n');
        b.append("Vulkan: ").append(vulkanLevelText()).append('\n');
        b.append("Android ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")");
        deviceText.setText(b.toString());
    }

    private String totalRamText() {
        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        if (am == null) {
            return "unknown";
        }
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        return (mi.totalMem / (1024L * 1024L)) + " MB";
    }

    private String vulkanLevelText() {
        FeatureInfo[] features = getPackageManager().getSystemAvailableFeatures();
        if (features == null) {
            return "not reported";
        }
        for (FeatureInfo f : features) {
            if (PackageManager.FEATURE_VULKAN_HARDWARE_VERSION.equals(f.name)) {
                int v = f.version;
                return (v >>> 22) + "." + ((v >>> 12) & 0x3ff);
            }
        }
        return "not reported";
    }
}
