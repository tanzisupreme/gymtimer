package redline.util;

/** Piccole funzioni di formattazione (tempi e testo HTML). */
public final class Format {
    private Format() {}

    /** mm:ss */
    public static String mmss(int totalSec) {
        int m = totalSec / 60, s = totalSec % 60;
        return (m < 10 ? "0" : "") + m + ":" + (s < 10 ? "0" : "") + s;
    }

    /** formato leggibile: 45s, 2 min, 1:30 */
    public static String human(int sec) {
        if (sec < 60) return sec + "s";
        if (sec % 60 == 0) return (sec / 60) + " min";
        return (sec / 60) + ":" + (sec % 60 < 10 ? "0" : "") + (sec % 60);
    }

    /** Rende sicuro un testo da inserire dentro una label HTML. */
    public static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
