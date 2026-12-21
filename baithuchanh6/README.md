# Bài thực hành số 6: Mật mã trong Java Card

| | |
|---|---|
| **Sinh viên** | Vu Ngoc Hai |
| **Ngày sinh** | 17/09/2004 |
| **Mã sinh viên** | CT070318 |
| **Lớp** | CT7C |

Code viết theo mẫu trong tài liệu "Bài thực hành số 6".

## 1. Danh sách applet

Package `bai6_Crypto`, AID `11 22 33 44 55 06`, phiên bản 1.0.

| Applet | AID | Mục | Nội dung |
|---|---|---|---|
| [Applet1](#applet1) | `11223344550601` | 6.1 | Tính hàm băm SHA-1 bằng `MessageDigest` |
| [Applet2](#applet2) | `11223344550602` | 6.1 | Tính hàm băm SHA-1 bằng `InitializedMessageDigest` |
| [Applet3_RSA](#applet3_rsa) | `11223344550603` | 6.2 | Ký và kiểm tra chữ ký RSA-1024 với SHA-1 PKCS#1 |
| [Applet4_Cipher](#applet4_cipher) | `11223344550604` | 6.3 | Mã hóa và giải mã AES-128 chế độ ECB không đệm |
| [Applet5_Random](#applet5_random) | `11223344550605` | 6.4 | Sinh dữ liệu ngẫu nhiên bằng `RandomData` |

## 2. Cách chạy

1. Mở `baithuchanh6.jcsln` bằng JCIDE.
2. Bấm Build, rồi Run hoặc Debug để nạp package `bai6_Crypto` vào thẻ mô phỏng.
3. Trong Debug Shell, dùng `/select` để chọn applet và `/send` để gửi lệnh.

Lệnh có dạng `CLA INS P1 P2`. Các applet chỉ kiểm tra byte `INS`; hai byte `P1 = 01` và `P2 = 02` lấy theo tài liệu.

## 3. Hướng dẫn từng applet

### Applet1

Applet băm chuỗi 7 byte gồm `m1 = {0x01, 0x02}`, `m2 = {0x03, 0x04, 0x05}` và `m3 = {0x06, 0x07}` bằng thuật toán `MessageDigest.ALG_SHA`.

| Lệnh | Dữ liệu trả về | SW |
|---|---|---|
| `/select 11223344550601` | | `90 00` |
| `/send 00000102` | `8C 1F 28 FC 2F 48 C2 71 D6 C4 98 F0 F2 49 CD DE 36 5C 54 C5` | `90 00` |

### Applet2

Applet cho cùng kết quả với `Applet1`, dùng lớp con `InitializedMessageDigest` lấy qua `MessageDigest.getInitializedMessageDigestInstance` (có từ Java Card 2.2.2).

| Lệnh | Dữ liệu trả về | SW |
|---|---|---|
| `/select 11223344550602` | | `90 00` |
| `/send 00000102` | `8C 1F 28 FC 2F 48 C2 71 D6 C4 98 F0 F2 49 CD DE 36 5C 54 C5` | `90 00` |

### Applet3_RSA

Khi cài đặt, applet sinh cặp khóa RSA 1024 bit bằng `KeyPair`. Dữ liệu cần ký gồm `s1 = {0x01, 0x02, 0x03}`, `s2 = {0x04, 0x05}` và `s3 = {0x06, 0x07, 0x08}`. Trong tài liệu trang 7 ghi nhầm tên hằng là `ALG_RSA_SHA_PCKS1`; code dùng đúng hằng của Java Card 2.2.2 là `Signature.ALG_RSA_SHA_PKCS1`.

| INS | Chức năng | Lệnh | Dữ liệu trả về | SW |
|---|---|---|---|---|
| | Chọn applet | `/select 11223344550603` | | `90 00` |
| `00` | Ký (`MODE_SIGN`) | `/send 00000102` | 128 byte chữ ký RSA | `90 00` |
| `01` | Xác minh (`MODE_VERIFY`) | `/send 00010102` | `01` nếu hợp lệ, `00` nếu sai | `90 00` |

Phải gọi `INS 00` trước `INS 01` để `sig_buffer` chứa chữ ký hợp lệ; gọi `INS 01` trước khi ký sẽ trả về `00 90 00`. Mỗi lần cài đặt applet tạo cặp khóa mới nên 128 byte chữ ký khác nhau giữa các lần chạy.

### Applet4_Cipher

Applet dùng khóa AES 128 bit `keyData = 00 01 ... 0F` và bản rõ `in = 01 02 ... 10` với thuật toán `Cipher.ALG_AES_BLOCK_128_ECB_NOPAD`.

| INS | Chức năng | Lệnh | Dữ liệu trả về | SW |
|---|---|---|---|---|
| | Chọn applet | `/select 11223344550604` | | `90 00` |
| `00` | Mã hóa (`MODE_ENCRYPT`) | `/send 00000102` | `08 92 08 56 05 BE 8F 34 9F 58 4A F9 93 DF 11 F8` | `90 00` |
| `01` | Giải mã (`MODE_DECRYPT`) | `/send 00010102` | `01 02 03 04 05 06 07 08 09 0A 0B 0C 0D 0E 0F 10` | `90 00` |

Phải gọi `INS 00` trước `INS 01` vì hàm giải mã đọc trực tiếp bản mã từ `enc_buffer`.

### Applet5_Random

Applet dùng `RandomData.ALG_PSEUDO_RANDOM` với mầm `seed = {0x01, 0x02, 0x03}` để sinh 10 byte giả ngẫu nhiên.

| Lệnh | Dữ liệu trả về | SW |
|---|---|---|
| `/select 11223344550605` | | `90 00` |
| `/send 00000102` | 10 byte ngẫu nhiên | `90 00` |

Giá trị trả về thay đổi sau mỗi lần gọi và có thể khác với ví dụ trong tài liệu tùy bộ sinh số của trình mô phỏng. Code giữ đúng mẫu tài liệu nên cấp phát `seed` và lấy đối tượng `RandomData` trong `process`; với ứng dụng thực tế nên đặt hai thao tác này trong hàm tạo để tiết kiệm EEPROM.

## 4. Kiến thức chính

| Lớp | Vai trò | Phương thức chính |
|---|---|---|
| `MessageDigest` | Tính hàm băm (SHA-1, MD5, RIPEMD-160, ...) | `getInstance`, `update`, `doFinal`, `reset` |
| `InitializedMessageDigest` | Hàm băm cho phép đặt giá trị băm ban đầu | `getInitializedMessageDigestInstance`, `setInitialDigest` |
| `Signature` | Ký và xác minh chữ ký số | `getInstance`, `init`, `update`, `sign`, `verify` |
| `KeyBuilder` và `KeyPair` | Tạo khóa đơn lẻ và sinh cặp khóa bất đối xứng | `buildKey`, `genKeyPair`, `getPrivate`, `getPublic` |
| `Cipher` | Mã hóa và giải mã đối xứng hoặc bất đối xứng | `getInstance`, `init`, `update`, `doFinal` |
| `RandomData` | Sinh dữ liệu giả ngẫu nhiên hoặc ngẫu nhiên an toàn | `getInstance`, `setSeed`, `generateData` |

Chỉ gọi `update` khi dữ liệu đầu vào không nằm gọn trong một mảng byte, vì `update` tốn bộ nhớ tạm cho kết quả trung gian. Sau khi gọi `doFinal`, `sign` hoặc `verify`, đối tượng mật mã tự quay về trạng thái ban đầu hoặc trạng thái sau `init`.

## 5. Bảng mã trạng thái (SW)

| SW | Ý nghĩa |
|---|---|
| `9000` | Thành công |
| `6D00` | INS không được hỗ trợ |
