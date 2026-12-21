package baitap1;

import javacard.framework.*;

/**
 * Bai 2: In ho ten va ngay sinh
 * AID: 11 22 33 44 55 02
 *
 * @author Vu Ngoc Hai
 */
public class Bai2 extends Applet {

    private static final byte INS_HOTEN    = (byte) 0x01;
    private static final byte INS_NGAYSINH = (byte) 0x02;
    private static final byte INS_CA_HAI   = (byte) 0x03;

    private static final byte[] HO_TEN = {
        'V', 'u', ' ', 'N', 'g', 'o', 'c', ' ', 'H', 'a', 'i'
    };
    private static final byte[] NGAY_SINH = {
        '1', '7', '/', '0', '9', '/', '2', '0', '0', '4'
    };

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Bai2().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        short len1 = (short) HO_TEN.length;
        short len2 = (short) NGAY_SINH.length;

        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_HOTEN:
                Util.arrayCopyNonAtomic(HO_TEN, (short) 0, buf, (short) 0, len1);
                apdu.setOutgoingAndSend((short) 0, len1);
                break;

            case INS_NGAYSINH:
                Util.arrayCopyNonAtomic(NGAY_SINH, (short) 0, buf, (short) 0, len2);
                apdu.setOutgoingAndSend((short) 0, len2);
                break;

            case INS_CA_HAI:
                Util.arrayCopyNonAtomic(HO_TEN, (short) 0, buf, (short) 0, len1);
                buf[len1] = (byte) ' ';
                buf[(short) (len1 + 1)] = (byte) '-';
                buf[(short) (len1 + 2)] = (byte) ' ';
                Util.arrayCopyNonAtomic(NGAY_SINH, (short) 0, buf, (short) (len1 + 3), len2);
                apdu.setOutgoingAndSend((short) 0, (short) (len1 + 3 + len2));
                break;

            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}