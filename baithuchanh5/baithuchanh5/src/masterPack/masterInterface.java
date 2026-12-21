package masterPack;

import javacard.framework.Shareable;

/**
 * Bai thuc hanh so 5 - Giao dien co the chia se (muc 5.4, 5.5)
 * Viet theo code mau trong tai lieu "Bai thuc hanh so 5"
 *
 * Sinh vien thuc hien: Vu Ngoc Hai - CT070318 - CT7C
 */
public interface masterInterface extends Shareable {
    public short getArray(byte[] array);
    public byte tinhDiem(byte diemToan, byte diemVan);
}