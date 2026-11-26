package io.github.defective4.ieee802.param;

import static io.github.defective4.ieee802.util.BitUtils.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public record HTCapabilities(Info info, AMPDU ampdu, RxSchemeSet rxSchemeSet, ExtendedCapabilities extendedCapabilities,
        TransitBeamForming transitBeamForming, AntennaSelection antennaSelection) {

    public static final int LENGTH = 26;

    public record AntennaSelection(int... flags) {
        public static final AntennaSelection DEFAULT = new AntennaSelection();

        public byte asByte() {
            return combineToByte(flags);
        }
    }

    public record TransitBeamForming(int... flags) {
        public static final TransitBeamForming DEFAULT = new TransitBeamForming();

        public int asInt() {
            return combineToInt(flags);
        }
    }

    public record ExtendedCapabilities(int... flags) {
        public static final int PCO_SUPPORT = bv(0);
        public static final int HIGH_THROUGHPUT = bv(10);
        public static final int REVERSE_DIRECTION_RESPONDER = bv(11);

        public short asShort() {
            return combineToShort(flags);
        }
    }

    public record RxSchemeSet(short mask1, long mask2) {
        public static final RxSchemeSet DEFAULT = new RxSchemeSet((short) 0, 0x000000000000ffff);
    }

    public record AMPDU(byte flags) {
        public static final AMPDU DEFAULT = new AMPDU((byte) 0b00011111);
    }

    public record Info(short flags) {

        public Info(short flags) {
            short masked = flags;
            masked |= bv(2) | bv(3);
            masked |= bv(8);
            this.flags = masked;
        }

        public static final int LDPC = bv(0);
        public static final int SUPPORT_CHANNEL_WIDTH = bv(1);
        // 2-3 Power save 11

        public static final int GREEN_FIELD = bv(4);
        public static final int SHORT_GI_20MHz = bv(5);
        public static final int SHORT_GI_40MHz = bv(6);
        public static final int TX_STBC = bv(7);

        // 8 - 9 RX STBC 01
        public static final int DELAYED_BLOCK_ACK = bv(10);
        public static final int MAX_A_MSDU_LEN = bv(11);

        public static final int DSSS_CCK = bv(12);
        public static final int PSMP = bv(13);
        public static final int FORTY_MHZ_INTOLERANT = bv(14);
        public static final int LSIG_TXOP_PROTECTION = bv(15);

        public static Info fromFlags(int... flags) {
            short f = 0;
            for (int flag : flags) {
                f |= (short) flag;
            }
            return new Info(f);
        }
    }

    public byte[] asData() {
        ByteBuffer buffer = ByteBuffer.allocate(LENGTH + 1).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put((byte) LENGTH);
        buffer.putShort(info.flags);
        buffer.put(ampdu.flags);
        buffer.putLong(rxSchemeSet.mask2);
        buffer.putShort(rxSchemeSet.mask1);
        for (int i = 0; i < 6; i++) {
            buffer.put((byte) 0);
        }
        buffer.putShort(extendedCapabilities.asShort());
        buffer.putInt(transitBeamForming.asInt());
        buffer.put(antennaSelection.asByte());
        return buffer.array();
    }
}
