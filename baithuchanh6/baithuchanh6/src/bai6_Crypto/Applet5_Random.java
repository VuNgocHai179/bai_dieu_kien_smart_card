package bai6_Crypto;

import javacard.framework.*;
import javacard.security.*;

/**
 * Bai thuc hanh so 6 - Muc 6.4: Tao du lieu ngau nhien (RandomData)
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 6"
 * AID: 11 22 33 44 55 06 05
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class Applet5_Random extends Applet {

    private byte[] seed;
    private RandomData ranData;

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet5_Random().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        apdu.setIncomingAndReceive();

        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x00:
                seed = new byte[] { 0x01, 0x02, 0x03 }; // mam ngau nhien
                ranData = RandomData.getInstance(RandomData.ALG_PSEUDO_RANDOM);
                // cung cap mam ngau nhien
                ranData.setSeed(seed, (short) 0, (short) seed.length);
                short ranLen = (short) 10;
                // sinh du lieu ngau nhien
                ranData.generateData(buf, (short) 0, ranLen);
                apdu.setOutgoingAndSend((short) 0, ranLen);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }
}
