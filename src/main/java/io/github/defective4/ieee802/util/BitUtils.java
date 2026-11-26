package io.github.defective4.ieee802.util;

public class BitUtils {
    private BitUtils() {
    }

    public static int bv(int pos) {
        return 1 << pos;
    }
}
