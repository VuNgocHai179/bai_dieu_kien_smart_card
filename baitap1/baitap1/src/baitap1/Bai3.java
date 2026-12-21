package baitap1;

import javacard.framework.*;

/**
 * Bai 3: Tinh dien tich hinh vuong, hinh chu nhat
 * AID: 11 22 33 44 55 03
 *
 * @author Vu Ngoc Hai
 */
public class Bai3 extends Applet {

    private static final byte INS_HINH_VUONG    = (byte) 0x01;
    private static final byte INS_HINH_CHU_NHAT = (byte) 0x02;

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Bai3().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        short a = (short) (buf[ISO7816.OFFSET_P1] & 0xFF);
        short b = (short) (buf[ISO7816.OFFSET_P2] & 0xFF);
        short dienTich = 0;

        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_HINH_VUONG:
                dienTich = (short) (a * a);
                break;

            case INS_HINH_CHU_NHAT:
                dienTich = (short) (a * b);
                break;

            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }

        Util.setShort(buf, (short) 0, dienTich);
        apdu.setOutgoingAndSend((short) 0, (short) 2);
    }
}