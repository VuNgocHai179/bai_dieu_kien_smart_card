package slavePack;

import javacard.framework.*;
import masterPack.masterInterface;

/**
 * Bai thuc hanh so 5 - Applet khach: muc 5.4 va kich ban 1 muc 5.5 (slaveApp trong tai lieu)
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 5"
 * AID: 11 22 33 44 55 05 01 01
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class slavePack extends Applet {

    final static byte[] serverAID = new byte[] {
        (byte) 0x11, (byte) 0x22, (byte) 0x33, (byte) 0x44,
        (byte) 0x55, (byte) 0x05, (byte) 0x00, (byte) 0x00
    };

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new slavePack().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        apdu.setIncomingAndReceive();

        AID masterAID = JCSystem.lookupAID(serverAID, (short) 0, (byte) serverAID.length);
        masterInterface sio = (masterInterface) JCSystem.getAppletShareableInterfaceObject(masterAID, (byte) 0x00);

        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                // Muc 5.4: Lay mang byte qua APDU buffer -> 01 02 03 04 05 90 00
                short len = sio.getArray(buf);
                apdu.setOutgoingAndSend((short) 0, len);
                break;

            case (byte) 0x01:
                // Muc 5.5 - Kich ban 1: Truyen kieu du lieu co ban -> 08 90 00
                byte diemToan = (byte) 0x08;
                byte diemVan = (byte) 0x09;
                byte diemTB = sio.tinhDiem(diemToan, diemVan);
                buf[0] = diemTB;
                apdu.setOutgoingAndSend((short) 0, (short) 1);
                break;

            case (byte) 0x02:
                // Muc 5.5 - Test loi tuong lua: Truyen mang rieng -> 6F 00
                byte[] array = new byte[5];
                short lenErr = sio.getArray(array);
                Util.arrayCopy(array, (short) 0, buf, (short) 0, lenErr);
                apdu.setOutgoingAndSend((short) 0, lenErr);
                break;

            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}