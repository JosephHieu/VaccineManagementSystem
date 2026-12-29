package vn.tiemchung.common.util;

public final class Chuoi {

    private Chuoi() {
    }

    /** Ô không bắt buộc: chỉ có khoảng trắng thì coi như để trống. */
    public static String boTrong(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }
}
