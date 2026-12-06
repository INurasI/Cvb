package io.github.inurasi.minininjas;

import android.os.Bundle;
import android.system.ErrnoException;
import android.system.Os;

import org.libsdl.app.SDLActivity;

import java.io.File;

/**
 * Runs the Mini Ninjas native game (libmain.so) through SDL3's activity, the same approach as the
 * MarathonRecomp-Android reference port (MarathonActivity extends SDLActivity).
 *
 * The game folder is the same one the launcher writes minininjas.toml into:
 * {@code <external files>/MiniNinjas}. The user copies the game files there; none ship in the APK.
 * Its path reaches the native side through the MININJAS_GAME_ROOT environment variable.
 *
 * This file is compiled by CI together with the SDL3 Java sources of the pinned ReXGlue SDK. Those
 * are not vendored in this repository.
 */
public class MiniNinjasActivity extends SDLActivity {

    static final String GAME_ROOT_ENV = "MININJAS_GAME_ROOT";
    static final String GAME_FOLDER = "MiniNinjas";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        File external = getExternalFilesDir(null);
        File root = new File(external != null ? external : getFilesDir(), GAME_FOLDER);
        //noinspection ResultOfMethodCallIgnored
        root.mkdirs();
        try {
            Os.setenv(GAME_ROOT_ENV, root.getAbsolutePath(), true);
        } catch (ErrnoException e) {
            throw new IllegalStateException("Cannot set " + GAME_ROOT_ENV, e);
        }
        super.onCreate(savedInstanceState);
    }

    /** The static build has one shared object: libmain.so (SDL3 is linked into it). */
    @Override
    protected String[] getLibraries() {
        return new String[] { "main" };
    }
}
