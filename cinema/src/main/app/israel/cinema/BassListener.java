package app.israel.cinema;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.audiofx.Visualizer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Listens to the phone's sound output, never the microphone, and reports bass hits. Android files
 * reading the output under the microphone permission, so without it this stays off.
 */
final class BassListener {
    static final int BARS = 24;
    private static final String TAG = "IsraelCinema";
    private static final long STEP_MS = 20;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Consumer<BassDetector.Hit> listener;
    private final double[] spectrum = new double[BARS];
    final BassDetector detector = new BassDetector();
    /** The spectrum for the Hub's visualizer, 0..1. */
    final float[] bars = new float[BARS];
    /** Why it can't listen, or null. */
    volatile String problem;
    private volatile Thread thread;
    private volatile boolean resetAsked;

    BassListener(Consumer<BassDetector.Hit> listener) {
        this.listener = listener;
    }

    static boolean allowed(Context context) {
        return context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    boolean listening() {
        return thread != null;
    }

    void songChanged() {
        resetAsked = true;
    }

    void start() {
        if (thread != null) return;
        Thread next = new Thread(this::listen, "Israel Cinema bass");
        next.setDaemon(true);
        thread = next;
        next.start();
    }

    void stop() {
        Thread current = thread;
        thread = null;
        if (current != null) current.interrupt();
    }

    private void listen() {
        Thread self = Thread.currentThread();
        Visualizer visualizer = null;
        try {
            visualizer = new Visualizer(0); // 0 is everything the phone plays
            visualizer.setEnabled(false);
            int[] sizes = Visualizer.getCaptureSizeRange();
            int size = Math.max(sizes[0], Math.min(1024, sizes[1]));
            visualizer.setCaptureSize(size);
            // The shape comes scaled to fill 8 bits, so a low volume loses nothing; the loudness comes apart.
            visualizer.setScalingMode(Visualizer.SCALING_MODE_NORMALIZED);
            visualizer.setMeasurementMode(Visualizer.MEASUREMENT_MODE_PEAK_RMS);
            visualizer.setEnabled(true);
            problem = null;
            float bin = visualizer.getSamplingRate() / 1000f / size;
            byte[] fft = new byte[size];
            Visualizer.MeasurementPeakRms loudness = new Visualizer.MeasurementPeakRms();
            while (thread == self) {
                long started = SystemClock.uptimeMillis();
                if (resetAsked) {
                    resetAsked = false;
                    detector.reset();
                }
                if (visualizer.getFft(fft) == Visualizer.SUCCESS
                        && visualizer.getMeasurementPeakRms(loudness) == Visualizer.SUCCESS) {
                    read(fft, bin, loudness.mRms, started);
                }
                long left = STEP_MS - (SystemClock.uptimeMillis() - started);
                if (left > 0) Thread.sleep(left);
            }
        } catch (InterruptedException stopped) {
            // stop() was called.
        } catch (RuntimeException | UnsatisfiedLinkError e) {
            Log.w(TAG, "Can't listen to the bass", e);
            problem = "This phone won't share its sound output";
            if (thread == self) thread = null;
        } finally {
            if (visualizer != null) visualizer.release();
            Arrays.fill(bars, 0);
        }
    }

    private void read(byte[] fft, float bin, int millibels, long now) {
        double bass = 0;
        double mid = 0;
        double all = 0;
        Arrays.fill(spectrum, 0);
        for (int k = 1; k < fft.length / 2; k++) {
            double power = fft[2 * k] * fft[2 * k] + fft[2 * k + 1] * fft[2 * k + 1];
            float hertz = k * bin;
            all += power;
            if (hertz <= 160) bass += power;
            else if (hertz <= 2000) mid += power;
            int bar = (int) (Math.log(hertz / 40) / Math.log(12_000 / 40.0) * BARS);
            if (hertz >= 40 && bar < BARS) spectrum[bar] = Math.max(spectrum[bar], power);
        }
        double rms = millibels <= -9000 ? 0 : Math.pow(10, millibels / 2000.0);
        double scale = all <= 0 ? 0 : rms / Math.sqrt(all);
        for (int i = 0; i < BARS; i++) bars[i] = Math.max(level(spectrum[i], scale * 2.2), bars[i] * .86f);
        BassDetector.Hit hit = detector.push(now, level(bass, scale), level(mid, scale));
        if (hit != null) main.post(() -> listener.accept(hit));
    }

    private static float level(double power, double scale) {
        return (float) Math.min(1, Math.sqrt(Math.sqrt(power) * scale));
    }
}
