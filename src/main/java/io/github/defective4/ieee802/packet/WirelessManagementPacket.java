package io.github.defective4.ieee802.packet;

import static io.github.defective4.ieee802.util.BitUtils.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

public class WirelessManagementPacket {
    public static short APSD_CAP = (short) bv(11);
    public static short ESS_CAP = (short) bv(0);
    public static short IBSS_CAP = (short) bv(1);
    public static short PRIVACY_CAP = (short) bv(4);

    public static short QoS_CAP = (short) bv(9);

    public static short RADIO_MSMT_CAP = (short) bv(12);
    public static short SHORT_PREAMBLE_CAP = (short) bv(5);
    public static short SHORT_SLOT_TIME_CAP = (short) bv(10);
    public static short SPECTRUM_MGMT_CAP = (short) bv(8);

    private final short capabilities;
    private final MACHeader header;
    private final Map<Byte, byte[]> informationElements;
    private final short interval;
    private final long timestamp;

    public WirelessManagementPacket(MACHeader header, long timestamp, int interval, int capabilities,
            Map<Byte, byte[]> informationElements) {
        this.header = Objects.requireNonNull(header);
        this.timestamp = timestamp;
        this.interval = (short) interval;
        this.capabilities = (short) capabilities;
        this.informationElements = Map.copyOf(informationElements);
    }

    public byte[] getData() {
        byte[] hdData = header.getData();
        int size = hdData.length + 12;
        for (Entry<Byte, byte[]> entry : informationElements.entrySet()) {
            size += entry.getValue().length + 1;
        }

        ByteBuffer buffer = ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
        buffer.put(hdData);
        buffer.putLong(timestamp);
        buffer.putShort(interval);
        buffer.putShort(capabilities);
        informationElements.entrySet().stream().sorted((a, b) -> a.getKey() - b.getKey()).forEach(e -> {
            buffer.put(e.getKey());
            buffer.put(e.getValue());
        });
        return buffer.array();
    }
}
