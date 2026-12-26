package com.k2fsa.sherpa.onnx;

/** Changed for Zoya: on Android the library is part of the app. */
public class LibraryLoader {
    private static boolean loaded;

    static synchronized void maybeLoad() {
        if (loaded) return;
        System.loadLibrary("sherpa-onnx-jni");
        loaded = true;
    }
}
