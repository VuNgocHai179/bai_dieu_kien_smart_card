# Bài thực hành số 3 – Thao tác nguyên tố và giao dịch

| | |
|---|---|
| **Sinh viên** | Vu Ngoc Hai |
| **Ngày sinh** | 17/09/2004 |
| **Mã sinh viên** | CT070318 |
| **Lớp** | CT7C |

Hai applet được viết theo code mẫu trong tài liệu "Bài thực hành số 3".

## 1. Danh sách applet

Package `baithuchanh3`, AID `11 22 33 44 55`, phiên bản 1.0.

| Applet | AID | Nội dung |
|---|---|---|
| [Applet1](#applet1) | `112233445500` | Giao dịch: huỷ giữa chừng rồi mở giao dịch mới (mục 3.2) |
| [Applet2](#applet2) | `112233445501` | Đối tượng liên tục, đối tượng tạm thời và biến cục bộ khi huỷ giao dịch (mục 3.3) |

## 2. Cách chạy

1. Mở `baithuchanh3.jcsln` bằng JCIDE.
2. Build rồi Run/Debug project để nạp applet vào thẻ mô phỏng.
3. Trong **Debug Shell**, chọn applet bằng `/select` rồi gửi lệnh bằng `/send`.

Lệnh có dạng `CLA INS P1 P2`. Applet chỉ xét INS; `P1 = 01`, `P2 = 02` lấy theo tài liệu và không ảnh hưởng kết quả.

> Package này trùng AID với `baitap1` và `baitap2`. Nếu dùng chung một thẻ, cần xoá package cũ trước khi cài.

## 3. Hướng dẫn từng applet

### Applet1

`buffer1` = `00 01 02 ... 09`, `buffer2` gồm 10 byte `00`. Cả hai là đối tượng liên tục (EEPROM).

| INS | Chức năng |
|---|---|
| `00` | Sao chép `buffer1` sang `buffer2` trong giao dịch, huỷ khi i = 5 |
| `01` | Gửi 10 byte của `buffer2` lên máy chủ |

**Chạy thử** (applet vừa cài)

| Bước | Lệnh | Dữ liệu trả về | SW |
|---|---|---|---|
| Chọn applet | `/select 112233445500` | | `9000` |
| Đọc `buffer2` ban đầu | `/send 00010102` | `00 00 00 00 00 00 00 00 00 00` | `9000` |
| Thực hiện giao dịch | `/send 00000102` | | `9000` |
| Đọc lại `buffer2` | `/send 00010102` | `00 00 00 00 00 00 06 07 08 09` | `9000` |

**Giải thích**

1. `beginTransaction()` mở giao dịch thứ nhất, sao chép các phần tử i = 0 đến 5.
2. Khi i = 5, `abortTransaction()` huỷ giao dịch nên 6 phần tử này trở về giá trị cũ là `00`.
3. `beginTransaction()` mở giao dịch thứ hai, sao chép i = 6 đến 9.
4. `commitTransaction()` xác nhận, nên chỉ `06 07 08 09` được ghi.

`buffer2` nằm trong EEPROM nên kết quả vẫn còn sau khi reset thẻ. Muốn thấy lại 10 byte `00` ban đầu thì phải cài lại applet.

### Applet2

Lệnh `INS 00` cập nhật ba loại dữ liệu trong một giao dịch, huỷ giao dịch, rồi gửi 7 byte giá trị sau khi huỷ.

| Bước | Lệnh | Dữ liệu trả về | SW |
|---|---|---|---|
| Chọn applet | `/select 112233445501` | | `9000` |
| Chạy và xem kết quả | `/send 00000102` | `00 00 00 02 04 06 01` | `9000` |

**Giải thích**

| Dữ liệu | Loại | Trước | Gán trong giao dịch | Sau khi huỷ | Bị hoàn tác? |
|---|---|---|---|---|---|
| `buffer1` | Đối tượng liên tục (EEPROM) | `00 00 00` | `01 02 03` | `00 00 00` | Có |
| `buffer2` | Đối tượng tạm thời (RAM) | `00 00 00` | `02 04 06` | `02 04 06` | Không |
| `a_local` | Biến cục bộ (ngăn xếp, RAM) | `00` | `01` | `01` | Không |

> Lưu ý: giống code mẫu, mỗi lần gọi `INS 00` applet cấp phát thêm hai mảng mới. Gọi rất nhiều lần có thể làm thẻ hết bộ nhớ. Trong ứng dụng thực tế nên cấp phát một lần trong constructor.

## 4. Kết luận

- **Thao tác nguyên tố:** cập nhật một trường hoặc một phần tử mảng của đối tượng liên tục thì hoặc thành công hoàn toàn, hoặc giữ giá trị cũ khi mất nguồn.
- **Giao dịch:** gom nhiều cập nhật thành một thao tác nguyên tử, bằng `beginTransaction`, `commitTransaction` và `abortTransaction`.
- Chỉ **đối tượng liên tục** tham gia giao dịch. Đối tượng tạm thời và biến cục bộ không được hoàn tác.
- Java Card không cho phép giao dịch lồng nhau, nên trong Applet1 phải huỷ giao dịch cũ trước khi mở giao dịch mới.

## 5. Bảng mã trạng thái (SW)

| SW | Ý nghĩa |
|---|---|
| `9000` | Thành công |
| `6D00` | INS không được hỗ trợ |
