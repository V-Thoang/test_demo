# Hệ thống đặt vé xem phim (Java)

Đồ án môn Cấu trúc dữ liệu và giải thuật, đề tài 10.
Bảng băm và hàng đợi vòng do nhóm tự cài đặt, không dùng thư viện ngoài.

## 1. Cấu trúc thư mục

```text
rapphim/
├── README.md
├── docs/
│   └── ket_qua_do.csv
├── dulieu/
│   ├── phong.csv
│   ├── suat.csv
│   ├── ve.csv
│   └── hangcho.csv
├── src/
│   ├── Main.java
│   ├── Menu.java
│   ├── cautruc/
│   │   ├── BangBam.java
│   │   └── HangDoi.java
│   ├── dulieu_io/
│   │   └── DocDuLieu.java
│   ├── mohinh/
│   │   ├── LuotCho.java
│   │   ├── PhongChieu.java
│   │   ├── SoDoGhe.java
│   │   ├── SuatChieu.java
│   │   ├── TrangThaiGhe.java
│   │   ├── TrangThaiVe.java
│   │   └── Ve.java
│   ├── nghiepvu/
│   │   └── QuanLyDatVe.java
│   └── ngoaile/
│       ├── HetGheException.java
│       ├── RapPhimException.java
│       └── VeKhongHopLeException.java
└── test/
    ├── DoHieuNang.java
    ├── KiemThuBangBam.java
    ├── KiemThuHangDoi.java
    └── KiemThuSoDoGhe.java
```

## 2. Yêu cầu

JDK 16 trở lên.

## 3. Biên dịch

Mở terminal tại **thư mục chứa `rapphim`** (không phải bên trong `rapphim`).

Windows PowerShell:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java rapphim\src, rapphim\test | ForEach-Object FullName)
```

Linux / macOS:

```bash
javac -encoding UTF-8 -d out $(find rapphim/src rapphim/test -name "*.java")
```

## 4. Chạy chương trình

```bash
java -cp out Main
```

## 5. Kiểm thử và đo hiệu năng

```bash
java -ea -cp out KiemThuBangBam
java -ea -cp out KiemThuHangDoi
java -ea -cp out KiemThuSoDoGhe
java -cp out test.DoHieuNang
```

## 6. Chức năng

1. Xem sơ đồ ghế: `.` trống, `X` đã đặt, `?` đang giữ.
2. Đặt 1 ghế hoặc k ghế liền nhau gần giữa phòng.
3. Giữ ghế tạm thời hoặc xác nhận vé đang giữ.
4. Hủy vé, tự cấp ghế cho người đầu hàng chờ.
5. Tra cứu vé theo mã.
6. Thống kê tỉ lệ lấp đầy theo suất.

Chọn `0` để thoát.

## 7. Định dạng dữ liệu

| File | Các cột |
| --- | --- |
| phong.csv | maPhong, tenPhong, soHang, soCot, loaiPhong |
| suat.csv | maSuat, maPhong, tenPhim, thoiGianBatDau, giaVeCoBan |
| ve.csv | maVe, maSuat, tenKhach, soDienThoai, maGhe, giaVe, thoiGianDat, trangThai |
| hangcho.csv | maSuat, tenKhach, soDienThoai, maGhe |