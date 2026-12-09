package io.ssscfw.planethome;

import android.content.Context;
import android.content.SharedPreferences;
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
}
