package io.github.defective4.ieee802.param;

import static io.github.defective4.ieee802.util.BitUtils.*;

import io.github.defective4.ieee802.util.BitUtils;

public record ERP(int... flags) {
    public static final int BARKER_PREAMBLE = bv(2);
    public static final int PROTECTION = bv(1);
    public static final int NON_ERP_PRESENT = bv(0);

    public byte[] getData() {
        return new byte[] { 1, BitUtils.combineToByte(flags) };
    }

}
