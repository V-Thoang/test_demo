# Hệ thống đặt vé xem phim

Ứng dụng Java dòng lệnh cho đề tài môn Cấu trúc dữ liệu và Giải thuật. Chương trình quản lý phòng, suất chiếu, sơ đồ ghế, vé, danh sách chờ và lượt giữ ghế tạm.

## Chạy chương trình

Cần JDK 17 trở lên. Mở PowerShell tại thư mục dự án rồi chạy:

```powershell
Set-Location .\rapphim
$sourceFiles = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName.Substring((Get-Location).Path.Length + 1) }
New-Item -ItemType Directory -Force .\out | Out-Null
javac -encoding UTF-8 -d .\out $sourceFiles
java '-Dfile.encoding=UTF-8' -cp .\out Main
```

Lần chạy đầu tự tạo ba phòng; mỗi phòng có ba suất mẫu lúc `09:00`, `14:00` và `19:00`, với ba phim `Mẹ Mìn`, `Con Mắt Thứ 3` và `Trại Giam Hạnh Phúc` được luân phiên giữa các phòng. Các suất đã qua trong ngày được chuyển sang ngày kế tiếp. Chọn `0` trong menu để lưu và thoát. Dữ liệu CSV nằm trong `rapphim/dulieu` khi chạy từ thư mục dự án hoặc trong `dulieu` khi chạy từ `rapphim`.

Khi chạy phiên bản mới, các suất mẫu cũ `SC001`–`SC009` dùng tên phim mẫu cũ sẽ được cập nhật sang ba tên phim trên. Mã suất, vé và trạng thái ghế được giữ nguyên; các lịch phim khác không bị thay đổi.

Để bổ sung các khung giờ mẫu cho phòng đang có dữ liệu, chọn `14` → `3`, rồi nhập mã phòng. Chương trình bỏ qua suất trùng thời điểm trong cùng phòng. Bạn cũng có thể chọn `14` → `2` để tự thêm một suất với phim và giờ chiếu tùy ý.

Trong IntelliJ IDEA, mở dự án, chọn JDK 17 trở lên và chạy lớp `Main` trong `rapphim/src`.

## Biên dịch và chạy kiểm thử

Từ thư mục gốc dự án, dùng PowerShell:

```powershell
Set-Location .\rapphim
$sourceFiles = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName.Substring((Get-Location).Path.Length + 1) }
$testFiles = Get-ChildItem .\test -Recurse -Filter *.java | ForEach-Object { $_.FullName.Substring((Get-Location).Path.Length + 1) }
New-Item -ItemType Directory -Force .\out | Out-Null
javac -Xlint:all -encoding UTF-8 -d .\out ($sourceFiles + $testFiles)
java '-Dfile.encoding=UTF-8' -cp .\out KiemThuDuAn
```

Bộ kiểm thử tự chạy, không cần JUnit hay thư viện ngoài. Dữ liệu kiểm thử được tạo trong thư mục tạm và xóa sau mỗi nhóm kiểm thử.

## Chức năng

- Quản lý nhiều phòng và nhiều suất chiếu trong cùng một phòng; lịch mẫu có các khung sáng, chiều, tối, mỗi suất giữ sơ đồ ghế riêng.
- Đặt một nhóm ghế liền nhau gần tâm phòng, tra cứu vé theo mã và hủy vé.
- Khi hủy vé hoặc lượt giữ ghế, hệ thống xét yêu cầu đầu hàng chờ theo FIFO. Nếu yêu cầu đầu chưa đủ ghế liền nhau, các yêu cầu sau tiếp tục chờ.
- Giữ ghế tối đa 5 phút, xác nhận thành vé, hủy lượt giữ hoặc tự động giải phóng khi hết hạn. Thời điểm hết hạn được lưu để xử lý đúng sau khi khởi động lại.
- Thống kê số ghế trống, đã đặt, đang giữ, số yêu cầu chờ và tỷ lệ lấp đầy.
- Đọc/ghi CSV UTF-8; các file CSV được thay thế nguyên tử từng file để giảm nguy cơ ghi dở.

## Cấu trúc dữ liệu và độ phức tạp

| Cấu trúc / thuật toán | Cách dùng | Độ phức tạp |
| --- | --- | --- |
| Mảng hai chiều `TrangThaiGhe[][]` | Trạng thái ghế riêng cho mỗi suất; đọc hoặc đổi một ghế | O(1) mỗi thao tác |
| Cửa sổ trượt | Tìm k ghế trống liên tiếp gần tâm phòng | O(m × n) thời gian, O(1) bộ nhớ phụ |
| `BangBam<K,V>` tự cài đặt | Bảng băm dùng chaining và tự mở rộng; lưu/tra cứu/hủy vé | O(1) trung bình, O(N) trường hợp xấu |
| `HangDoi<T>` tự cài đặt | Danh sách liên kết đơn có đầu và cuối; quản lý FIFO | O(1) enqueue, dequeue và peek |

Thuật toán tìm ghế so sánh bình phương khoảng cách đến tâm phòng để tránh căn bậc hai. Nếu nhiều nhóm có cùng khoảng cách, chương trình chọn nhóm xuất hiện trước theo thứ tự hàng rồi cột.

## File dữ liệu

- `phong.csv`: mã phòng, tên phòng, số hàng và số ghế mỗi hàng.
- `suat.csv`: mã suất, phim, thời gian chiếu và phòng.
- `ve.csv`: vé còn hiệu lực và các ghế của vé.
- `hangcho.csv`: yêu cầu chờ theo thứ tự đăng ký.
- `giu.csv`: lượt giữ ghế và thời điểm hết hạn.

Không nhập công thức hoặc dữ liệu nhạy cảm vào CSV. Đây là ứng dụng học tập lưu cục bộ, chưa có tài khoản, thanh toán hay cơ sở dữ liệu nhiều người dùng.

## Chạy thực nghiệm thuật toán

Sau khi biên dịch, từ thư mục `rapphim` chạy:

```powershell
java -cp .\out thucnghiem.DoThoiGian
```

Chương trình tạo dữ liệu ghế giả lập, làm nóng JVM, đo mỗi thuật toán nhiều lần, rồi ghi thời gian trung bình và kết quả vào `rapphim/docs/ket_qua_do.csv`. Thời gian chạy vẫn có thể khác nhau giữa máy và các lần chạy.
