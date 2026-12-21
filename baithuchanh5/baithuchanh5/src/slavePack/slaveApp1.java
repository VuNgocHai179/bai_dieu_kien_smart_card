package slavePack;

import javacard.framework.*;
import masterPack.masterInterface;

/**
 * Bai thuc hanh so 5 - Applet khach: kich ban 2 muc 5.5
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 5"
 * AID: 11 22 33 44 55 05 01 02
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class slaveApp1 extends Applet {

    final static byte[] serverAID = new byte[] {
        (byte) 0x11, (byte) 0x22, (byte) 0x33, (byte) 0x44,
        (byte) 0x55, (byte) 0x05, (byte) 0x00, (byte) 0x00
    };

    private sinhVien sv1;

    private slaveApp1() {
        // Khong tao sv1 (giong tai lieu): chi dung duoc cac truong static cua sinhVien
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new slaveApp1().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        apdu.setIncomingAndReceive();

        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                AID masterAID = JCSystem.lookupAID(serverAID, (short) 0, (byte) serverAID.length);
                masterInterface sio = (masterInterface) JCSystem.getAppletShareableInterfaceObject(masterAID, (byte) 0x00);

                sv1.diemToan = (byte) 0x08;
                sv1.diemVan = (byte) 0x09;
                sv1.diemTB = sio.tinhDiem(sv1.diemToan, sv1.diemVan);

                buf[0] = sv1.diemTB;
                apdu.setOutgoingAndSend((short) 0, (short) 1);
                break;

            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}