# Bài tập 1 – Java Card Applet

| | |
|---|---|
| **Sinh viên** | Vu Ngoc Hai |
| **Ngày sinh** | 17/09/2004 |
| **Mã sinh viên** | CT070318 |
| **Lớp** | CT7C |

## 1. Danh sách applet

Package `baitap1`, AID `11 22 33 44 55`, phiên bản 1.0.

| Applet | AID | Chức năng |
|---|---|---|
| [Bai1](#bai1) | `112233445501` | In chuỗi "Xin chao, KMA" |
| [Bai2](#bai2) | `112233445502` | In họ tên, ngày sinh |
| [Bai3](#bai3) | `112233445503` | Tính diện tích hình vuông, hình chữ nhật |
| [Bai4](#bai4) | `112233445504` | Nhập và in thông tin sinh viên |
| [maytinhbotui](#maytinhbotui) | `112233445500` | Cộng, trừ, nhân, chia |

## 2. Cách chạy

1. Mở `baitap1.jcsln` bằng JCIDE.
2. Build rồi Run/Debug project để nạp applet vào thẻ mô phỏng.
3. Trong **Debug Shell**, chọn applet theo AID rồi gửi lệnh APDU:

```text
/select 112233445501
/send 0001000000
```

Phải `/select` lại mỗi khi chuyển sang applet khác.

**Cấu trúc lệnh:** `CLA INS P1 P2 [Lc Data] [Le]`, viết ở dạng hex. Các applet không kiểm tra CLA, ví dụ dưới đây dùng `00`.
Le = `00` nghĩa là nhận tối đa 256 byte; Le = `02` là nhận 2 byte.

## 3. Hướng dẫn từng applet

### Bai1

In chuỗi cố định.

| INS | Chức năng | Lệnh | Dữ liệu trả về | SW |
|---|---|---|---|---|
| `01` | In chuỗi | `/send 0001000000` | `58696E206368616F2C204B4D41` = "Xin chao, KMA" | `9000` |

### Bai2

In thông tin cá nhân lưu sẵn trong applet.

| INS | Chức năng | Lệnh | Dữ liệu trả về (ASCII) | SW |
|---|---|---|---|---|
| `01` | Họ tên | `/send 0001000000` | Vu Ngoc Hai | `9000` |
| `02` | Ngày sinh | `/send 0002000000` | 17/09/2004 | `9000` |
| `03` | Cả hai | `/send 0003000000` | Vu Ngoc Hai - 17/09/2004 | `9000` |

Hex của lệnh `03`: `5675204E676F6320486169202D2031372F30392F32303034`

### Bai3

Tính diện tích. Cạnh truyền qua P1, P2 (mỗi cạnh từ 0 đến 255), kết quả là 2 byte hex.

| INS | Chức năng | P1 | P2 | Ví dụ | Trả về | SW |
|---|---|---|---|---|---|---|
| `01` | Hình vuông | cạnh | không dùng | cạnh 5: `/send 0001050002` | `0019` = 25 | `9000` |
| `02` | Hình chữ nhật | dài | rộng | 5 × 10: `/send 0002050A02` | `0032` = 50 | `9000` |

Đọc kết quả là số **không dấu**: cạnh 255 trả về `FE01` = 65025.

### Bai4

Nhập một chuỗi thông tin sinh viên rồi in toàn bộ hoặc từng trường.

Định dạng (ASCII không dấu, tối đa 128 byte), các trường cách nhau bởi dấu `;` (hex `3B`):

```text
MaSV;HoTen;NgaySinh;QueQuan
```

**Bước 1 – Nhập** (INS `01`), ví dụ với `CT070318;Vu Ngoc Hai;17/09/2004;Thai Binh`, dài 41 byte nên Lc = `29`:

```text
/select 112233445504
/send 000100002943543037303331383B5675204E676F63204861693B31372F30392F323030343B546861692042696E68
```

Thẻ trả về `9000`, không có dữ liệu.

**Bước 2 – In**

| INS | Chức năng | Lệnh | Trả về (ASCII) | SW |
|---|---|---|---|---|
| `02` | Tất cả | `/send 0002000000` | CT070318;Vu Ngoc Hai;17/09/2004;Thai Binh | `9000` |
| `03` | Mã sinh viên | `/send 0003000000` | CT070318 | `9000` |
| `04` | Họ tên | `/send 0004000000` | Vu Ngoc Hai | `9000` |
| `05` | Ngày sinh | `/send 0005000000` | 17/09/2004 | `9000` |
| `06` | Quê quán | `/send 0006000000` | Thai Binh | `9000` |

**Trường hợp lỗi**

| Tình huống | SW |
|---|---|
| In khi chưa nhập dữ liệu | `6985` |
| In trường không có trong chuỗi đã nhập (thiếu dấu `;`) | `6984` |
| Nhập quá 128 byte | `6700` |

Lần nhập sau ghi đè lần trước. Dữ liệu nằm trong bộ nhớ bền vững (EEPROM) nên vẫn còn sau khi chọn applet khác hoặc reset thẻ, và mất khi applet bị xoá/cài lại.

### maytinhbotui

Máy tính bỏ túi: a = P1, b = P2 (0 đến 255), kết quả là 2 byte hex.

| INS | Phép tính | Ví dụ | Trả về | SW |
|---|---|---|---|---|
| `01` | a + b | 10 + 3: `/send 00010A0302` | `000D` = 13 | `9000` |
| `02` | a − b | 10 − 3: `/send 00020A0302` | `0007` = 7 | `9000` |
| `03` | a × b | 10 × 3: `/send 00030A0302` | `001E` = 30 | `9000` |
| `04` | a ÷ b (lấy phần nguyên) | 10 ÷ 3: `/send 00040A0302` | `0003` = 3 | `9000` |

- **Hiệu âm** ở dạng bù 2: 3 − 10 (`/send 0002030A02`) trả về `FFF9` = −7.
- **Chia cho 0** (`/send 00040A0002`) trả về `6B00`.
- Kết quả phép nhân đọc là số không dấu, giống Bai3.

## 4. Bảng mã trạng thái (SW)

| SW | Ý nghĩa | Applet |
|---|---|---|
| `9000` | Thành công | Tất cả |
| `6D00` | INS không được hỗ trợ | Tất cả |
| `6B00` | P1/P2 sai (chia cho 0) | maytinhbotui |
| `6700` | Sai độ dài dữ liệu | Bai4 |
| `6984` | Dữ liệu không hợp lệ (thiếu trường) | Bai4 |
| `6985` | Chưa thoả điều kiện (chưa nhập dữ liệu) | Bai4 |
