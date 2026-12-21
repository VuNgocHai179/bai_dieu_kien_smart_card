package baitap1;

import javacard.framework.*;

/**
 * May tinh bo tui: cong, tru, nhan, chia
 * AID: 11 22 33 44 55 00
 *
 * @author Vu Ngoc Hai
 */
public class maytinhbotui extends Applet {

    private static final byte INS_CONG = (byte) 0x01;
    private static final byte INS_TRU  = (byte) 0x02;
    private static final byte INS_NHAN = (byte) 0x03;
    private static final byte INS_CHIA = (byte) 0x04;

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new maytinhbotui().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        short a = (short) (buf[ISO7816.OFFSET_P1] & 0xFF);
        short b = (short) (buf[ISO7816.OFFSET_P2] & 0xFF);
        short result = 0;

        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_CONG:
                result = (short) (a + b);
                break;
            case INS_TRU:
                result = (short) (a - b);
                break;
            case INS_NHAN:
                result = (short) (a * b);
                break;
            case INS_CHIA:
                if (b == 0) {
                    ISOException.throwIt(ISO7816.SW_WRONG_P1P2);
                }
                result = (short) (a / b);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }

        Util.setShort(buf, (short) 0, result);
        apdu.setOutgoingAndSend((short) 0, (short) 2);
    }
}