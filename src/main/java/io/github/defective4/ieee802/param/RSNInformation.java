package io.github.defective4.ieee802.param;

import static io.github.defective4.ieee802.util.BitUtils.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public record RSNInformation(int rsnVersion, CipherSuite groupCipherSuite, CipherSuite[] pairwiseCipherSuites,
        AuthKeyManagement[] keyManagementSuites, RSNCapabilities rsnCapabilities) {
    private static final int BASE_LENGTH = 12;

    public record RSNCapabilities(int... flags) {
        public static final int PRE_AUTH = bv(0);
        public static final int NO_PAIRWISE = bv(1);
        public static final int MANAGEMENT_FRAME_PROTECTION_REQUIRED = bv(6);
        public static final int MANAGEMENT_FRAME_PROTECTION_CAPABLE = bv(7);
        public static final int JOINT_MULTIBAND_RSNA = bv(8);
        public static final int PEERKEY_ENABLED = bv(9);
        public static final int EXTENDED_KEY_ID = bv(13);
        public static final int OCVC = bv(14);

        public short asShort() {
            return combineToShort(flags);
        }
    }

    public record CipherSuite(byte[] oui, byte type) {
        public static byte TYPE_TKIP = 2;
        public static byte TYPE_AES_CMM = 4;
        public static byte[] DEFAULT_OUI = new byte[] { 0x00, 0x0f, (byte) 0xac };

        public CipherSuite(byte[] oui, byte type) {
            if (oui.length != 3) throw new IllegalArgumentException("Cipher suite OUI has to be 3 bytes long");
            this.oui = oui;
            this.type = type;
        }
    }

    public record AuthKeyManagement(byte[] oui, byte type) {
        public static byte TYPE_PSK = 2;
        public static byte[] DEFAULT_OUI = new byte[] { 0x00, 0x0f, (byte) 0xac };

        public AuthKeyManagement(byte[] oui, byte type) {
            if (oui.length != 3) throw new IllegalArgumentException("Auth Key Management OUI has to be 3 bytes long");
            this.oui = oui;
            this.type = type;
        }
    }

    public byte[] asData() {
        int len = BASE_LENGTH + pairwiseCipherSuites.length * 4 + keyManagementSuites.length * 4;
        ByteBuffer buffer = ByteBuffer.allocate(len + 1).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put((byte) len);
        buffer.putShort((short) 1);
        buffer.put(groupCipherSuite.oui);
        buffer.put(groupCipherSuite.type);

        buffer.putShort((short) pairwiseCipherSuites.length);
        for (CipherSuite suite : pairwiseCipherSuites) {
            buffer.put(suite.oui);
            buffer.put(suite.type);
        }

        buffer.putShort((short) keyManagementSuites.length);
        for (AuthKeyManagement suite : keyManagementSuites) {
            buffer.put(suite.oui);
            buffer.put(suite.type);
        }

        buffer.putShort(rsnCapabilities.asShort());

        return buffer.array();
    }
}
