package com.vishalmeena.sarthi;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;

/**
 * Zoya's Z, whose two strokes are sound waves. It shows what she is doing: still when she rests, with the person's
 * voice when she listens, running on evenly while she works, and with her own voice while she talks. It settles
 * softly into the logo and then stops drawing, so it costs nothing at rest. Without motion it is always the logo.
 */
final class Mark {
    enum Mood { REST, LISTEN, WORK, TALK }

    /** The height of a wave against half the letter, as in the logo. */
    private static final float LOGO = 0.2f;
    private static final double ROUND = 2 * Math.PI;

    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private float tall = LOGO;
    private double run;
    private long last;

    Mark(int color) {
        ink.setColor(color);
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeCap(Paint.Cap.ROUND);
        ink.setStrokeJoin(Paint.Join.ROUND);
    }

    /** Draws it around x, y. True while it still moves and has to be drawn again. */
    boolean draw(Canvas c, float x, float y, float half, Mood mood, float loud) {
        long now = SystemClock.uptimeMillis();
        float dt = last == 0 ? 0.016f : Math.min(0.05f, (now - last) / 1000f);
        last = now;
        boolean moves = Glass.moves(), more = false;
        if (!moves) { tall = LOGO; run = 0; }
        else {
            float want = mood == Mood.REST ? LOGO : mood == Mood.WORK ? 0.26f : 0.1f + 0.5f * Math.max(0, Math.min(1, loud));
            tall += (want - tall) * Math.min(1, dt * 14);
            if (mood == Mood.REST) {
                double home = Math.round(run / ROUND) * ROUND;
                run += (home - run) * Math.min(1, dt * 9);
                more = Math.abs(home - run) > 0.01 || Math.abs(want - tall) > 0.004f;
                if (!more) { run = 0; tall = LOGO; last = 0; }
            } else {
                run += dt * (mood == Mood.TALK ? 9 : mood == Mood.WORK ? 6 : 4);
                more = true;
            }
        }
        path.rewind();
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= 14; i++) {
                float t = i / 14f, px = x - half + 2 * half * t, py = y + side * half * 0.8f - (float) Math.sin(t * ROUND - run) * tall * half;
                if (side < 0 && i == 0) path.moveTo(px, py); else path.lineTo(px, py);
            }
        }
        ink.setStrokeWidth(half * 0.36f);
        c.drawPath(path, ink);
        return more;
    }

    /** The mark in its round coral badge, for the cards and the capsule. */
    static final class Badge extends View {
        private final Paint back = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Mark mark;

        Badge(Context c, int back, int ink) {
            super(c);
            this.back.setColor(back);
            mark = new Mark(ink);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), r = Math.min(w, h) / 2;
            c.drawCircle(w / 2, h / 2, r, back);
            if (mark.draw(c, w / 2, h / 2, r * 0.46f, Leaf.mood(), Leaf.loudness())) postInvalidateOnAnimation();
        }
    }

    /** The microphone button while it is on: a disc that swells with the voice, and breathes a little in silence. */
    static final class Mic extends android.widget.ImageView {
        private final Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG), ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float level;

        Mic(Context c, int color) {
            super(c);
            disc.setColor(color);
            ring.setColor(color);
            ring.setAlpha(60);
        }

        @Override protected void onDraw(Canvas c) {
            float x = getWidth() / 2f, y = getHeight() / 2f, most = Math.min(x, y);
            boolean moves = Glass.moves();
            level += (Leaf.loudness() - level) * 0.25f;
            float breath = moves ? 0.5f + 0.5f * (float) Math.sin(SystemClock.uptimeMillis() / 520.0) : 0.5f;
            c.drawCircle(x, y, most * Math.min(1, 0.86f + 0.05f * breath + 0.14f * level), ring);
            c.drawCircle(x, y, most * 0.82f, disc);
            super.onDraw(c);
            if (moves && isShown()) postInvalidateOnAnimation();
        }
    }
}
