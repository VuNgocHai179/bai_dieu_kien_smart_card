package baithuchanh4;

import javacard.framework.*;

/**
 * Bai thuc hanh so 4 - Ham tao khong tham so, dang ky bang AID mac dinh
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 4"
 * AID mac dinh: 11 22 33 44 55 00
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class Applet1 extends Applet {

    final static byte SO_LUONG_MON_HOC = (byte) 10;
    private byte[] monhoc, diem;

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet1();
    }

    // Ham tao khong tham so
    private Applet1() {
        // Tao mang byte luu tru ID cua mon hoc
        monhoc = new byte[SO_LUONG_MON_HOC];
        // Tao mang byte luu tru diem thi
        diem = new byte[SO_LUONG_MON_HOC];
        // Dang ky Applet voi JCRE bang AID mac dinh
        register();
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}