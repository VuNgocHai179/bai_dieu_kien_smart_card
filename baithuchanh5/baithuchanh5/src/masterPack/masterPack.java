package masterPack;

import javacard.framework.*;

/**
 * Bai thuc hanh so 5 - Applet chu, cung cap SIO (masterApp trong tai lieu)
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 5"
 * AID: 11 22 33 44 55 05 00 00
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class masterPack extends Applet implements masterInterface {

    private byte[] testArray;

    private masterPack() {
        testArray = new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05 };
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new masterPack().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        apdu.setIncomingAndReceive();

        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    public Shareable getShareableInterfaceObject(AID clientAID, byte parameter) {
        if (parameter != (byte) 0x00) {
            return null;
        }
        return this;
    }

    public short getArray(byte[] buf) {
        short len = (short) testArray.length;
        Util.arrayCopy(testArray, (short) 0, buf, (short) 0, len);
        return len;
    }

    public byte tinhDiem(byte diemToan, byte diemVan) {
        byte diemTB = (byte) ((byte) ((byte) (6 * diemToan) + (byte) (4 * diemVan)) / 10);
        return diemTB;
    }
}