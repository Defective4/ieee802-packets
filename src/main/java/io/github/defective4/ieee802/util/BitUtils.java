package io.github.defective4.ieee802.util;

public class BitUtils {
    private BitUtils() {
    }

    public static int bv(int pos) {
        return 1 << pos;
    }

    public static byte combineToByte(int... elements) {
        byte flags = 0;
        for (int flag : elements) {
            flags |= flag;
        }
        return flags;
    }

    public static int combineToInt(int... elements) {
        int flags = 0;
        for (int flag : elements) {
            flags |= flag;
        }
        return flags;
    }

    public static short combineToShort(int... elements) {
        short flags = 0;
        for (int flag : elements) {
            flags |= flag;
        }
        return flags;
    }
}
