package io.github.defective4.ieee802.packet;

import static io.github.defective4.ieee802.util.BitUtils.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

import io.github.defective4.ieee802.param.TaggedParameter;
import io.github.defective4.ieee802.param.TaggedParameters;
import io.github.defective4.ieee802.util.BitUtils;

public class WirelessManagementPacket {

    public record Capabilities(int... flags) {
        public static int APSD_CAP = bv(11);
        public static int ESS_CAP = bv(0);
        public static int IBSS_CAP = bv(1);
        public static int PRIVACY_CAP = bv(4);
        public static int QoS_CAP = bv(9);
        public static int RADIO_MSMT_CAP = bv(12);
        public static int SHORT_PREAMBLE_CAP = bv(5);
        public static int SHORT_SLOT_TIME_CAP = bv(10);
        public static int SPECTRUM_MGMT_CAP = bv(8);

        public short asShort() {
            return BitUtils.combineToShort(flags);
        }
    }

    private final short capabilities;
    private final MACHeader header;
    private final Map<Byte, List<byte[]>> informationElements;
    private final short interval;
    private final long timestamp;

    public WirelessManagementPacket(MACHeader header, long timestamp, int interval, Capabilities capabilities,
            TaggedParameter... informationElements) {
        this.header = Objects.requireNonNull(header);
        this.timestamp = timestamp;
        this.interval = (short) interval;
        this.capabilities = capabilities.asShort();
        Map<Byte, List<byte[]>> elements = new HashMap<>();
        for (TaggedParameter param : informationElements) {
            elements.computeIfAbsent(param.id(), id -> new ArrayList<>()).add(param.data());
        }
        this.informationElements = Collections.unmodifiableMap(elements);
    }

    public byte[] getData() {
        byte[] hdData = header.getData();
        int size = hdData.length + 12;
        for (Entry<Byte, List<byte[]>> entry : informationElements.entrySet()) {
            for (byte[] data : entry.getValue()) {
                size += data.length + 2;
            }
        }

        ByteBuffer buffer = ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(hdData);
        buffer.putLong(timestamp);
        buffer.putShort(interval);
        buffer.putShort(capabilities);
        informationElements.entrySet().stream().sorted((a, b) -> {
            int a1 = a.getKey();
            if (a1 < 0) {
                a1 += 127;
            }
            int b1 = b.getKey();
            if (b1 < 0) {
                b1 += 127;
            }
            return a1 - b1;
        }).forEach(e -> {
            e.getValue().forEach(data -> {
                if (e.getKey() == TaggedParameters.VENDOR_SPECIFIC_DATA) {
                    System.out.println(HexFormat.ofDelimiter(" ").formatHex(data));
                }
                buffer.put(e.getKey());
                buffer.put((byte) data.length);
                buffer.put(data);
            });
        });
        return buffer.array();
    }
}
