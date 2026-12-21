package bai1_APDU;

import javacard.framework.*;

/**
 * Bai thuc hanh so 1 - Muc 1.4: Gui du lieu tu cac diem khac nhau va gui phan hoi dai
 * Viet theo code mau trong tai lieu "Co che lam viec cua APDU (bai thuc hanh 1)"
 * AID: 11 22 33 44 55 00 02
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

        byte[] name = { 'N', '.', 'V', '.', 'A', 'N', 'H' };
        byte[] birthday = { 10, 10, 90 };
        short nameLen = (short) name.length;
        short birthdayLen = (short) birthday.length;
        short totalBytes = (short) (nameLen + birthdayLen);

        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                // Cach 2: su dung phuong thuc sendBytesLong
                apdu.setOutgoing();
                apdu.setOutgoingLength(totalBytes);
                apdu.sendBytesLong(name, (short) 0, nameLen);
                apdu.sendBytesLong(birthday, (short) 0, birthdayLen);
                break;
            case (byte) 0x01:
                // Cach 1: su dung phuong thuc sendBytes
                apdu.setOutgoing();
                apdu.setOutgoingLength(totalBytes);
                Util.arrayCopy(name, (short) 0, buf, (short) 0, nameLen);
                apdu.sendBytes((short) 0, nameLen);
                Util.arrayCopy(birthday, (short) 0, buf, (short) 0, birthdayLen);
                apdu.sendBytes((short) 0, birthdayLen);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
