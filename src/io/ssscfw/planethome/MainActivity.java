package io.ssscfw.planethome;

import android.app.Activity;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.accessibility.AccessibilityManager;
import android.view.inputmethod.InputMethodInfo;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

public final class MainActivity extends Activity {
    private static final String GRANT = "adb -d shell pm grant io.ssscfw.planethome android.permission.WRITE_SECURE_SETTINGS";
    private int ink, muted, line, panel, accent;
    private Row keyboards, access, permission;
    private Switch toggle;
    private boolean ready;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int background = c(dark ? "#121715" : "#F4F6F2");
        ink = c(dark ? "#E7F1E9" : "#17241E");
        muted = c(dark ? "#A6B9AC" : "#4D6557");
        line = c(dark ? "#34453B" : "#DAE4DA");
        panel = c(dark ? "#1D2822" : "#FFFFFF");
        accent = c(dark ? "#A5D9B6" : "#246244");
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller != null) {
            int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            controller.setSystemBarsAppearance(dark ? 0 : mask, mask);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(background);
        scroll.setFillViewport(true);
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            v.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
        setContentView(scroll);
        scroll.requestApplyInsets();

        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(outer);
        LinearLayout body = new LinearLayout(this) {
            @Override protected void onMeasure(int w, int h) {
                int size = Math.min(View.MeasureSpec.getSize(w), dp(560));
                super.onMeasure(View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY), h);
            }
        };
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(24), dp(36), dp(24), dp(28));
        outer.addView(body, new LinearLayout.LayoutParams(-1, -2));

        TextView title = label("PLANET-HOME", 31, ink);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setLetterSpacing(-0.035f);
        body.addView(title);
        TextView summary = label("Termux：Gboard　その他：Simeji", 14, muted);
        summary.setPadding(0, dp(6), 0, dp(24));
        body.addView(summary);

        LinearLayout stack = new LinearLayout(this);
        stack.setOrientation(LinearLayout.VERTICAL);
        stack.setBackground(shape(panel));
        stack.setClipToOutline(true);
        body.addView(stack, new LinearLayout.LayoutParams(-1, -2));

        toggle = new Switch(this);
        toggle.setText("自動切替");
        toggle.setTextSize(17);
        toggle.setTextColor(ink);
        toggle.setMinHeight(dp(62));
        toggle.setPadding(dp(18), 0, dp(17), 0);
        ColorStateList thumb = new ColorStateList(new int[][] {new int[] {android.R.attr.state_checked}, new int[] {}},
                new int[] {accent, muted});
        toggle.setThumbTintList(thumb);
        toggle.setOnClickListener(v -> {
            boolean active = isActive();
            if (active) {
                Ime.prefs(this).edit().putBoolean(Ime.ENABLED, false).apply();
                if (!Ime.restore(this)) toast("キーボード設定からSimejiに戻してください");
            } else if (ready) {
                if (Ime.restore(this)) Ime.prefs(this).edit().putBoolean(Ime.ENABLED, true).apply();
                else toast("Simejiに切り替えられません");
            }
            refresh();
        });
        stack.addView(toggle, new LinearLayout.LayoutParams(-1, -2));
        divider(stack);
        keyboards = new Row(stack, "キーボード", () -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        divider(stack);
        access = new Row(stack, "ユーザー補助", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        divider(stack);
        permission = new Row(stack, "ADB権限", () -> {
            getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("ADB", GRANT));
            toast("ADBコマンドをコピーしました");
        });
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private void refresh() {
        List<InputMethodInfo> list = Ime.enabled(this);
        boolean g = Ime.find(list, Ime.GBOARD) != null;
        boolean s = Ime.find(list, Ime.SIMEJI) != null;
        boolean adb = Ime.allowed(this);
        boolean service = false;
        for (AccessibilityServiceInfo entry : getSystemService(AccessibilityManager.class)
                .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            if (getPackageName().equals(entry.getResolveInfo().serviceInfo.packageName)) {
                service = true;
                break;
            }
        }
        ready = g && s && adb && service;
        toggle.setChecked(isActive());
        toggle.setEnabled(ready || isActive());
        keyboards.status(g && s ? "設定済み" : !g && !s ? "未設定" : g ? "Simeji未設定" : "Gboard未設定");
        access.status(service ? "有効" : "未設定");
        permission.status(adb ? "許可済み" : "コマンドをコピー");
    }

    private boolean isActive() { return Ime.prefs(this).getBoolean(Ime.ENABLED, false); }

    private final class Row {
        final LinearLayout host;
        final TextView value;
        final String name;
        Row(LinearLayout parent, String name, Runnable click) {
            this.name = name;
            host = new LinearLayout(MainActivity.this);
            host.setGravity(Gravity.CENTER_VERTICAL);
            host.setMinimumHeight(dp(57));
            host.setPadding(dp(18), dp(9), dp(17), dp(9));
            host.setBackground(new RippleDrawable(ColorStateList.valueOf(0x26268355), null, shape(Color.WHITE)));
            TextView heading = label(name, 16, ink);
            host.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
            value = label("", 13, muted);
            value.setGravity(Gravity.END);
            host.addView(value);
            host.setOnClickListener(v -> click.run());
            host.setFocusable(true);
            heading.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            value.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            parent.addView(host, new LinearLayout.LayoutParams(-1, -2));
        }
        void status(String status) {
            value.setText(status);
            host.setContentDescription(name + "：" + status);
        }
    }

    private void divider(LinearLayout parent) {
        View v = new View(this);
        v.setBackgroundColor(line);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 1);
        p.setMargins(dp(18), 0, dp(18), 0);
        parent.addView(v, p);
    }

    private TextView label(String value, int sp, int textColor) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(textColor);
        return t;
    }

    private GradientDrawable shape(int fill) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(16));
        return d;
    }

    private void toast(String value) { Toast.makeText(this, value, Toast.LENGTH_SHORT).show(); }
    private static int c(String value) { return Color.parseColor(value); }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
