# Bài thực hành số 4 – Phương thức install

| | |
|---|---|
| **Sinh viên** | Vu Ngoc Hai |
| **Ngày sinh** | 17/09/2004 |
| **Mã sinh viên** | CT070318 |
| **Lớp** | CT7C |

`Applet1` và `Applet2` viết theo code mẫu trong tài liệu "Bài thực hành số 4". `Applet3` là bài tập 4.5.

## 1. Danh sách applet

Package `baithuchanh4`, AID `11 22 33 44 55`, phiên bản 1.0.

| Applet | AID mặc định | Nội dung |
|---|---|---|
| [Applet1](#applet1) | `112233445500` | Hàm tạo không tham số, đăng ký bằng `register()` |
| [Applet2](#applet2) | `112233445501` | Hàm tạo đọc tham số cài đặt: AID, ID sinh viên, số môn thi |
| [Applet3](#applet3) | `112233445502` | Bài tập 4.5: nhập, in, sửa, xoá điểm thi |

## 2. Cách chạy

1. Mở `baithuchanh4.jcsln` bằng JCIDE.
2. Vào **Debug → Run or Debug Configuration**, kích đúp vào applet cần cấu hình (hoặc chọn rồi bấm **Edit**).
3. Nhập tham số cài đặt rồi bấm **Ok**:

   | Ô | Giá trị | Ý nghĩa |
   |---|---|---|
   | Instance AID | `44 49 45 4D 5F 54 48 49` | "DIEM_THI" |
   | Application Specific Parameters | `53 56 30 31 09` | ID "SV01", 9 môn thi |

4. Bấm **Build**, rồi **Run** hoặc **Debug**.
5. Trong **Debug Shell**, dùng `/select` để chọn applet và `/send` để gửi lệnh.

> Mỗi AID chỉ gán được cho một applet trên thẻ. Chỉ đặt Instance AID `DIEM_THI` cho **một** trong hai applet: Applet2 khi chạy ví dụ 4.4, Applet3 khi chạy bài tập 4.5. Applet còn lại để trống.

> Package này trùng AID với `baitap1`, `baitap2` và `baithuchanh3`. Nếu dùng chung một thẻ, cần xoá package cũ trước khi cài.

## 3. Hướng dẫn từng applet

### Applet1

Minh hoạ việc tạo đối tượng (`monhoc`, `diem`) và đăng ký applet trong hàm tạo. Applet không có lệnh xử lý nào.

| Lệnh | SW | Ý nghĩa |
|---|---|---|
| `/select 112233445500` | `9000` | Applet đã cài đặt và đăng ký thành công |
| `/send 00000000` | `6D00` | Không hỗ trợ INS nào |

### Applet2

Lệnh `INS 00` in 4 byte ID sinh viên và 1 byte số môn thi.

| Trường hợp | Lệnh | Dữ liệu trả về | SW |
|---|---|---|---|
| Có tham số cài đặt | `/select 4449454D5F544849` | | `9000` |
| | `/send 00000102` | `53 56 30 31 09` = "SV01", 9 môn | `9000` |
| Không có tham số | `/select 112233445501` | | `9000` |
| | `/send 00000102` | `53 56 30 31 08` = "SV01", 8 môn | `9000` |

Byte cuối là `09` chứng tỏ applet đã nhận tham số cài đặt; `08` là giá trị mặc định trong code.

### Applet3

Lưu điểm trong mảng `diemThi`, mỗi môn chiếm 2 byte liên tiếp: `[ID môn, điểm]`. Mặc định là "SV01" và 9 môn thi.

| INS | Chức năng | Dữ liệu vào | Trả về |
|---|---|---|---|
| `00` | In ID sinh viên và số môn thi | Không | 5 byte |
| `01` | Nhập điểm | `[ID môn, điểm]` | Toàn bộ điểm |
| `02` | In điểm | Không | Toàn bộ điểm |
| `03` | Sửa điểm | `[ID môn, điểm mới]` | Toàn bộ điểm |
| `04` | Xoá điểm | `[ID môn]` | Toàn bộ điểm |

**Kịch bản chạy thử** (applet vừa cài, Instance AID là `DIEM_THI`; nếu để trống thì dùng `/select 112233445502`)

| Bước | Lệnh | Dữ liệu trả về | SW |
|---|---|---|---|
| Chọn applet | `/select 4449454D5F544849` | | `9000` |
| Xem thông tin | `/send 00000102` | `53 56 30 31 09` | `9000` |
| Nhập môn 1, điểm 8 | `/send 0001000002010800` | `01 08` | `9000` |
| Nhập môn 2, điểm 6 | `/send 0001000002020600` | `01 08 02 06` | `9000` |
| Nhập môn 4, điểm 9 | `/send 0001000002040900` | `01 08 02 06 04 09` | `9000` |
| In điểm | `/send 0002000000` | `01 08 02 06 04 09` | `9000` |
| Nhập trùng môn 1 | `/send 0001000002010500` | | `6984` |
| Sửa môn 2 thành 10 | `/send 0003000002020A00` | `01 08 02 0A 04 09` | `9000` |
| Sửa môn 7 (chưa có) | `/send 0003000002070500` | | `6A83` |
| Xoá môn 1 | `/send 00040000010100` | `02 0A 04 09` | `9000` |
| Xoá môn 7 (chưa có) | `/send 00040000010700` | | `6A83` |

- Khi đã nhập đủ số môn thi (mặc định 9), nhập thêm sẽ trả về `6A84`.
- Khi xoá, các môn phía sau được dồn lên nên mảng không có chỗ trống ở giữa.
- Điểm lưu trong EEPROM nên không mất khi reset thẻ.
- Đề không quy định thang điểm nên applet không kiểm tra điểm có nằm trong 0–10 hay không.

## 4. Kiến thức chính

**Phương thức `install`** được JCRE gọi khi cài đặt applet, tương tự `main` trong Java. Nó tạo thực thể applet bằng `new`, và hàm tạo gọi `register` để đăng ký với JCRE.

**Hai cách đăng ký**

| Phương thức | AID sử dụng |
|---|---|
| `register()` | AID mặc định trong file CAP |
| `register(bArray, bOffset, bLength)` | AID trong tham số cài đặt |

**Định dạng tham số cài đặt trong `bArray`**, với ví dụ ở mục 2 (thông tin điều khiển do trình cài đặt quy định, ở đây giả sử trống):

| Li | AID | Lc | Thông tin điều khiển | La | Dữ liệu applet |
|---|---|---|---|---|---|
| `08` | `44 49 45 4D 5F 54 48 49` | `00` | (trống) | `05` | `53 56 30 31 09` |

Hàm tạo đọc lần lượt Li, Lc, La để tìm vị trí dữ liệu applet. Nếu La = 0 thì dùng giá trị mặc định trong code.

**Vì sao tạo đối tượng trong hàm tạo?** Bộ nhớ được cấp phát ngay khi cài đặt. Nếu thiếu bộ nhớ, việc cài đặt thất bại và JCRE thu hồi toàn bộ, thay vì applet bị lỗi giữa chừng khi đang chạy.

## 5. Bảng mã trạng thái (SW)

| SW | Ý nghĩa | Applet |
|---|---|---|
| `9000` | Thành công | Tất cả |
| `6D00` | INS không được hỗ trợ | Tất cả |
| `6700` | Sai độ dài dữ liệu | Applet3 |
| `6984` | ID môn học bị trùng | Applet3 |
| `6A83` | Không tìm thấy môn học | Applet3 |
| `6A84` | Đã nhập đủ số môn thi | Applet3 |
