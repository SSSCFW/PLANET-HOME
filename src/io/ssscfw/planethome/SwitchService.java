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
                || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();
        if ("android".equals(pkg) || "com.android.systemui".equals(pkg)
                || Ime.find(Ime.enabled(this), pkg) != null) return;
        CharSequence name = event.getClassName();
        String cls = name == null ? "" : name.toString();
        if (cls.startsWith(".")) cls = pkg + cls;
        boolean activity = !cls.isEmpty() && isActivity(pkg, cls);
        int paneFlags = AccessibilityEvent.CONTENT_CHANGE_TYPE_PANE_TITLE
                | AccessibilityEvent.CONTENT_CHANGE_TYPE_PANE_APPEARED
                | AccessibilityEvent.CONTENT_CHANGE_TYPE_PANE_DISAPPEARED;
        boolean paneChange = (event.getContentChangeTypes() & paneFlags) != 0;
        // Some windows identify a view rather than their owning Activity.
        // Accept those only for launchable apps, not keyboard or transient panes.
        if (!Policy.isForegroundSignal(activity, !activity && !paneChange && isLaunchable(pkg),
                paneChange)) return;
        foreground = pkg;
        handler.removeCallbacks(update);
        handler.postDelayed(update, 100);
    }

    private boolean isLaunchable(String pkg) {
        PackageManager pm = getPackageManager();
        if (pm.getLaunchIntentForPackage(pkg) != null) return true;
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(pkg);
        return !pm.queryIntentActivities(home, 0).isEmpty();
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
