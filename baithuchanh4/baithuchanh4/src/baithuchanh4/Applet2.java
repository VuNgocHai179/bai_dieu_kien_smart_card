package baithuchanh4;

import javacard.framework.*;

/**
 * Bai thuc hanh so 4 - Ham tao co tham so cai dat (muc 4.4)
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 4"
 * AID mac dinh: 11 22 33 44 55 01
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class Applet2 extends Applet {

    final static byte SV_ID_LENGTH = (byte) 4;
    private static byte[] diemThi, sinhVien;
    private static byte soLuongMonThi;

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet2(bArray, bOffset, bLength);
    }

    private Applet2(byte[] bArray, short bOffset, byte bLength) {
        byte iLen = bArray[bOffset]; // Do dai AID
        if (iLen == 0) {
            // Dang ky Applet voi JCRE su dung AID mac dinh
            register();
        } else {
            // Dang ky Applet voi JCRE su dung AID trong tham so cai dat
            register(bArray, (short) (bOffset + 1), iLen);
        }

        bOffset = (short) (bOffset + iLen + 1);
        byte cLen = bArray[bOffset]; // Do dai thong tin dieu khien
        bOffset = (short) (bOffset + cLen + 1);
        byte aLen = bArray[bOffset]; // Do dai du lieu Applet
        bOffset = (short) (bOffset + 1);

        // Doc du lieu Applet
        if (aLen != 0) {
            sinhVien = new byte[SV_ID_LENGTH];
            Util.arrayCopy(bArray, bOffset, sinhVien, (short) 0, SV_ID_LENGTH);
            bOffset = (short) (bOffset + SV_ID_LENGTH);
            soLuongMonThi = bArray[bOffset];
        } else {
            // Gia tri mac dinh neu khong truyen tham so
            sinhVien = new byte[] {'S', 'V', '0', '1'};
            soLuongMonThi = (byte) 0x08;
        }

        diemThi = new byte[soLuongMonThi];
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        apdu.setIncomingAndReceive();

        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                // In ra ID cua sinh vien (4 byte) va so luong mon thi (1 byte)
                apdu.setOutgoing();
                apdu.setOutgoingLength((short) 5);
                apdu.sendBytesLong(sinhVien, (short) 0, SV_ID_LENGTH);
                buf[0] = soLuongMonThi;
                apdu.sendBytes((short) 0, (short) 1);
                break;

            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}