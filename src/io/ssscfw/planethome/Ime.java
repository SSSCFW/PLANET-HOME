package io.ssscfw.planethome;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import java.util.List;

final class Ime {
    static final String GBOARD = "com.google.android.inputmethod.latin";
    static final String SIMEJI = "com.adamrocker.android.input.simeji";
    static final String ENABLED = "enabled";
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("switch", Context.MODE_PRIVATE); }
    static List<InputMethodInfo> enabled(Context c) {
        return c.getSystemService(InputMethodManager.class).getEnabledInputMethodList();
    }
    static String find(List<InputMethodInfo> list, String pkg) {
        for (InputMethodInfo i : list) if (pkg.equals(i.getPackageName())) return i.getId();
        return null;
    }
    static boolean allowed(Context c) {
        return c.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED;
    }
    static boolean select(Context c, String id) {
        if (id == null || !allowed(c)) return false;
        try {
            String current = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
            return id.equals(current) || Settings.Secure.putString(c.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD, id);
        } catch (SecurityException e) {
            return false;
        }
    }
    static boolean restore(Context c) { return select(c, find(enabled(c), SIMEJI)); }
}
