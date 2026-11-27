package io.github.defective4.ieee802.param;

import static io.github.defective4.ieee802.util.BitUtils.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import io.github.defective4.ieee802.util.BitUtils;

public record HTInformation(int primaryChannel, PrimaryInformationSubset subset1, SecondaryInformationSubset subset2,
        TernaryInformationSubset subset3, RxSchemeSet rxSchemeSet) {
    private static final int LENGTH = 22;

    public record PrimaryInformationSubset(int... flags) {
        public static final int SUPPORTED_CHANNEL_WIDTH = bv(1);
        public static final int RIFS = bv(2);

        public byte asByte() {
            return BitUtils.combineToByte(flags);
        }
    }

    public record SecondaryInformationSubset(int... flags) {
        public short asShort() {
            return combineToShort(flags);
        }
    }

    public record TernaryInformationSubset(int... flags) {
        public static final int DUAL_BEACON = bv(6);
        public static final int DUAL_CTS = bv(7);
        public static final int BEACON_ID = bv(8);
        public static final int LSIG_TXOP_PROTECTION = bv(9);
        public static final int PCO = bv(10);
        public static final int PCO_PHASE = bv(11);

        public short asShort() {
            return combineToShort(flags);
        }
    }

    public record RxSchemeSet(short mask1, long mask2) {
        public static final RxSchemeSet DEFAULT = new RxSchemeSet((short) 0, 0x0000000000000000);
    }

    public byte[] asData() {
        ByteBuffer buffer = ByteBuffer.allocate(LENGTH + 1).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put((byte) LENGTH);
        buffer.put((byte) primaryChannel);
        buffer.put(subset1.asByte());
        buffer.putShort(subset2.asShort());
        buffer.putShort(subset3.asShort());
        buffer.putLong(rxSchemeSet.mask2);
        buffer.putShort(rxSchemeSet.mask1);
        for (int i = 0; i < 6; i++) {
            buffer.put((byte) 0);
        }
        return buffer.array();
    }
}
