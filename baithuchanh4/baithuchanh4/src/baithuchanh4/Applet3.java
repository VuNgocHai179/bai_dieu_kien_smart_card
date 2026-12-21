package baithuchanh4;

import javacard.framework.*;

/**
 * Bai thuc hanh so 4 - Bai tap 4.5: Luu diem thi sinh vien (nhap, in, sua, xoa)
 * AID mac dinh: 11 22 33 44 55 02
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class Applet3 extends Applet {

    // Dinh nghia ma lenh INS
    private static final byte INS_GET_INFO  = (byte) 0x00; // In ID sinh vien va so mon thi
    private static final byte INS_NHAP_DIEM = (byte) 0x01; // Nhap diem: [ID_mon, diem]
    private static final byte INS_IN_DIEM   = (byte) 0x02; // In tat ca diem da nhap
    private static final byte INS_SUA_DIEM  = (byte) 0x03; // Sua diem: [ID_mon, diem_moi]
    private static final byte INS_XOA_DIEM  = (byte) 0x04; // Xoa diem: [ID_mon]

    private static final byte SV_ID_LENGTH = (byte) 4;

    private byte[] sinhVien;
    private byte soLuongMonThi;
    private byte[] diemThi;
    private short soMonDaNhap;

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet3(bArray, bOffset, bLength);
    }

    private Applet3(byte[] bArray, short bOffset, byte bLength) {
        byte iLen = bArray[bOffset];
        if (iLen == 0) {
            register();
        } else {
            register(bArray, (short) (bOffset + 1), iLen);
        }

        bOffset = (short) (bOffset + iLen + 1);
        byte cLen = bArray[bOffset];
        bOffset = (short) (bOffset + cLen + 1);
        byte aLen = bArray[bOffset];
        bOffset = (short) (bOffset + 1);

        if (aLen >= (byte) (SV_ID_LENGTH + 1)) {
            sinhVien = new byte[SV_ID_LENGTH];
            Util.arrayCopy(bArray, bOffset, sinhVien, (short) 0, SV_ID_LENGTH);
            soLuongMonThi = bArray[(short) (bOffset + SV_ID_LENGTH)];
        } else {
            sinhVien = new byte[] {'S', 'V', '0', '1'};
            soLuongMonThi = (byte) 0x09;
        }

        // Moi mon luu 2 byte (1 byte ID mon + 1 byte diem)
        diemThi = new byte[(short) ((soLuongMonThi & 0xFF) * 2)];
        soMonDaNhap = 0;
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_GET_INFO:
                inThongTinSV(apdu);
                break;
            case INS_NHAP_DIEM:
                nhapDiem(apdu);
                break;
            case INS_IN_DIEM:
                inDiem(apdu);
                break;
            case INS_SUA_DIEM:
                suaDiem(apdu);
                break;
            case INS_XOA_DIEM:
                xoaDiem(apdu);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    // Tim vi tri bat dau cua ID mon trong mang diemThi (-1 neu khong thay)
    private short timViTriMon(byte idMon) {
        for (short i = 0; i < soMonDaNhap; i++) {
            short pos = (short) (i * 2);
            if (diemThi[pos] == idMon) {
                return pos;
            }
        }
        return (short) -1;
    }

    private void inThongTinSV(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        apdu.setOutgoing();
        apdu.setOutgoingLength((short) (SV_ID_LENGTH + 1));
        apdu.sendBytesLong(sinhVien, (short) 0, SV_ID_LENGTH);
        buf[0] = soLuongMonThi;
        apdu.sendBytes((short) 0, (short) 1);
    }

    private void inDiem(APDU apdu) {
        short totalBytes = (short) (soMonDaNhap * 2);
        apdu.setOutgoing();
        apdu.setOutgoingLength(totalBytes);
        if (totalBytes > 0) {
            apdu.sendBytesLong(diemThi, (short) 0, totalBytes);
        }
    }

    private void nhapDiem(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        short bytesRead = apdu.setIncomingAndReceive();

        if (bytesRead != 2) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        // Kiem tra vuot qua so mon thi cho phep
        if (soMonDaNhap >= (short) (soLuongMonThi & 0xFF)) {
            ISOException.throwIt(ISO7816.SW_FILE_FULL); // 6A 84
        }

        byte idMon = buf[ISO7816.OFFSET_CDATA];
        byte diem = buf[(short) (ISO7816.OFFSET_CDATA + 1)];

        // Kiem tra trung ID mon hoc
        if (timViTriMon(idMon) != (short) -1) {
            ISOException.throwIt(ISO7816.SW_DATA_INVALID); // 69 84
        }

        short pos = (short) (soMonDaNhap * 2);
        diemThi[pos] = idMon;
        diemThi[(short) (pos + 1)] = diem;
        soMonDaNhap++;

        // In lai tat ca diem sau khi nhap
        inDiem(apdu);
    }

    private void suaDiem(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        short bytesRead = apdu.setIncomingAndReceive();

        if (bytesRead != 2) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        byte idMon = buf[ISO7816.OFFSET_CDATA];
        byte diemMoi = buf[(short) (ISO7816.OFFSET_CDATA + 1)];

        short pos = timViTriMon(idMon);
        if (pos == (short) -1) {
            ISOException.throwIt(ISO7816.SW_RECORD_NOT_FOUND); // 6A 83
        }

        diemThi[(short) (pos + 1)] = diemMoi;

        // In lai tat ca diem sau khi sua
        inDiem(apdu);
    }

    private void xoaDiem(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        short bytesRead = apdu.setIncomingAndReceive();

        if (bytesRead != 1) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }

        byte idMon = buf[ISO7816.OFFSET_CDATA];
        short pos = timViTriMon(idMon);
        if (pos == (short) -1) {
            ISOException.throwIt(ISO7816.SW_RECORD_NOT_FOUND); // 6A 83
        }

        // Don cac phan tu phia sau len 2 byte
        short lastPos = (short) ((soMonDaNhap - 1) * 2);
        if (pos < lastPos) {
            Util.arrayCopy(diemThi, (short) (pos + 2), diemThi, pos, (short) (lastPos - pos));
        }
        diemThi[lastPos] = 0;
        diemThi[(short) (lastPos + 1)] = 0;
        soMonDaNhap--;

        // In lai tat ca diem sau khi xoa
        inDiem(apdu);
    }
}