package bai6_Crypto;

import javacard.framework.*;
import javacard.security.*;
import javacardx.crypto.Cipher;

/**
 * Bai thuc hanh so 6 - Muc 6.3: Ma hoa va giai ma AES-128 ECB NOPAD
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 6"
 * AID: 11 22 33 44 55 06 04
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public class Applet4_Cipher extends Applet {

    private static final byte INS_ENCRYPT = (byte) 0x00;
    private static final byte INS_DECRYPT = (byte) 0x01;

    private byte[] in, enc_buffer, dec_buffer, keyData;
    private AESKey aesKey;
    private Cipher cipher;
    private short keyLen;

    private Applet4_Cipher() {
        keyLen = (short) (KeyBuilder.LENGTH_AES_128 / 8);
        in = new byte[keyLen];
        enc_buffer = new byte[keyLen];
        dec_buffer = new byte[keyLen];
        keyData = new byte[keyLen];

        for (byte i = 0; i < (byte) keyLen; i++) {
            keyData[i] = i;
            in[i] = (byte) (i + 1);
        }

        cipher = Cipher.getInstance(Cipher.ALG_AES_BLOCK_128_ECB_NOPAD, false);
        aesKey = (AESKey) KeyBuilder.buildKey(KeyBuilder.TYPE_AES, (short) (8 * keyLen), false);
        aesKey.setKey(keyData, (short) 0);
    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new Applet4_Cipher().register(bArray, (short) (bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) {
            return;
        }

        byte[] buf = apdu.getBuffer();
        apdu.setIncomingAndReceive();

        switch (buf[ISO7816.OFFSET_INS]) {
            case INS_ENCRYPT:
                encrypt(apdu);
                break;
            case INS_DECRYPT:
                decrypt(apdu);
                break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

    private void encrypt(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        cipher.init(aesKey, Cipher.MODE_ENCRYPT);
        cipher.doFinal(in, (short) 0, keyLen, enc_buffer, (short) 0);
        Util.arrayCopy(enc_buffer, (short) 0, buf, (short) 0, keyLen);
        apdu.setOutgoingAndSend((short) 0, keyLen);
    }

    private void decrypt(APDU apdu) {
        byte[] buf = apdu.getBuffer();
        cipher.init(aesKey, Cipher.MODE_DECRYPT);
        cipher.doFinal(enc_buffer, (short) 0, keyLen, dec_buffer, (short) 0);
        Util.arrayCopy(dec_buffer, (short) 0, buf, (short) 0, keyLen);
        apdu.setOutgoingAndSend((short) 0, keyLen);
    }
}
