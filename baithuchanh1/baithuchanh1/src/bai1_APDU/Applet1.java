package bai1_APDU;

import javacard.framework.*;

/**
 * Bai thuc hanh so 1 - Muc 1.3: Tra ve du lieu phan hoi APDU
 * Viet theo code mau trong tai lieu "Co che lam viec cua APDU (bai thuc hanh 1)"
 * AID: 11 22 33 44 55 00 01
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class Applet1 extends Applet {

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet1().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        apdu.setIncomingAndReceive();

        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                // Cach 1: goi lan luot setOutgoing, setOutgoingLength, sendBytes
                short le = apdu.setOutgoing();
                if (le < (short) 2) {
                    ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
                }
                apdu.setOutgoingLength((short) 5);
                apdu.sendBytes((short) 0, (short) 5);
                break;
            case (byte) 0x01:
                // Cach 2: ket hop bang setOutgoingAndSend
                apdu.setOutgoingAndSend((short) 0, (short) 5);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
