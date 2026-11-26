package io.github.defective4.ieee802.param;

import static io.github.defective4.ieee802.util.BitUtils.*;

public record ERP(boolean nonERPPresent, boolean protection, boolean barkerPreamble) {
    private static final int BARKER_PREAMBLE = 2;
    private static final int PROTECTION = 1;
    private static final int NON_ERP_PRESENT = 0;

    public byte[] getData() {
        byte flag = 0;
        if (nonERPPresent) {
            flag |= bv(NON_ERP_PRESENT);
        }
        if (protection) {
            flag |= bv(PROTECTION);
        }
        if (barkerPreamble) {
            flag |= bv(BARKER_PREAMBLE);
        }
        return new byte[] { 1, flag };
    }

}
