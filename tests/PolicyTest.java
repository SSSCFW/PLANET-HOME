package io.ssscfw.planethome;

public final class PolicyTest {
    static final String G = "com.google.android.inputmethod.latin/.LatinIME";
    static final String S = "com.adamrocker.android.input.simeji/.Simeji";
    static void expect(Object want, Object got) {
        if (!java.util.Objects.equals(want, got)) throw new AssertionError("expected " + want + " but got " + got);
    }
    public static void main(String[] args) {
        expect(G, Policy.choose("com.termux", true, false, true, G, S));
        expect(S, Policy.choose("com.android.chrome", true, false, true, G, S));
        expect(S, Policy.choose("com.miui.home", true, false, true, G, S));
        expect(null, Policy.choose("com.android.systemui", true, false, true, G, S));
        expect(null, Policy.choose("com.google.android.inputmethod.latin", true, true, true, G, S));
        expect(null, Policy.choose("com.android.chrome", false, false, true, G, S));
        expect(null, Policy.choose("com.termux", true, false, false, G, S));
        expect(null, Policy.choose("com.termux", true, false, true, null, S));
        expect(null, Policy.choose("com.termux", true, false, true, G, null));
        expect(null, Policy.choose(null, true, false, true, G, S));
        expect(S, Policy.choose("com.termux.x11", true, false, true, G, S));
        expect(true, Policy.isForegroundSignal(true, false, false));
        expect(true, Policy.isForegroundSignal(false, true, false));
        expect(false, Policy.isForegroundSignal(false, true, true));
        expect(false, Policy.isForegroundSignal(false, false, false));
        System.out.println("15 policy assertions passed");
    }
}
