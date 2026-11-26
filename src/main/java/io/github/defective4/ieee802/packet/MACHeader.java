package io.github.defective4.ieee802.packet;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Objects;

public record MACHeader(FrameControl frameControl, int duration, byte[] addr1, byte[] addr2, byte[] addr3,
        SequenceControl sequence) {

    public static MACHeader createBroadcastHeader(FrameControl frameControl, byte[] bssid, SequenceControl sequence) {
        byte[] bcast = new byte[6];
        Arrays.fill(bcast, (byte) 0xff);
        return new MACHeader(frameControl, 0, bcast, bssid, bssid, sequence);
    }

    public static class FrameControl {
        public static final FrameControl FRAME_BEACON = new FrameControl(0b1000);
        private final int subtype;

        private FrameControl(int subtype) {
            this.subtype = subtype;
        }

        public short asShort() {
            return (short) (subtype << 4);
        }
    }

    public record SequenceControl(int fragment, int seq) {
        public short asShort() {
            short ctl = (short) (fragment & 0x0f);
            ctl |= (seq & 0xfff) << 4;
            return ctl;
        }
    }

    private static final int HEADER_LEN = 24;

    public MACHeader(FrameControl frameControl, int duration, byte[] addr1, byte[] addr2, byte[] addr3,
            SequenceControl sequence) {
        if (addr1.length != 6 || addr2.length != 6 || addr3.length != 6)
            throw new IllegalArgumentException("MAC addresses have to be 6 bytes long");
        this.frameControl = Objects.requireNonNull(frameControl);
        this.duration = duration;
        this.addr1 = addr1;
        this.addr2 = addr2;
        this.addr3 = addr3;
        this.sequence = Objects.requireNonNull(sequence);
    }

    public static byte[] createMACAddress(String hex) {
        return HexFormat.ofDelimiter(":").parseHex(hex);
    }

    public byte[] getData() {
        ByteBuffer buffer = ByteBuffer.allocate(HEADER_LEN).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putShort(frameControl.asShort());
        buffer.putShort((short) duration);
        buffer.put(addr1);
        buffer.put(addr2);
        buffer.put(addr3);
        buffer.putShort(sequence.asShort());

        return buffer.array();
    }
}
