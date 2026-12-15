import mohinh.CumGhe;
import mohinh.SoDoGhe;
import mohinh.TrangThaiGhe;
import thucnghiem.SinhDuLieu;
import thucnghiem.TimGheThuTungDoan;
import java.util.Optional;
import java.util.Random;

public class KiemThuSoDoGhe {
    static void chay() {
        SoDoGhe soDo = new SoDoGhe(3, 7);
        KiemThuHoTro.bangNhau(soDo.timCumGheTrongGanTam(3), Optional.of(new CumGhe(1, 2, 3)),
                "Chọn cụm ba ghế chính giữa phòng");
        soDo.datTrangThai(1, 3, TrangThaiGhe.DA_DAT);
        KiemThuHoTro.bangNhau(soDo.timCumGheTrongGanTam(3), TimGheThuTungDoan.tim(soDo, 3),
                "Cửa sổ trượt khớp với thuật toán duyệt từng đoạn sau khi đặt ghế");

        SoDoGhe tie = new SoDoGhe(4, 4);
        KiemThuHoTro.bangNhau(tie.timCumGheTrongGanTam(2), Optional.of(new CumGhe(1, 1, 2)),
                "Khi khoảng cách bằng nhau chọn hàng/cột xuất hiện trước");
        KiemThuHoTro.nemRa(IllegalArgumentException.class, () -> tie.timCumGheTrongGanTam(0), "Từ chối k bằng 0");
        tie.datTrangThai(java.util.List.of("A01", "A02", "A03", "A04", "B01", "B02", "B03", "B04",
                "C01", "C02", "C03", "C04", "D01", "D02", "D03", "D04"), TrangThaiGhe.DA_DAT);
        KiemThuHoTro.dung(tie.timCumGheTrongGanTam(1).isEmpty(), "Không trả cụm khi toàn bộ ghế đã đặt");

        Random random = new Random(90210L);
        for (int lan = 0; lan < 500; lan++) {
            int hang = random.nextInt(10) + 1;
            int cot = random.nextInt(12) + 1;
            int k = random.nextInt(cot) + 1;
            SoDoGhe ngauNhien = SinhDuLieu.taoSoDo(hang, cot, random.nextDouble(), random.nextLong());
            if (random.nextBoolean()) {
                ngauNhien.datTrangThai(random.nextInt(hang), random.nextInt(cot), TrangThaiGhe.DANG_GIU);
            }
            KiemThuHoTro.bangNhau(ngauNhien.timCumGheTrongGanTam(k), TimGheThuTungDoan.tim(ngauNhien, k),
                    "Hai thuật toán phải trả cùng kết quả ở lần ngẫu nhiên " + lan);
        }
        KiemThuHoTro.bangNhau(SoDoGhe.tenHang(26), "AA", "Đổi chỉ số hàng lớn hơn Z");
        KiemThuHoTro.bangNhau(new SoDoGhe(27, 1).toaDoGhe("AA01")[0], 26, "Đọc mã ghế nhiều ký tự hàng");
    }
}
