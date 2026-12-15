import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

final class KiemThuHoTro {
    private KiemThuHoTro() { }

    static void dung(boolean dieuKien, String thongDiep) {
        if (!dieuKien) throw new AssertionError(thongDiep);
    }

    static void bangNhau(Object thucTe, Object mongDoi, String thongDiep) {
        if (!java.util.Objects.equals(thucTe, mongDoi)) {
            throw new AssertionError(thongDiep + " (mong đợi=" + mongDoi + ", thực tế=" + thucTe + ")");
        }
    }

    static <T extends Throwable> T nemRa(Class<T> kieu, Runnable thaoTac, String thongDiep) {
        try {
            thaoTac.run();
        } catch (Throwable e) {
            if (kieu.isInstance(e)) return kieu.cast(e);
            throw new AssertionError(thongDiep + ": ném sai loại ngoại lệ " + e.getClass().getName(), e);
        }
        throw new AssertionError(thongDiep + ": không ném ngoại lệ");
    }

    static Path taoThuMucTam(String ten) throws IOException {
        Path coSo = Files.isDirectory(Path.of("test")) ? Path.of("test") : Path.of("rapphim", "test");
        Files.createDirectories(coSo);
        return Files.createTempDirectory(coSo, "rapphim-" + ten + "-");
    }

    static void xoaThuMuc(Path thuMuc) throws IOException {
        if (thuMuc == null || !Files.exists(thuMuc)) return;
        Path gocAnToan = (Files.isDirectory(Path.of("test")) ? Path.of("test") : Path.of("rapphim", "test"))
                .toAbsolutePath().normalize();
        Path mucTieu = thuMuc.toAbsolutePath().normalize();
        if (!mucTieu.startsWith(gocAnToan) || mucTieu.equals(gocAnToan)) {
            throw new IOException("Từ chối xóa dữ liệu ngoài thư mục tạm kiểm thử: " + mucTieu);
        }
        try (Stream<Path> cacDuongDan = Files.walk(thuMuc)) {
            for (Path duongDan : cacDuongDan.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(duongDan);
            }
        }
    }
}
