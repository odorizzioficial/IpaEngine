// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Downloads all of iOS's code ahead, so that apps do not stop for the parts they use first. The
 * lazy store does it ("full start", tools/fwprep/full.go), with or without iOS running; this keeps
 * the app in the foreground meanwhile and shows how far it is. Stopped, it goes on from there the
 * next time. IpaSettingsActivity starts it.
 */
public final class FullIosService extends Service {
    private static final String TAG = "iDroid";
    private static final String START = "dev.idroid.panel.full.START", STOP = "dev.idroid.panel.full.STOP";
    private static final String CHANNEL = "download";
    private static final int NOTIFICATION = 5;
    private static final long LOOK_MS = 1000;

    /** The store's state (files/store.full): bytes of iOS there and wanted, and what it does. */
    static final class State {
        final long done, total;
        final String what;

        State(long done, long total, String what) {
            this.done = done;
            this.total = total;
            this.what = what;
        }

        int permille() {
            return total > 0 ? (int) (done * 1000 / total) : 0;
        }
    }

    private static volatile boolean running;

    private final Handler main = new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock wake;
    private WifiManager.WifiLock wifi;
    private boolean stopping;

    static boolean running() {
        return running;
    }

    // Called by the settings, which are in front: a plain start is allowed.
    static void start(Context c) {
        c.startService(new Intent(c, FullIosService.class).setAction(START));
    }

    static void stop(Context c) {
        c.startService(new Intent(c, FullIosService.class).setAction(STOP));
    }

    /** Whether iOS is here and its parts come from a source. */
    static boolean available(Context c) {
        File home = Kernel.home(c);
        return new File(home, "root").isDirectory() && new File(home, "store.source").exists();
    }

    /** What the store said last, or null. */
    static State state(Context c) {
        try {
            String[] w = new String(Files.readAllBytes(new File(Kernel.home(c), "store.full").toPath()),
                    StandardCharsets.UTF_8).trim().split(" ");
            return w.length == 3 ? new State(Long.parseLong(w[0]), Long.parseLong(w[1]), w[2]) : null;
        } catch (IOException | NumberFormatException e) {
            return null;
        }
    }

    /** Asks the store how much is missing, and starts it if it does not run. Not on the main thread. */
    static State measure(Context c) {
        return tell(c, "full size") ? state(c) : null;
    }

    private static boolean tell(Context c, String request) {
        File home = Kernel.home(c);
        LazyStore.start(c, new File(home, "root"));
        try {
            return WebParts.send(new File(home, "store.sock"), request, 60_000);
        } catch (IOException e) {
            Log.w(TAG, "cannot ask the lazy store: " + request, e);
            return false;
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(AppLanguage.wrap(base));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || STOP.equals(intent.getAction())) {
            if (running) {
                stopping = true;
                ask("full stop");
            } else {
                stopSelf();
            }
            return START_NOT_STICKY;
        }
        stopping = false;
        if (running) {
            ask("full start");
            return START_NOT_STICKY;
        }
        running = true;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                startForeground(NOTIFICATION, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            else
                startForeground(NOTIFICATION, notification());
        } catch (RuntimeException e) {
            Log.w(TAG, "all of iOS: not let into the foreground", e);
        }
        wake = getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "IpaEngine:full");
        wake.acquire();
        wifi = getSystemService(WifiManager.class).createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "IpaEngine:full");
        wifi.acquire();
        new Thread(() -> {
            boolean started = tell(this, "full start");
            main.post(() -> {
                if (started) look.run();
                else finished();
            });
        }, "full ios").start();
        return START_NOT_STICKY;
    }

    private void ask(String request) {
        new Thread(() -> tell(this, request), "full ios").start();
    }

    private final Runnable look = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            State s = state(FullIosService.this);
            // The store ends with iOS's Stop: what it wrote last stays, and this ends too.
            if (s == null || !s.what.equals("running") || !LazyStore.running()) {
                finished();
                return;
            }
            getSystemService(NotificationManager.class).notify(NOTIFICATION, notification());
            main.postDelayed(this, LOOK_MS);
        }
    };

    private void finished() {
        main.removeCallbacks(look);
        running = false;
        if (wake != null && wake.isHeld()) wake.release();
        if (wifi != null && wifi.isHeld()) wifi.release();
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    // Android 15 and later limit how long a dataSync service runs in the background.
    @Override
    public void onTimeout(int startId, int fgsType) {
        ask("full stop");
        finished();
    }

    private Notification notification() {
        getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,
                getString(R.string.notification_channel), NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, IpaSettingsActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop = PendingIntent.getService(this, 2,
                new Intent(this, FullIosService.class).setAction(STOP), PendingIntent.FLAG_IMMUTABLE);
        State s = state(this);
        boolean known = s != null && s.what.equals("running");
        return new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_launcher_monochrome)
                .setContentTitle(getString(R.string.full_title))
                .setContentText(stopping ? getString(R.string.full_pausing) : known ? line(this, s)
                        : getString(R.string.setup_ios_preparing))
                .setProgress(1000, known ? s.permille() : 0, !known)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(open)
                .addAction(new Notification.Action.Builder(
                        Icon.createWithResource(this, R.drawable.ic_launcher_monochrome),
                        getString(R.string.setup_ios_pause), stop).build())
                .build();
    }

    static String line(Context c, State s) {
        return c.getString(R.string.fetch_progress, s.permille() / 10, String.valueOf(s.done / 1_000_000),
                String.valueOf(s.total / 1_000_000));
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
