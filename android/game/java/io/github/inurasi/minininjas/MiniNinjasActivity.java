package io.github.inurasi.minininjas;

import android.os.Bundle;
import android.widget.Toast;
import android.system.ErrnoException;
import android.system.Os;

import org.libsdl.app.SDLActivity;

import java.io.File;

/**
 * Runs the Mini Ninjas native game (libmain.so) through SDL3's activity, as the MarathonRecomp-Android
 * reference port does (MarathonActivity extends SDLActivity).
 *
 * The game is the disc image the player chose in the launcher. It is read in place through its
 * content:// URI and never copied into app storage; no game files ship in the APK. Settings, cache
 * and saves go to {@code <external files>/MiniNinjas}. Both paths reach the native side through
 * environment variables (MININJAS_GAME_IMAGE, MININJAS_GAME_ROOT), read in OnConfigurePaths.
 *
 * This file is compiled by CI together with the SDL3 Java sources of the pinned ReXGlue SDK. Those
 * are not vendored in this repository.
 */
public class MiniNinjasActivity extends SDLActivity {

    static final String GAME_ROOT_ENV = "MININJAS_GAME_ROOT";
    static final String GAME_IMAGE_ENV = "MININJAS_GAME_IMAGE";
    static final String GAME_FOLDER = "MiniNinjas";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        File external = getExternalFilesDir(null);
        File root = new File(external != null ? external : getFilesDir(), GAME_FOLDER);
        //noinspection ResultOfMethodCallIgnored
        root.mkdirs();
        String image = getIntent().getStringExtra(MainActivity.EXTRA_GAME_IMAGE);
        try {
            Os.setenv(GAME_ROOT_ENV, root.getAbsolutePath(), true);
            Os.setenv(GAME_IMAGE_ENV, image != null ? image : "", true);
        } catch (ErrnoException e) {
            throw new IllegalStateException("Cannot set the game environment", e);
        }
        super.onCreate(savedInstanceState);
        if (image == null || image.isEmpty()) {
            Toast.makeText(this, R.string.iso_required, Toast.LENGTH_LONG).show();
            finish();
        }
    }

    /** The static build has one shared object: libmain.so (SDL3 is linked into it). */
    @Override
    protected String[] getLibraries() {
        return new String[] { "main" };
    }
}
