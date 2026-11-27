package io.github.defective4.ieee802.param;

import static io.github.defective4.ieee802.util.BitUtils.*;

import java.nio.charset.StandardCharsets;

public class TaggedParameters {

    public static final byte DSSS_PARAM_SET = 3;
    public static final byte ERP = 42;
    public static final byte EXTENDED_SUPPORTED_RATES = 50;
    public static final byte HT_CAPABILITIES = 45;
    public static final byte HT_INFO = 61;
    public static final byte RSN_INFO = 48;
    public static final byte SSID = 0;
    public static final byte SUPPORTED_RATES = 1;
    public static final byte TRAFFIC_INDICATION_MAP = 5;

    private TaggedParameters() {
    }

    public static byte createDataRate(int kbps, boolean basic) {
        byte data = basic ? (byte) bv(7) : 0;
        data |= Math.ceilDiv(kbps, 500) & 0b01111111;
        return data;
    }

    public static byte[] createParameterSet(int channel) {
        return new byte[] { 1, (byte) channel };
    }

    public static byte[] createPrefixedString(String str) {
        byte[] data = str.getBytes(StandardCharsets.UTF_8);
        byte[] prefixed = new byte[data.length + 1];
        System.arraycopy(data, 0, prefixed, 1, data.length);
        prefixed[0] = (byte) data.length;
        return prefixed;
    }

    public static byte[] createSupportedDataRates(byte... rates) {
        byte[] array = new byte[rates.length + 1];
        System.arraycopy(rates, 0, array, 1, rates.length);
        array[0] = (byte) rates.length;
        return array;
    }

    public static byte[] createTIM() {
        return new byte[] { 4, 0, 1, 0, 0 };
    }
}
