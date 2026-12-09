package io.ssscfw.planethome;
final class Policy {
    static String choose(String pkg, boolean activity, boolean keyboard, boolean enabled, String g, String s) {
        if (pkg == null || pkg.isEmpty() || !enabled || !activity || keyboard
                || "com.android.systemui".equals(pkg) || "android".equals(pkg) || g == null || s == null) {
            return null;
        }
        return "com.termux".equals(pkg) ? g : s;
    }
}
