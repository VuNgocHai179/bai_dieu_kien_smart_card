package baitap1;

import javacard.framework.*;

/**
 * Bai 1: In chuoi "Xin chao, KMA"
 * AID: 11 22 33 44 55 01
 *
 * @author Vu Ngoc Hai
 */
public class Bai1 extends Applet {

    private static final byte INS_IN_CHUOI = (byte) 0x01;
    private static final byte[] MSG = {
        'X', 'i', 'n', ' ', 'c', 'h', 'a', 'o', ',', ' ', 'K', 'M', 'A'
    };

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Bai1().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_IN_CHUOI:
                short len = (short) MSG.length;
                Util.arrayCopyNonAtomic(MSG, (short) 0, buf, (short) 0, len);
                apdu.setOutgoingAndSend((short) 0, len);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}