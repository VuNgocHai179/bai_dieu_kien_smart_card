package baitap2;

import javacard.framework.*;

/**
 * Bai 2: Nhap, in va xoa thong tin sinh vien (bo dem RAM)
 * AID: 11 22 33 44 55 01
 *
 * @author Vu Ngoc Hai
 */
public class bai2 extends Applet {

    // Dinh nghia cac ma lenh INS
    private static final byte INS_INPUT = (byte) 0x00;
    private static final byte INS_PRINT = (byte) 0x01;

    // Kich thuoc toi da cho bo dem tam (Short APDU toi da 255 byte)
    private static final short MAX_SIZE = (short) 255;

    // Bo dem tam luu tren RAM, tu dong xoa khi deselect Applet
    private byte[] tempBuffer;
    // Do dai du lieu trong tempBuffer, cung luu tren RAM de bi xoa cung luc
    // voi tempBuffer (khi deselect hoac reset the)
    private short[] dataLength;

    private bai2() {
        tempBuffer = JCSystem.makeTransientByteArray(MAX_SIZE, JCSystem.CLEAR_ON_DESELECT);
        dataLength = JCSystem.makeTransientShortArray((short) 1, JCSystem.CLEAR_ON_DESELECT);
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new bai2().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_INPUT:
                inputStudentInfo(apdu);
                break;
            case INS_PRINT:
                printAndClearInfo(apdu);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    // Nhan du lieu (maSV;hotenSV;ngaysinh;quequan) luu vao tempBuffer
    private void inputStudentInfo(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        short lc = (short) (buf[ISO7816.OFFSET_LC] & 0xFF);

        if (lc == 0 || lc > MAX_SIZE) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        short bytesRead = apdu.setIncomingAndReceive();
        short offset = 0;

        while (bytesRead > 0) {
            if ((short) (offset + bytesRead) > MAX_SIZE) {
                ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
            }
            Util.arrayCopyNonAtomic(buf, ISO7816.OFFSET_CDATA, tempBuffer, offset, bytesRead);
            offset += bytesRead;
            bytesRead = apdu.receiveBytes(ISO7816.OFFSET_CDATA);
        }

        dataLength[0] = offset;
    }

    // Gui du lieu ra host va giai phong tempBuffer
    private void printAndClearInfo(APDU apdu) {
        short len = dataLength[0];
        if (len == 0) {
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
        }

        apdu.setOutgoing();
        apdu.setOutgoingLength(len);
        apdu.sendBytesLong(tempBuffer, (short) 0, len);

        // Xoa sach bo dem sau khi in
        Util.arrayFillNonAtomic(tempBuffer, (short) 0, MAX_SIZE, (byte) 0x00);
        dataLength[0] = 0;
    }
}
