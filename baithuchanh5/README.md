# Bài thực hành số 5 – Chia sẻ đối tượng giữa các applet

| | |
|---|---|
| **Sinh viên** | Vu Ngoc Hai |
| **Ngày sinh** | 17/09/2004 |
| **Mã sinh viên** | CT070318 |
| **Lớp** | CT7C |

Code viết theo mẫu trong tài liệu "Bài thực hành số 5".

## 1. Cấu trúc project

Applet chủ và applet khách nằm ở hai package khác nhau, nên thuộc hai bối cảnh khác nhau và bị tường lửa ngăn cách.

| Package (AID) | File | AID applet | Vai trò |
|---|---|---|---|
| `masterPack` (`11223344550500`) | `masterInterface` | | Giao diện chia sẻ: `getArray`, `tinhDiem` |
| | `masterPack` | `1122334455050000` | Applet chủ, cung cấp SIO |
| `slavePack` (`11223344550501`) | `slavePack` | `1122334455050101` | Applet khách: mục 5.4 và kịch bản 1 mục 5.5 |
| | `slaveApp1` | `1122334455050102` | Applet khách: kịch bản 2 mục 5.5 |
| | `sinhVien` | | Lớp chứa điểm Toán, Văn, trung bình |

Khác với tài liệu: applet `masterApp` ở đây tên là `masterPack`, `slaveApp` tên là `slavePack`. Các trường hợp của `slaveApp` được gộp vào một applet và chọn bằng INS, nên không phải sửa code giữa các lần thử.

## 2. Cách chạy

1. Mở `baithuchanh5.jcsln` bằng JCIDE.
2. Bấm **Build**, rồi **Run** hoặc **Debug**.
3. Trong **Debug Shell**, dùng `/select` để chọn applet và `/send` để gửi lệnh.

> Phải cài `masterPack` **trước** `slavePack`, vì `slavePack` dùng `masterInterface`. Khi xoá thì làm ngược lại. Không đổi Instance AID của applet chủ, vì applet khách tìm nó theo AID `1122334455050000` ghi trong code.

## 3. Hướng dẫn từng applet

### masterPack (applet chủ)

Applet này chủ yếu phục vụ applet khách, không trả dữ liệu trực tiếp cho thiết bị đọc.

| Lệnh | Kết quả |
|---|---|
| `/select 1122334455050000` | `90 00` |
| `/send 00000102` | `90 00` |

### slavePack (applet khách)

| Mục | Lệnh | Kết quả | Giải thích |
|---|---|---|---|
| | `/select 1122334455050101` | `90 00` | |
| 5.4 | `/send 00000102` | `01 02 03 04 05 90 00` | Applet chủ chép mảng vào bộ đệm APDU |
| 5.5, kịch bản 1 | `/send 00010102` | `08 90 00` | Truyền và trả về kiểu `byte` |
| 5.5, lỗi tường lửa | `/send 00020102` | `6F 00` | Truyền mảng riêng của applet khách: **lỗi này là đúng yêu cầu** |

Điểm trung bình: (6 × 8 + 4 × 9) / 10 = 8,4. Phép chia số nguyên bỏ phần thập phân nên kết quả là `08`.

### slaveApp1 (applet khách)

| Mục | Lệnh | Kết quả | Giải thích |
|---|---|---|---|
| | `/select 1122334455050102` | `90 00` | |
| 5.5, kịch bản 2 | `/send 00000102` | `08 90 00` | Dùng các trường `static` của `sinhVien` |

**Thử bỏ `static` ở một trường của `sinhVien`** (cuối mục 5.5)

| Hàm tạo của `slaveApp1` | Trường `diemTB` | Kết quả |
|---|---|---|
| Không tạo `sv1` (code hiện tại, như tài liệu) | `static` | `08 90 00` |
| Không tạo `sv1` | không `static` | `6F 00` |
| Có `sv1 = new sinhVien()` | `static` | `08 90 00` |
| Có `sv1 = new sinhVien()` | không `static` | `08 90 00` |

Trong code, `sv1` chỉ được khai báo mà không được tạo, nên có giá trị `null`. Trường `static` thuộc về lớp nên vẫn dùng được; trường không `static` cần đối tượng thật nên gây `NullPointerException`, và JCRE trả về `6F 00`. Nếu tạo `sv1` trong hàm tạo thì không còn lỗi: `sv1` thuộc applet khách, và `tinhDiem` chỉ nhận **giá trị** `byte` chứ không nhận đối tượng.

Để thấy kết quả `6F 00` như tài liệu: bỏ `static` ở `diemTB` trong `sinhVien.java`, Build và chạy lại. Thử xong nhớ thêm lại `static`.

## 4. Kiến thức chính

**Các bước chia sẻ đối tượng**

1. Applet chủ định nghĩa giao diện kế thừa `Shareable` (`masterInterface`) và cài đặt các phương thức của nó.
2. Applet khách gọi `JCSystem.lookupAID` để lấy đối tượng AID của applet chủ.
3. Applet khách gọi `JCSystem.getAppletShareableInterfaceObject`. JCRE chuyển yêu cầu tới `getShareableInterfaceObject` của applet chủ.
4. Applet chủ kiểm tra tham số: bằng `0x00` thì trả về SIO (`this`), khác thì trả về `null`.
5. Applet khách ép kiểu SIO về `masterInterface` rồi gọi phương thức.

**Vì sao INS `00` chạy được còn INS `02` bị lỗi?** Khi gọi phương thức của SIO, JCRE chuyển sang bối cảnh của applet chủ. Bộ đệm APDU là mảng toàn cục nên bối cảnh nào cũng truy cập được. Mảng `new byte[5]` thuộc applet khách nên tường lửa không cho applet chủ ghi vào, gây `SecurityException`.

**Những gì truyền được qua giao diện chia sẻ:** kiểu cơ bản, trường tĩnh công khai, đối tượng điểm nhập JCRE, mảng toàn cục (như bộ đệm APDU) và SIO.

**Lưu ý:** INS `02` tạo mảng mới trong EEPROM mỗi lần gọi. Lệnh này chỉ để minh hoạ lỗi, không nên gửi lặp lại nhiều lần vì sẽ tốn bộ nhớ thẻ.

## 5. Bảng mã trạng thái (SW)

| SW | Ý nghĩa |
|---|---|
| `9000` | Thành công |
| `6D00` | INS không được hỗ trợ |
| `6F00` | Ngoại lệ không được xử lý: bị tường lửa chặn (INS `02` của `slavePack`), hoặc applet chủ chưa được cài |
