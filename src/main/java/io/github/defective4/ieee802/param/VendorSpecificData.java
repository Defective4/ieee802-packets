package io.github.defective4.ieee802.param;

public record VendorSpecificData(byte[] oui, int ouiType, byte[] data) {
    public VendorSpecificData(byte[] oui, int ouiType, byte[] data) {
        if (oui.length != 3)
            throw new IllegalArgumentException("Vendor Specific Data OUI length has to be 3 bytes long");
        this.oui = oui;
        this.ouiType = ouiType;
        this.data = data;
    }

    public byte[] asData() {
        byte[] data = new byte[oui.length + 1 + this.data.length];
        System.arraycopy(oui, 0, data, 0, oui.length);
        data[3] = (byte) ouiType;
        System.arraycopy(this.data, 0, data, 4, this.data.length);
        return data;
    }
}
