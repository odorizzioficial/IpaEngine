// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Shows the page the iOS app signs in on in Chrome, in app mode, and gives the app the address the
 * page ends on. guest/board/ipa-back.c writes the request to /private/var/idroid/open-login: its
 * number, the scheme of that address, and the page, a line each. The answer goes into login-done:
 * the number and the address, or no address when there is none. Chrome's Auth Tab gives the address
 * back to this activity alone (androidx.browser's AuthTabIntent, whose extras these are). Main thread.
 */
final class AppLogin {
    static final int REQUEST = 0x4c47;
    private static final long LOOK_MS = 300;
    private static final long OLD_MS = 30_000;  // an earlier run's request
    private static final long MAX_BYTES = 64 << 10;
    private static final String CHROME = "com.android.chrome";

    private static String number;  // of the page that is open, or null; the activity may be made again meanwhile

    private final Activity activity;
    private final File request, done;
    private final Handler main = new Handler(Looper.getMainLooper());

    AppLogin(Activity a) {
        activity = a;
        File dir = new File(Kernel.home(a), "root/private/var/idroid");
        request = new File(dir, "open-login");
        done = new File(dir, "login-done");
    }

    /** Opens the pages the app asks for, until stop. */
    void start() {
        stop();
        main.post(look);
    }

    void stop() {
        main.removeCallbacks(look);
    }

    private final Runnable look = new Runnable() {
        @Override
        public void run() {
            main.postDelayed(this, LOOK_MS);
            if (request.exists()) open();
        }
    };

    private void open() {
        String[] lines = {};
        long age = System.currentTimeMillis() - request.lastModified();
        try {
            if (age < OLD_MS && request.length() <= MAX_BYTES)
                lines = new String(Files.readAllBytes(request.toPath()), StandardCharsets.UTF_8).split("\n");
        } catch (IOException e) {
            Log.w("iDroid", "cannot read the app's sign-in", e);
        }
        request.delete();
        if (lines.length != 3 || !lines[0].matches("[0-9]{1,18}")) return;
        number = lines[0];
        Uri page = Uri.parse(lines[2]);
        if (!"https".equalsIgnoreCase(page.getScheme()) || !lines[1].matches("[A-Za-z][A-Za-z0-9+.-]*")) {
            answer(null);
            return;
        }
        Bundle session = new Bundle();
        session.putBinder("android.support.customtabs.extra.SESSION", null);  // what makes it a tab of ours
        Intent tab = new Intent(Intent.ACTION_VIEW, page.normalizeScheme()).setPackage(CHROME).putExtras(session)
                .putExtra("androidx.browser.auth.extra.LAUNCH_AUTH_TAB", true)
                .putExtra("androidx.browser.auth.extra.REDIRECT_SCHEME", lines[1]);
        try {
            activity.startActivityForResult(tab, REQUEST);
        } catch (ActivityNotFoundException | SecurityException e) {
            Log.w("iDroid", "no Chrome for the app's sign-in", e);
            answer(null);
        }
    }

    /** Chrome's page is gone; `data` has the address if it came to one. */
    void result(int code, Intent data) {
        Uri address = code == Activity.RESULT_OK && data != null ? data.getData() : null;
        Log.i("iDroid", "the app's sign-in: result " + code + (address == null ? ", no address" : ""));  // never the address
        answer(address == null ? null : address.toString());
    }

    private void answer(String address) {
        if (number == null) return;
        String text = number + "\n" + (address == null ? "" : address);
        number = null;
        File part = new File(done.getPath() + ".part");
        try {
            Files.write(part.toPath(), text.getBytes(StandardCharsets.UTF_8));
            Files.move(part.toPath(), done.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Log.w("iDroid", "cannot answer the app's sign-in", e);
        }
    }
}
