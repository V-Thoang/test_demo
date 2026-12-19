# Hệ Thống Quản Lý Đặt Vé Rạp Phim (Java Thuần)

Dự án quản lý đặt vé rạp chiếu phim cài đặt bằng **Java thuần** (không dùng thư viện ngoài, không dùng `ArrayList`, `HashMap`, `HashSet`, `Queue`, `Stack`, `LinkedList` trong cấu trúc dữ liệu và nghiệp vụ chính).

## 1. Cấu trúc thư mục

```text
rapphim/
├── docs/
│   ├── ket_qua_do.csv          # Kết quả đo thực nghiệm hiệu năng (Locale.US)
│   └── so_do_lop.png
├── dulieu/
│   ├── phong.csv               # Danh sách phòng chiếu
│   ├── suat.csv                # Danh sách suất chiếu
│   ├── ve.csv                  # Dữ liệu vé
│   └── hangcho.csv             # Dữ liệu hàng đợi chờ FIFO
├── src/
│   ├── Main.java               # Điểm vào chương trình (menu, --demo, --thuc-nghiem)
│   ├── cautruc/
│   │   ├── BangBam.java        # Bảng băm nối kết (separate chaining, load factor > 0.75 rehash)
│   │   └── HangDoi.java        # Hàng đợi vòng dùng mảng + head + size
│   ├── dulieu_io/
│   │   └── DocDuLieu.java      # Đọc CSV bằng BufferedReader + StringTokenizer, ghi bằng StringBuilder
│   ├── giaodien/
│   │   ├── HienThiSoDo.java    # Hiển thị sơ đồ ghế 3 trạng thái
│   │   └── Menu.java           # Menu tương tác dòng lệnh
│   ├── mohinh/
│   │   ├── LuotCho.java
│   │   ├── PhongChieu.java
│   │   ├── SoDoGhe.java        # Mảng 2 chiều + Sliding Window O(m*n) tìm k ghế gần tâm
│   │   ├── SuatChieu.java
│   │   ├── TrangThaiGhe.java   # TRONG, DA_DAT, DANG_GIU
│   │   ├── TrangThaiVe.java    # DA_DAT, DA_HUY, DANG_GIU
│   │   └── Ve.java
│   ├── nghiepvu/
│   │   ├── QuanLyDatVe.java    # Nghiệp vụ đặt/hủy/tra cứu/giữ ghế 300s/hàng chờ FIFO
│   │   ├── QuyDinhDatVe.java   # Record quy định giữ ghế 300 giây, chống ghế lẻ, VIP
│   │   └── ThongKe.java        # Thống kê tỷ lệ lấp đầy T = (S_da_dat / S_tong) * 100%
│   ├── ngoaile/
│   │   ├── HetGheException.java
│   │   ├── RapPhimException.java
│   │   └── VeKhongHopLeException.java
│   └── thucnghiem/
│       ├── DoThoiGian.java     # Benchmark System.nanoTime() sau warm-up JVM, xuất ket_qua_do.csv
│       ├── SinhDuLieu.java     # Sinh dữ liệu giả lập thuần mảng
│       ├── TimGheThuTungDoan.java # Cửa sổ trượt O(m*n)
│       └── TimKiemTuanTu.java  # Tìm kiếm tuần tự / vét cạn đối chứng
└── test/
    ├── KiemThuBangBam.java
    ├── KiemThuDatVe.java
    ├── KiemThuHangDoi.java
    └── KiemThuSoDoGhe.java
```

## 2. Chức năng chính
1. **Hiển thị sơ đồ ghế 3 trạng thái**: Trống `[.]`, Đã đặt `[X]`, Đang giữ `[G]`.
2. **Gợi ý nhóm $k$ ghế trống liền nhau gần trung tâm phòng nhất**: dùng thuật toán cửa sổ trượt $O(m \times n)$ cực tiểu hóa $d^2 = (x_g - x_p)^2 + (y_g - y_p)^2$.
3. **Đặt vé, hủy vé, tra cứu vé**: mọi thao tác lưu và tra cứu vé đi qua `cautruc.BangBam`.
4. **Hàng chờ FIFO**: xem danh sách chờ theo thứ tự đăng ký qua `HangDoi.getAt(i)` và tự động cấp ghế cho người đứng đầu hàng chờ khi có vé hủy hoặc hết hạn giữ ghế.
5. **Tạo nhiều suất chiếu & giữ ghế tạm thời 5 phút (300 giây)**: vé giữ tạm (`DANG_GIU`) nếu xác nhận (`xacNhanDatVe`) trước 300 giây sẽ chuyển thành `DA_DAT` và không bị hủy; hỗ trợ lệnh tua thời gian demo (`tuaThoiGian`) để kiểm tra nhanh.
6. **Thống kê tỷ lệ lấp đầy**: tính $T = (S_{\text{đã đặt}} / S_{\text{tổng}}) \times 100\%$ và doanh thu theo từng suất chiếu.

## 3. Hướng dẫn biên dịch với `javac`

Mở terminal tại thư mục gốc `C:\film\rapphim`:

```powershell
# Tạo thư mục chứa file .class (có thể dùng $env:TEMP\rapphim_out nếu không muốn tạo thư mục trong dự án)
mkdir out

# Biên dịch toàn bộ mã nguồn trong src/ và test/
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src, test | ForEach-Object FullName)
```

Trên Linux / macOS:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name "*.java")
```

## 4. Hướng dẫn chạy chương trình, kiểm thử và đo thực nghiệm

### Chạy chương trình chính (`Main`)
```bash
# Chế độ menu tương tác đầy đủ
java -cp out Main

# Chế độ xem nhanh thống kê, sơ đồ ghế, gợi ý ghế và hàng chờ FIFO
java -cp out Main --demo

# Chạy đo thực nghiệm từ Main và ghi ra docs/ket_qua_do.csv
java -cp out Main --thuc-nghiem
```

### Chạy các bộ kiểm thử thuần Java (`test/`)
```bash
java -ea -cp out KiemThuBangBam
java -ea -cp out KiemThuHangDoi
java -ea -cp out KiemThuSoDoGhe
java -ea -cp out KiemThuDatVe
```

### Chạy đo thực nghiệm độc lập (`DoThoiGian`)
```bash
# Mặc định xuất kết quả ra docs/ket_qua_do.csv
java -cp out thucnghiem.DoThoiGian

# Hoặc chỉ định đường dẫn file CSV đầu ra tùy chọn
java -cp out thucnghiem.DoThoiGian docs/ket_qua_do.csv
```
