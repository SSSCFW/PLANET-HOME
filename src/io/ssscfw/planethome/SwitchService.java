package io.ssscfw.planethome;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import java.util.List;

public final class SwitchService extends AccessibilityService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String foreground;
    private static SwitchService connected;

    @Override protected void onServiceConnected() { connected = this; }

    static boolean restoreSimeji() {
        SwitchService service = connected;
        return service != null && service.select(Ime.find(Ime.enabled(service), Ime.SIMEJI));
    }

    private boolean select(String id) {
        if (id == null) return false;
        try {
            InputMethodInfo current = getSystemService(InputMethodManager.class).getCurrentInputMethodInfo();
            return (current != null && id.equals(current.getId()))
                    || getSoftKeyboardController().switchToInputMethod(id);
        } catch (RuntimeException e) {
            return false;
        }
    }
    private final Runnable update = () -> {
        List<InputMethodInfo> list = Ime.enabled(this);
        String target = Policy.choose(foreground, true, Ime.find(list, foreground) != null,
                Ime.prefs(this).getBoolean(Ime.ENABLED, false),
                Ime.find(list, Ime.GBOARD), Ime.find(list, Ime.SIMEJI));
        if (target != null) select(target);
    };

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                || !Ime.prefs(this).getBoolean(Ime.ENABLED, false)
                || event.getPackageName() == null || event.getClassName() == null) return;
        String pkg = event.getPackageName().toString();
        if ("android".equals(pkg) || "com.android.systemui".equals(pkg)
                || Ime.find(Ime.enabled(this), pkg) != null) return;
        String cls = event.getClassName().toString();
        if (cls.startsWith(".")) cls = pkg + cls;
        if (!isActivity(pkg, cls)) return;
        foreground = pkg;
        handler.removeCallbacks(update);
        handler.postDelayed(update, 100);
    }

    private boolean isActivity(String pkg, String cls) {
        try {
            getPackageManager().getActivityInfo(new ComponentName(pkg, cls), 0);
            return true;
        } catch (PackageManager.NameNotFoundException | SecurityException e) {
            return false;
        }
    }

    @Override public void onInterrupt() { handler.removeCallbacks(update); }

    @Override public void onDestroy() {
        handler.removeCallbacks(update);
        if (connected == this) connected = null;
        super.onDestroy();
    }

    @Override public boolean onUnbind(Intent intent) {
        handler.removeCallbacks(update);
        if (connected == this) connected = null;
        return super.onUnbind(intent);
    }
}
