package baitap2;

import javacard.framework.*;

/**
 * Bai 1: Kiem tra ma PIN va dem so lan nhap sai
 * AID: 11 22 33 44 55 00
 *
 * @author Vu Ngoc Hai
 */
public class bai1 extends Applet {

    // Dinh nghia cac ma lenh INS
    private static final byte INS_VERIFY_PIN = (byte) 0x00;
    private static final byte INS_GET_COUNTER = (byte) 0x01;

    // Ma loi tra ve khi sai PIN
    private static final short SW_VERIFICATION_FAILED = (short) 0x6300;

    // Ma PIN mac dinh: 01 02 03 04 (4 bytes)
    private static final byte[] DEFAULT_PIN = {
        (byte) 0x01, (byte) 0x02, (byte) 0x03, (byte) 0x04
    };

    // Bien thuoc tinh cua Applet mac dinh duoc luu trong EEPROM (Persistent)
    // nen gia tri se khong bi mat khi reset the hoac mat nguon
    private byte wrongTryCounter;

    private bai1() {
        wrongTryCounter = 0;
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new bai1().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_VERIFY_PIN:
                verifyPin(apdu);
                break;
            case INS_GET_COUNTER:
                getWrongTryCounter(apdu);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private void verifyPin(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        short bytesRead = apdu.setIncomingAndReceive();

        boolean isMatch = false;
        if (bytesRead == (short) DEFAULT_PIN.length) {
            if (Util.arrayCompare(buf, ISO7816.OFFSET_CDATA, DEFAULT_PIN, (short) 0, (short) DEFAULT_PIN.length) == 0) {
                isMatch = true;
            }
        }

        if (isMatch) {
            wrongTryCounter = 0;
        } else {
            wrongTryCounter++;
            ISOException.throwIt(SW_VERIFICATION_FAILED);
        }
    }

    private void getWrongTryCounter(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        buf[0] = wrongTryCounter;
        apdu.setOutgoingAndSend((short) 0, (short) 1);
    }
}
