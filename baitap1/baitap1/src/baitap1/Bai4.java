package baitap1;

import javacard.framework.*;

/**
 * Bai 4: Nhap va in thong tin sinh vien
 * AID: 11 22 33 44 55 04
 *
 * @author Vu Ngoc Hai
 */
public class Bai4 extends Applet {

    private static final byte INS_NHAP     = (byte) 0x01;
    private static final byte INS_IN_TATCA = (byte) 0x02;
    private static final byte INS_IN_MASV  = (byte) 0x03;
    private static final byte INS_IN_HOTEN = (byte) 0x04;
    private static final byte INS_IN_NS    = (byte) 0x05;
    private static final byte INS_IN_QUE   = (byte) 0x06;

    private static final short MAX_LEN = (short) 128;
    private byte[] infoBuffer;
    private short infoLen;

    private Bai4() {
        infoBuffer = new byte[MAX_LEN];
        infoLen = 0;
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Bai4().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_NHAP:
                nhapThongTin(apdu);
                break;

            case INS_IN_TATCA:
                if (infoLen == 0) {
                    ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
                }
                Util.arrayCopyNonAtomic(infoBuffer, (short) 0, buf, (short) 0, infoLen);
                apdu.setOutgoingAndSend((short) 0, infoLen);
                break;

            case INS_IN_MASV:
                sendField(apdu, (byte) 0);
                break;
            case INS_IN_HOTEN:
                sendField(apdu, (byte) 1);
                break;
            case INS_IN_NS:
                sendField(apdu, (byte) 2);
                break;
            case INS_IN_QUE:
                sendField(apdu, (byte) 3);
                break;

            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    // Kiem tra Lc truoc, sau do nhan du lieu (co the den thanh nhieu phan)
    private void nhapThongTin(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        short lc = (short) (buf[ISO7816.OFFSET_LC] & 0xFF);
        if (lc > MAX_LEN) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        short recvLen = apdu.setIncomingAndReceive();
        short offset = 0;
        while (recvLen > 0) {
            Util.arrayCopyNonAtomic(buf, ISO7816.OFFSET_CDATA, infoBuffer, offset, recvLen);
            offset += recvLen;
            recvLen = apdu.receiveBytes(ISO7816.OFFSET_CDATA);
        }
        infoLen = offset;
    }

    private void sendField(APDU apdu, byte targetField) {
        if (infoLen == 0) {
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
        }

        byte[] buf = apdu.getBuffer();
        byte currentField = 0;
        short start = 0;
        short end = infoLen;
        boolean foundStart = (targetField == 0);

        for (short i = 0; i < infoLen; i++) {
            if (infoBuffer[i] == (byte) ';') {
                if (currentField == targetField) {
                    end = i;
                    break;
                }
                currentField++;
                if (currentField == targetField) {
                    start = (short) (i + 1);
                    foundStart = true;
                }
            }
        }

        if (!foundStart) {
            ISOException.throwIt(ISO7816.SW_DATA_INVALID);
        }

        short len = (short) (end - start);
        Util.arrayCopyNonAtomic(infoBuffer, start, buf, (short) 0, len);
        apdu.setOutgoingAndSend((short) 0, len);
    }
}