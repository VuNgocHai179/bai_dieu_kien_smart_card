package baithuchanh3;

import javacard.framework.*;

/**
 * Bai thuc hanh so 3 - Giao dich tren doi tuong lien tuc (muc 3.2)
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 3"
 * AID: 11 22 33 44 55 00
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class Applet1 extends Applet {

    // Khai bao ma INS trong tieu de cua APDU
    final static byte INS_TRANSACTION = (byte) 0x00;
    final static byte INS_SEND = (byte) 0x01;

    // Khai bao cac doi tuong lien tuc (EEPROM)
    private static byte[] buffer1, buffer2;

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        buffer1 = new byte[10];
        buffer2 = new byte[10];
        for (short i = 0; i < 10; i++) {
            buffer1[i] = (byte) i;
        }
        new Applet1().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        apdu.setIncomingAndReceive();

        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_TRANSACTION:
                JCSystem.beginTransaction();
                for (short i = 0; i < 10; i++) {
                    buffer2[i] = buffer1[i];
                    if (i == (short) 5) {
                        JCSystem.abortTransaction();
                        // Bat dau mot giao dich moi voi i > 5
                        JCSystem.beginTransaction();
                    }
                }
                JCSystem.commitTransaction();
                break;

            case INS_SEND:
                apdu.setOutgoing();
                apdu.setOutgoingLength((short) 10);
                apdu.sendBytesLong(buffer2, (short) 0, (short) 10);
                break;

            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}