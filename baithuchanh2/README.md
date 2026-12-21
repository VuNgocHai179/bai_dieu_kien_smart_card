# Bài thực hành số 2: Các đối tượng trong Java Card

| | |
|---|---|
| **Sinh viên** | Vu Ngoc Hai |
| **Ngày sinh** | 17/09/2004 |
| **Mã sinh viên** | CT070318 |
| **Lớp** | CT7C |

Code viết theo mẫu trong tài liệu "Bài thực hành 2".

## 1. Danh sách applet

Package `bai2_Object`, AID `11 22 33 44 55 02`, phiên bản 1.0.

| Applet | AID | Nội dung |
|---|---|---|
| [Applet1](#applet1) | `11223344550201` | So sánh đối tượng liên tục (`buffer`, `x`) và hai loại đối tượng tạm thời (`CLEAR_ON_DESELECT`, `CLEAR_ON_RESET`) |

## 2. Cách chạy

1. Mở `baithuchanh2.jcsln` bằng JCIDE.
2. Bấm Build, rồi Run hoặc Debug để nạp package `bai2_Object` vào thẻ mô phỏng (hoặc kết nối qua PyApduTool bằng cách bật Enable PCSC Interface trong Tool, IDE Options).
3. Chọn applet `11 22 33 44 55 02 01` rồi gửi lệnh APDU.

## 3. Hướng dẫn chạy thử

### Applet1

Lệnh `INS 00` (`INS_SEND`) trả về 7 byte theo thứ tự: `x` (1 byte, EEPROM), `buffer` (2 byte, EEPROM), `buffer1` (2 byte, `CLEAR_ON_DESELECT`), `buffer2` (2 byte, `CLEAR_ON_RESET`). Lệnh `INS 01` (`INS_UPDATE`) gán `x = 9`, `buffer = {01, 02}`, `buffer1 = {03, 04}`, `buffer2 = {05, 06}`.

| Bước | Lệnh | Dữ liệu trả về | SW |
|---|---|---|---|
| Chọn applet | `/select 11223344550201` | | `90 00` |
| Đọc ban đầu | `/send 00000000` | `00 00 00 00 00 00 00` | `90 00` |
| Cập nhật giá trị | `/send 00010000` | | `90 00` |
| Đọc sau cập nhật | `/send 00000000` | `09 01 02 03 04 05 06` | `90 00` |
| Kịch bản 1: bỏ chọn rồi chọn lại | `/send 00000000` | `09 01 02 00 00 05 06` | `90 00` |
| Kịch bản 2: reset cứng hoặc mềm | `/send 00000000` | `09 01 02 00 00 00 00` | `90 00` |

## 4. Kiến thức chính

Đối tượng liên tục tạo bằng `new` nằm trong EEPROM, giữ dữ liệu qua các phiên CAD và cập nhật đơn trường là nguyên tử. Mảng tạm thời tạo qua `JCSystem.makeTransientByteArray` có nội dung nằm trên RAM, ghi nhanh hơn và không làm hao mòn EEPROM.

Khi bỏ chọn applet, `CLEAR_ON_DESELECT` bị xóa về `00`. Khi reset cứng hoặc mềm thẻ, cả `CLEAR_ON_DESELECT` và `CLEAR_ON_RESET` đều bị xóa về `00`, trong khi `x` và `buffer` vẫn giữ giá trị.

## 5. Bảng mã trạng thái (SW)

| SW | Ý nghĩa |
|---|---|
| `9000` | Thành công |
| `6D00` | INS không được hỗ trợ |
