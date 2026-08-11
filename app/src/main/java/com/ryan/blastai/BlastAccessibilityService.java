package com.ryan.blastai;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.*;
import android.os.*;
import android.view.accessibility.AccessibilityEvent;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class BlastAccessibilityService extends AccessibilityService {

    private static BlastAccessibilityService instance;
    private static final AtomicBoolean running = new AtomicBoolean(false);
    private final Handler handler = new Handler(Looper.getMainLooper());

    private float boardTop = .12f, boardBottom = .82f;
    private long lastTap = 0;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override public void onDestroy() {
        running.set(false);
        instance = null;
        super.onDestroy();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}

    public static boolean isRunning() {
        return running.get();
    }

    public static void startBot(float top, float bottom) {
        if (instance == null) return;

        instance.boardTop = Math.max(.05f, Math.min(.30f, top));
        instance.boardBottom = Math.max(.65f, Math.min(.95f, bottom));
        running.set(true);
        instance.loop();
    }

    public static void stopBot() {
        running.set(false);
    }

    private void loop() {
        if (!running.get()) return;

        takeScreenshot(0, new TakeScreenshotCallback() {
            @Override public void onSuccess(TakeScreenshotResult result) {
                Bitmap bmp = result.getHardwareBuffer() == null ? null :
                        Bitmap.wrapHardwareBuffer(
                                result.getHardwareBuffer(),
                                result.getColorSpace());

                if (bmp == null) {
                    schedule();
                    return;
                }

                Bitmap copy = bmp.copy(Bitmap.Config.ARGB_8888, false);
                bmp.recycle();
                result.getHardwareBuffer().close();
                analyze(copy);
            }

            @Override public void onFailure(int errorCode) {
                schedule();
            }
        }, new Handler(Looper.getMainLooper()));
    }

    private void analyze(Bitmap screen) {
        int w = screen.getWidth();
        int h = screen.getHeight();

        int left = Math.round(w * .035f);
        int right = Math.round(w * .965f);
        int top = Math.round(h * boardTop);
        int bottom = Math.round(h * boardBottom);

        if (right <= left || bottom <= top) {
            screen.recycle();
            schedule();
            return;
        }

        int cw = (right - left) / 5;
        int ch = (bottom - top) / 8;

        List<Bitmap> crops = new ArrayList<>();

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 5; c++) {
                int x = left + c * cw;
                int y = top + r * ch;
                int padX = Math.max(2, cw / 7);
                int padY = Math.max(2, ch / 7);

                crops.add(Bitmap.createBitmap(
                        screen,
                        x + padX,
                        y + padY,
                        Math.max(1, cw - 2 * padX),
                        Math.max(1, ch - 2 * padY)));
            }
        }

        screen.recycle();
        recognize(crops, new ArrayList<>(), 0, w, h, left, top, cw, ch);
    }

    private void recognize(
            List<Bitmap> crops,
            List<Integer> vals,
            int i,
            int sw, int sh,
            int left, int top, int cw, int ch) {

        if (i >= crops.size()) {
            for (Bitmap b : crops) {
                if (!b.isRecycled()) b.recycle();
            }
            chooseAndTap(vals, sw, sh, left, top, cw, ch);
            return;
        }

        Bitmap b = crops.get(i);
        InputImage image = InputImage.fromBitmap(b, 0);
        TextRecognizer rec =
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        final int idx = i;

        rec.process(image)
                .addOnSuccessListener(result -> {
                    String s = result.getText().replaceAll("[^0-9]", "");
                    int v = parseTile(s);
                    vals.add(v);
                    rec.close();
                    recognize(crops, vals, idx + 1, sw, sh, left, top, cw, ch);
                })
                .addOnFailureListener(e -> {
                    vals.add(0);
                    rec.close();
                    recognize(crops, vals, idx + 1, sw, sh, left, top, cw, ch);
                });
    }

    private int parseTile(String s) {
        if (s.length() == 0) return 0;

        int[] allowed = {512,256,128,64,32,16,8,4,2};

        for (int v : allowed) {
            if (s.contains(String.valueOf(v))) return v;
        }

        try {
            int n = Integer.parseInt(s);
            for (int v : allowed) {
                if (n == v) return v;
            }
        } catch (Exception ignored) {}

        return 0;
    }

    private void chooseAndTap(
            List<Integer> a,
            int sw, int sh,
            int left, int top, int cw, int ch) {

        if (a.size() != 40 || !running.get()) {
            schedule();
            return;
        }

        boolean[] seen = new boolean[40];
        Group best = null;

        for (int i = 0; i < 40; i++) {
            if (a.get(i) <= 0 || seen[i]) continue;

            int value = a.get(i);
            ArrayDeque<Integer> q = new ArrayDeque<>();
            ArrayList<Integer> cells = new ArrayList<>();

            q.add(i);
            seen[i] = true;

            while (!q.isEmpty()) {
                int p = q.remove();
                cells.add(p);

                int r = p / 5;
                int c = p % 5;

                int[] nb = {
                        r > 0 ? p - 5 : -1,
                        r < 7 ? p + 5 : -1,
                        c > 0 ? p - 1 : -1,
                        c < 4 ? p + 1 : -1
                };

                for (int n : nb) {
                    if (n >= 0 && !seen[n] && a.get(n) == value) {
                        seen[n] = true;
                        q.add(n);
                    }
                }
            }

            if (cells.size() >= 2) {
                double score =
                        cells.size() * 1000.0 +
                        value * cells.size() * 2.0;

                double center = 0;
                for (int p : cells) {
                    center += Math.abs((p % 5) - 2);
                }

                score -= center * 2;

                if (best == null || score > best.score) {
                    best = new Group(cells, score);
                }
            }
        }

        if (best == null) {
            schedule();
            return;
        }

        // One tap at the center cell of the selected connected group.
        int target = best.cells.get(best.cells.size() / 2);
        int r = target / 5;
        int c = target % 5;

        float x = left + (c + .5f) * cw;
        float y = top + (r + .5f) * ch;

        long now = System.currentTimeMillis();
        if (now - lastTap < 1100) {
            schedule();
            return;
        }

        lastTap = now;

        Path path = new Path();
        path.moveTo(x, y);

        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(path, 0, 80);

        GestureDescription gesture =
                new GestureDescription.Builder()
                        .addStroke(stroke)
                        .build();

        dispatchGesture(
                gesture,
                new GestureResultCallback() {
                    @Override
                    public void onCompleted(GestureDescription g) {
                        schedule();
                    }

                    @Override
                    public void onCancelled(GestureDescription g) {
                        schedule();
                    }
                },
                handler);
    }

    private void schedule() {
        if (running.get()) {
            handler.postDelayed(this::loop, 1200);
        }
    }

    private static class Group {
        ArrayList<Integer> cells;
        double score;

        Group(ArrayList<Integer> c, double s) {
            cells = c;
            score = s;
        }
    }
}
