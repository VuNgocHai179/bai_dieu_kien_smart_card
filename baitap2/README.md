# Bài tập 2 – Java Card Applet

| | |
|---|---|
| **Sinh viên** | Vu Ngoc Hai |
| **Ngày sinh** | 17/09/2004 |
| **Mã sinh viên** | CT070318 |
| **Lớp** | CT7C |

## 1. Danh sách applet

Package `baitap2`, AID `11 22 33 44 55`, phiên bản 1.0.

| Applet | AID | Chức năng |
|---|---|---|
| [bai1](#bai1) | `112233445500` | Kiểm tra mã PIN, đếm số lần nhập sai |
| [bai2](#bai2) | `112233445501` | Nhập thông tin sinh viên vào bộ đệm RAM, in ra rồi xoá |

## 2. Cách chạy

1. Mở `baitap2.jcsln` bằng JCIDE.
2. Build rồi Run/Debug project để nạp applet vào thẻ mô phỏng.
3. Trong **Debug Shell**, chọn applet theo AID (`/select`) rồi gửi lệnh APDU (`/send`).

Phải `/select` lại mỗi khi chuyển sang applet khác.

**Cấu trúc lệnh:** `CLA INS P1 P2 [Lc Data] [Le]`, viết ở dạng hex. Các applet không kiểm tra CLA, ví dụ dưới đây dùng `00`.

> Package này trùng AID với project `baitap1`. Nếu dùng chung một thẻ, cần xoá package cũ trước khi cài.

## 3. Hướng dẫn từng applet

### bai1

So sánh PIN gửi vào với PIN mặc định `01 02 03 04` (4 byte) và đếm số lần nhập sai.

| INS | Chức năng | Dữ liệu vào | Trả về |
|---|---|---|---|
| `00` | Kiểm tra PIN | PIN 4 byte | Không có dữ liệu, SW `9000` nếu đúng, `6300` nếu sai |
| `01` | Đọc số lần nhập sai | Không | 1 byte |

**Kịch bản chạy thử** (applet vừa cài)

| Bước | Lệnh | Dữ liệu trả về | SW |
|---|---|---|---|
| Chọn applet | `/select 112233445500` | | `9000` |
| Đọc bộ đếm | `/send 0001000001` | `00` | `9000` |
| Nhập sai PIN | `/send 00000000041234ABCD` | | `6300` |
| Nhập sai lần 2 | `/send 000000000401020305` | | `6300` |
| Nhập thiếu byte (cũng tính là sai) | `/send 0000000003010203` | | `6300` |
| Đọc bộ đếm | `/send 0001000001` | `03` | `9000` |
| Nhập đúng PIN | `/send 000000000401020304` | | `9000` |
| Đọc bộ đếm (đã về 0) | `/send 0001000001` | `00` | `9000` |

- Bộ đếm là thuộc tính của applet, nằm trong EEPROM nên **không mất khi reset thẻ**. Để kiểm tra: nhập sai vài lần, reset thẻ, `/select` lại rồi đọc bộ đếm.
- Applet chỉ đếm, không khoá thẻ khi nhập sai nhiều lần. Bộ đếm 1 byte nên quay về 0 sau 256 lần sai liên tiếp.

### bai2

Nhập thông tin sinh viên vào bộ đệm tạm trên RAM. Sau khi in, bộ đệm được xoá.

Định dạng (ASCII không dấu, từ 1 đến 255 byte):

```text
MaSV;HoTen;NgaySinh;QueQuan
```

| INS | Chức năng | Dữ liệu vào | Trả về |
|---|---|---|---|
| `00` | Nhập thông tin | Chuỗi thông tin | Không có dữ liệu |
| `01` | In rồi xoá bộ đệm | Không | Chuỗi đã nhập |

**Kịch bản chạy thử** với `CT070318;Vu Ngoc Hai;17/09/2004;Thai Binh` (41 byte nên Lc = `29`):

```text
/select 112233445501
/send 000000002943543037303331383B5675204E676F63204861693B31372F30392F323030343B546861692042696E68
/send 0001000000
/send 0001000000
```

| Lệnh | Dữ liệu trả về (ASCII) | SW |
|---|---|---|
| Nhập | | `9000` |
| In lần 1 | CT070318;Vu Ngoc Hai;17/09/2004;Thai Binh | `9000` |
| In lần 2 | Không có, vì bộ đệm đã xoá | `6985` |

- Bộ đệm và độ dài dữ liệu đều thuộc loại `CLEAR_ON_DESELECT`: nhập xong mà chọn applet khác hoặc reset thẻ thì dữ liệu mất, lệnh in trả về `6985`.
- Lệnh nhập không có dữ liệu (`/send 0000000000`) trả về `6700`.

## 4. Trả lời câu hỏi lý thuyết

### Bài 1

**Câu 1. Biến `wrongTryCounter` nên là loại đối tượng nào? Tại sao?**

Nên là dữ liệu **persistent** (lưu trong EEPROM), khai báo là thuộc tính của applet: `private byte wrongTryCounter;`.

Số lần nhập sai phải được giữ qua các phiên làm việc. Nếu để trên RAM (transient), kẻ tấn công chỉ cần rút thẻ hoặc reset là bộ đếm về 0 và có thể dò PIN không giới hạn.

**Câu 2. Giả sử thẻ bị reset giữa chừng, biến có mất không? Tại sao?**

**Không mất.** EEPROM giữ dữ liệu khi mất nguồn, nên sau reset biến vẫn có giá trị được ghi gần nhất. Việc ghi một thuộc tính persistent là nguyên tử (atomic): nếu mất nguồn đúng lúc đang ghi, biến mang giá trị cũ hoặc giá trị mới, không bị hỏng. Biến chỉ về 0 khi nhập đúng PIN hoặc cài lại applet (ngoài trường hợp tràn số đã nêu ở mục bai1).

### Bài 2

**Biến lưu bộ đệm `byte[] tempBuffer` nên là loại đối tượng nào?**

Nên là mảng **transient** (nội dung nằm trên RAM), loại `CLEAR_ON_DESELECT`:

```java
tempBuffer = JCSystem.makeTransientByteArray(MAX_SIZE, JCSystem.CLEAR_ON_DESELECT);
```

- Dữ liệu chỉ dùng tạm, in xong là bỏ, nên không cần lưu lâu dài.
- Ghi RAM nhanh hơn EEPROM và không làm hao mòn EEPROM (số lần ghi có giới hạn).
- Thông tin cá nhân tự bị xoá khi chọn applet khác hoặc reset thẻ. Loại `CLEAR_ON_RESET` chỉ xoá khi reset, nên dữ liệu còn lại khi chuyển applet.

"Giải phóng" ở đây là xoá nội dung về `00` bằng `Util.arrayFillNonAtomic` sau khi in. Vùng RAM vẫn được giữ cho applet để dùng lại, vì mảng chỉ được cấp phát một lần trong constructor.

## 5. Bảng mã trạng thái (SW)

| SW | Ý nghĩa | Applet |
|---|---|---|
| `9000` | Thành công | Tất cả |
| `6D00` | INS không được hỗ trợ | Tất cả |
| `6300` | Sai mã PIN | bai1 |
| `6700` | Sai độ dài dữ liệu | bai2 |
| `6985` | Chưa thoả điều kiện (bộ đệm trống) | bai2 |
