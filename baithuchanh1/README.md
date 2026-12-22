# Bài thực hành số 1: Cơ chế làm việc của APDU

| | |
|---|---|
| **Sinh viên** | Vu Ngoc Hai |
| **Ngày sinh** | 17/09/2004 |
| **Mã sinh viên** | CT070318 |
| **Lớp** | CT7C |

Code viết theo mẫu trong tài liệu "Cơ chế làm việc của APDU (bài thực hành 1)" và "Bài thực hành 1" (APDU mở rộng).

## 1. Danh sách applet

| Package (AID) | Applet | AID | Mục | Nội dung |
|---|---|---|---|---|
| `bai1_APDU` (`11 22 33 44 55 00`) | `Calculator` | `11223344550000` | 1.5 | Máy tính bỏ túi với `CLA = 0xA0`, `INS 00..03` |
| `bai1_APDU` (`11 22 33 44 55 00`) | `Applet1` | `11223344550001` | 1.3 | Trả về 5 byte tiêu đề APDU bằng `sendBytes` và `setOutgoingAndSend` |
| `bai1_APDU` (`11 22 33 44 55 00`) | `Applet2` | `11223344550002` | 1.4 | Gửi dữ liệu sinh viên từ hai mảng bằng `sendBytesLong` và `sendBytes` |
| `bai7_APDU_Extended` (`11 22 33 44 55 01`) | `Applet1` | `11223344550101` | 1.2 | Nhận và gửi dữ liệu lớn tối đa 1024 byte qua `ExtendedLength` |

## 2. Cách chạy

1. Mở `baithuchanh1.jcsln` bằng JCIDE.
2. Bấm Build, rồi Run hoặc Debug để nạp cả hai package vào thẻ mô phỏng.
3. Trong Debug Shell, dùng `/select` để chọn applet và `/send` để gửi lệnh.

## 3. Hướng dẫn từng applet

### bai1_APDU.Calculator (Mục 1.5)

| Lệnh | Dữ liệu trả về | SW |
|---|---|---|
| `/select 11223344550000` | | `90 00` |
| `/send A0000203` | `00 05` (2 + 3) | `90 00` |
| `/send A0010502` | `00 03` (5 - 2) | `90 00` |
| `/send A0020203` | `00 06` (2 * 3) | `90 00` |
| `/send A0030903` | `00 03` (9 / 3) | `90 00` |

### bai1_APDU.Applet1 (Mục 1.3)

`INS 00` dùng bộ ba `setOutgoing`, `setOutgoingLength`, `sendBytes`; `INS 01` dùng `setOutgoingAndSend`.

| Lệnh | Dữ liệu trả về | SW |
|---|---|---|
| `/select 11223344550001` | | `90 00` |
| `/send 00000102050102030405` | `00 00 01 02 05` | `90 00` |
| `/send 00010102050102030405` | `00 01 01 02 05` | `90 00` |

### bai1_APDU.Applet2 (Mục 1.4)

Gửi `name = "N.V.ANH"` và `birthday = {10, 10, 90}` (`0A 0A 5A`). `INS 00` dùng `sendBytesLong`, `INS 01` dùng `Util.arrayCopy` kết hợp `sendBytes`.

| Lệnh | Dữ liệu trả về | SW |
|---|---|---|
| `/select 11223344550002` | | `90 00` |
| `/send 00000102` | `4E 2E 56 2E 41 4E 48 0A 0A 5A` | `90 00` |
| `/send 00010102` | `4E 2E 56 2E 41 4E 48 0A 0A 5A` | `90 00` |

### bai7_APDU_Extended.Applet1 (Mục 1.2)

| Lệnh | Dữ liệu trả về | SW |
|---|---|---|
| `/select 11223344550101` | | `90 00` |
| `/send 00010000050102030405` | | `90 00` |
| `/send 0002000000` | `01 02 03 04 05` | `90 00` |

Với extended APDU (`T=1`), Lc dài 3 byte dạng `00 HH LL`. Nếu `dataLen > 1024`, applet trả về `6700`.

## 4. Bảng mã trạng thái (SW)

| SW | Ý nghĩa |
|---|---|
| `9000` | Thành công |
| `6700` | Sai độ dài dữ liệu |
| `6B00` | Chia cho 0 (`Calculator`) |
| `6D00` | INS không được hỗ trợ |
| `6E00` | CLA không được hỗ trợ (`Calculator`) |
