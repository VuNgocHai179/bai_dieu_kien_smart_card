package baithuchanh3;

import javacard.framework.*;

/**
 * Bai thuc hanh so 3 - Bien cuc bo va doi tuong tam thoi trong giao dich (muc 3.3)
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 3"
 * AID: 11 22 33 44 55 01
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class Applet2 extends Applet {

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet2().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        apdu.setIncomingAndReceive();

        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                // Doi tuong lien tuc (EEPROM)
                byte[] buffer1 = new byte[3];
                // Doi tuong tam thoi (RAM)
                byte[] buffer2 = JCSystem.makeTransientByteArray((short) 3, JCSystem.CLEAR_ON_RESET);
                // Bien cuc bo (RAM)
                byte a_local = 0;

                JCSystem.beginTransaction();
                for (byte i = 0; i < 3; i++) {
                    buffer1[i] = (byte) (i + 1);
                    buffer2[i] = (byte) (2 * (byte) (i + 1));
                }
                a_local = 1;
                JCSystem.abortTransaction();

                apdu.setOutgoing();
                apdu.setOutgoingLength((short) 7);
                apdu.sendBytesLong(buffer1, (short) 0, (short) 3);
                apdu.sendBytesLong(buffer2, (short) 0, (short) 3);
                Util.arrayFillNonAtomic(buf, (short) 0, (short) 1, a_local);
                apdu.sendBytes((short) 0, (short) 1);
                break;

            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}