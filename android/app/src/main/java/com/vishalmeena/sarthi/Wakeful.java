package com.vishalmeena.sarthi;

import android.annotation.SuppressLint;
import android.app.KeyguardManager;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;

import com.k2fsa.sherpa.onnx.*;
import com.vishalmeena.sarthi.core.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Waits for "Zoya" while the screen is on. A small model on the phone hears only whether her name was said; nothing else
 * is understood, kept or sent. Only the one sentence with her name in it is then turned into words, and it counts only
 * when it begins with her name. With the screen off the microphone is off. It gives way to calls, to her own voice, to
 * Android's recogniser and to any other app that records.
 */
final class Wakeful {
    private static final int RATE = 16000;
    /** After her name alone the next sentence needs no name for this long. */
    private static final long AWAKE = 10000;
    private static Thread thread;
    private static volatile boolean run;
    private static volatile float level;
    /** The next sentence needs no name: 1 after a touch, 2 when she has asked something and her question should stay on the card. */
    static volatile int expects;

    private Wakeful() {}

    /** The engine is only built for 64-bit phones, and something has to turn the sentence into words. */
    static boolean possible() { return java.util.Arrays.asList(Build.SUPPORTED_ABIS).contains("arm64-v8a") && !CallEars.with().isEmpty(); }

    static boolean on() {
        App app = App.the;
        return app != null && Hands.on != null && possible() && app.flag("wake_word", true) && app.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    static float level() { return level; }

    /** Starts or stops it, as the screen and the settings are now. */
    static synchronized void refresh() {
        boolean want = on() && App.the.getSystemService(PowerManager.class).isInteractive();
        if (want == (thread != null && run)) return;
        run = false;
        if (thread != null) { thread.interrupt(); thread = null; }
        if (!want) return;
        run = true;
        thread = new Thread("zoya-wake") { @Override public void run() { listen(this); } };
        thread.start();
    }

    private static boolean mine(Thread t) { return run && thread == t; }

    static boolean locked() { return App.the.getSystemService(KeyguardManager.class).isKeyguardLocked(); }

    /** Nobody else needs the microphone or the room's quiet. ours is the session of its own recording, or 0. */
    private static boolean free(int ours) {
        App app = App.the;
        AudioManager a = app.getSystemService(AudioManager.class);
        if (Calls.busy() || a.getMode() != AudioManager.MODE_NORMAL || app.voice.talking() || Leaf.hears() || AskActivity.open() || app.runner.busy()) return false;
        try {
            for (android.media.AudioRecordingConfiguration c : a.getActiveRecordingConfigurations()) if (c.getClientAudioSessionId() != ours) return false;
        } catch (RuntimeException e) { /* then nobody is known to record */ }
        return true;
    }

    private static void listen(Thread me) {
        KeywordSpotter spotter = null;
        AudioRecord mic = null;
        try {
            spotter = new KeywordSpotter(config());
            OnlineStream stream = spotter.createStream();
            Ear ear = new Ear(RATE);
            byte[] part = new byte[RATE / 50 * 2]; // 20 ms
            float[] some = new float[RATE / 10];
            int filled = 0;
            long named = 0, until = 0, checked = 0, fresh = SystemClock.uptimeMillis();
            while (mine(me)) {
                long now = SystemClock.uptimeMillis();
                if (mic == null || now - checked > 300) {
                    checked = now;
                    if (!free(mic == null ? 0 : mic.getAudioSessionId())) {
                        mic = close(mic);
                        // Her own answer does not use up the time in which she waits for the rest.
                        if (until > now) until = now + AWAKE;
                        ear = new Ear(RATE);
                        SystemClock.sleep(200);
                        continue;
                    }
                }
                if (mic == null) {
                    mic = open();
                    if (mic == null) { SystemClock.sleep(3000); continue; }
                    spotter.reset(stream);
                    filled = 0;
                }
                if (expects != 0) {
                    boolean question = expects == 2;
                    expects = 0;
                    if (!locked()) { until = now + AWAKE; Leaf.woke("", question); }
                }
                int n = mic.read(part, 0, part.length);
                if (n <= 0) { mic = close(mic); SystemClock.sleep(500); continue; }
                float top = 0;
                for (int i = 0; i + 1 < n; i += 2) {
                    float v = (short) (part[i] & 255 | part[i + 1] << 8) / 32768f;
                    some[filled++] = v;
                    top = Math.max(top, Math.abs(v));
                    if (filled == some.length) {
                        stream.acceptWaveform(some, RATE);
                        filled = 0;
                        while (spotter.isReady(stream)) {
                            spotter.decode(stream);
                            if (!spotter.getResult(stream).getKeyword().isEmpty()) {
                                spotter.reset(stream);
                                named = now;
                                if (!locked()) Leaf.woke("");
                            }
                        }
                    }
                }
                level = level * 0.7f + Math.min(1, top * 3) * 0.3f;
                byte[] all = ear.add(part, n);
                boolean waits = until > now;
                if (until != 0 && !waits && !ear.speaking()) { until = 0; Leaf.slept(); }
                if (all == null) {
                    // Her name was heard and then nothing came to an end, so it was no sentence.
                    if (named != 0 && now - named > 12000) { named = 0; Leaf.slept(); }
                    // The stream grows a little all the time.
                    if (now - fresh > 10 * 60000L && !ear.speaking()) { stream.release(); stream = spotter.createStream(); fresh = now; }
                    continue;
                }
                boolean called = named != 0;
                named = 0;
                if (!called && !waits) continue; // somebody talks, and not to her
                mic = close(mic);
                String said = CallEars.words(all), rest = called ? Wake.called(said) : Wake.after(said);
                if (rest == null && waits) rest = said;
                if (said.trim().isEmpty() && !locked()) {
                    // Something was said and nothing here could write it down, so Android's own recogniser gets its turn.
                    until = 0;
                    Leaf.slept();
                    Leaf.hearPlain();
                    SystemClock.sleep(500);
                    continue;
                }
                until = 0;
                if (!mine(me)) break;
                if (rest == null) { Leaf.slept(); continue; }
                boolean shut = locked();
                if (rest.trim().isEmpty()) {
                    until = SystemClock.uptimeMillis() + AWAKE;
                    if (shut) App.the.voice.say("Yes?", null); else Leaf.woke("Yes?");
                    continue;
                }
                Leaf.slept();
                if (Instant.over(rest)) continue;
                if (shut) App.the.runner.askLocked(rest); else App.the.runner.ask(rest, true);
                SystemClock.sleep(300); // until the task has begun
            }
            stream.release();
        } catch (IOException | RuntimeException | UnsatisfiedLinkError e) {
            App.the.store.addProblem("wake word", e.getClass().getSimpleName() + " " + (e instanceof RuntimeException ? Store.where((RuntimeException) e) : e.getMessage()));
        } finally {
            close(mic);
            if (spotter != null) spotter.release();
            level = 0;
            Leaf.slept();
        }
    }

    @SuppressLint("MissingPermission") // on() has looked.
    private static AudioRecord open() {
        int least = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        try {
            AudioRecord m = new AudioRecord.Builder().setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
                    .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_IN_MONO).build())
                    .setBufferSizeInBytes(Math.max(least * 2, RATE * 2)).build();
            m.startRecording();
            return m;
        } catch (RuntimeException e) { return null; }
    }

    private static AudioRecord close(AudioRecord m) {
        if (m != null) {
            try { m.stop(); } catch (IllegalStateException e) { /* it never started */ }
            m.release();
        }
        return null;
    }

    private static KeywordSpotterConfig config() throws IOException {
        OnlineTransducerModelConfig t = OnlineTransducerModelConfig.builder().setEncoder(file("encoder.onnx")).setDecoder(file("decoder.onnx")).setJoiner(file("joiner.onnx")).build();
        OnlineModelConfig m = OnlineModelConfig.builder().setTransducer(t).setTokens(file("tokens.txt")).setNumThreads(1).setProvider("cpu").setDebug(false).build();
        return KeywordSpotterConfig.builder().setOnlineModelConfig(m).setKeywordsFile(file("keywords.txt")).build();
    }

    /** The engine reads files, so the model is put next to the app's own once for each version of the app. */
    private static String file(String name) throws IOException {
        File dir = new File(App.the.getNoBackupFilesDir(), "wake-" + BuildConfig.VERSION_NAME), f = new File(dir, name);
        if (f.length() > 0) return f.getPath();
        dir.mkdirs();
        File part = new File(dir, name + ".part");
        try (InputStream in = App.the.getAssets().open("wake/" + name); FileOutputStream out = new FileOutputStream(part)) {
            byte[] b = new byte[65536];
            for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
        }
        if (!part.renameTo(f)) throw new IOException("The wake word model could not be kept.");
        return f.getPath();
    }
}
