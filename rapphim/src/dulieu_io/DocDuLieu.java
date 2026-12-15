package dulieu_io;

import ngoaile.RapPhimException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Đọc và ghi CSV UTF-8, hỗ trợ dấu phẩy, dấu ngoặc kép và xuống dòng trong ô. */
public class DocDuLieu {
    private final Path thuMucDuLieu;

    public DocDuLieu() {
        this(chonThuMucDuLieu());
    }

    public DocDuLieu(Path thuMucDuLieu) {
        this.thuMucDuLieu = thuMucDuLieu.toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.thuMucDuLieu);
        } catch (IOException e) {
            throw new RapPhimException("Không tạo được thư mục dữ liệu: " + this.thuMucDuLieu, e);
        }
    }

    public Path getThuMucDuLieu() { return thuMucDuLieu; }

    public List<List<String>> docCsv(String tenFile) {
        Path tep = duongDanAnToan(tenFile);
        if (!Files.exists(tep)) return List.of();
        try {
            String noiDung = Files.readString(tep, StandardCharsets.UTF_8);
            if (!noiDung.isEmpty() && noiDung.charAt(0) == '\ufeff') noiDung = noiDung.substring(1);
            return phanTichCsv(noiDung, tep);
        } catch (IOException e) {
            throw new RapPhimException("Không đọc được file " + tep + ".", e);
        }
    }

    public void ghiCsv(String tenFile, List<String> tieuDe, List<List<String>> cacDong) {
        Path tep = duongDanAnToan(tenFile);
        Path tepTam = null;
        try {
            Files.createDirectories(thuMucDuLieu);
            tepTam = Files.createTempFile(thuMucDuLieu, tenFile, ".tmp");
            try (var writer = Files.newBufferedWriter(tepTam, StandardCharsets.UTF_8)) {
                ghiDong(writer, tieuDe);
                for (List<String> dong : cacDong) ghiDong(writer, dong);
            }
            try {
                Files.move(tepTam, tep, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tepTam, tep, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new RapPhimException("Không ghi được file " + tep + ".", e);
        } finally {
            if (tepTam != null) {
                try { Files.deleteIfExists(tepTam); } catch (IOException ignored) { }
            }
        }
    }

    private Path duongDanAnToan(String tenFile) {
        if (tenFile == null || tenFile.isBlank() || tenFile.equals(".") || tenFile.equals("..")
                || !Path.of(tenFile).getFileName().toString().equals(tenFile)
                || !tenFile.matches("[A-Za-z0-9_-]+\\.csv")) {
            throw new IllegalArgumentException("Tên file CSV không hợp lệ.");
        }
        return thuMucDuLieu.resolve(tenFile);
    }

    private static Path chonThuMucDuLieu() {
        Path cwd = Path.of("").toAbsolutePath().normalize();
        if (Files.isDirectory(cwd.resolve("dulieu"))) return cwd.resolve("dulieu");
        if (Files.isDirectory(cwd.resolve("rapphim").resolve("dulieu"))) return cwd.resolve("rapphim").resolve("dulieu");
        return cwd.resolve("dulieu");
    }

    private static void ghiDong(java.io.BufferedWriter writer, List<String> dong) throws IOException {
        for (int i = 0; i < dong.size(); i++) {
            if (i > 0) writer.write(',');
            String giaTri = dong.get(i) == null ? "" : dong.get(i);
            boolean canBao = giaTri.indexOf(',') >= 0 || giaTri.indexOf('"') >= 0
                    || giaTri.indexOf('\n') >= 0 || giaTri.indexOf('\r') >= 0;
            if (canBao) {
                writer.write('"');
                writer.write(giaTri.replace("\"", "\"\""));
                writer.write('"');
            } else {
                writer.write(giaTri);
            }
        }
        writer.newLine();
    }

    private static List<List<String>> phanTichCsv(String noiDung, Path tep) {
        List<List<String>> cacDong = new ArrayList<>();
        List<String> dong = new ArrayList<>();
        StringBuilder truong = new StringBuilder();
        boolean trongNgoac = false;
        boolean coKyTu = false;

        for (int i = 0; i < noiDung.length(); i++) {
            char c = noiDung.charAt(i);
            if (trongNgoac) {
                if (c == '"') {
                    if (i + 1 < noiDung.length() && noiDung.charAt(i + 1) == '"') {
                        truong.append('"');
                        i++;
                    } else {
                        trongNgoac = false;
                    }
                } else {
                    truong.append(c);
                }
                coKyTu = true;
            } else if (c == '"' && truong.length() == 0) {
                trongNgoac = true;
                coKyTu = true;
            } else if (c == ',') {
                dong.add(truong.toString());
                truong.setLength(0);
                coKyTu = true;
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < noiDung.length() && noiDung.charAt(i + 1) == '\n') i++;
                dong.add(truong.toString());
                if (coKyTu || dong.stream().anyMatch(v -> !v.isEmpty())) cacDong.add(dong);
                dong = new ArrayList<>();
                truong.setLength(0);
                coKyTu = false;
            } else {
                truong.append(c);
                coKyTu = true;
            }
        }
        if (trongNgoac) throw new RapPhimException("File CSV có dấu ngoặc kép chưa đóng: " + tep);
        if (coKyTu || !dong.isEmpty() || truong.length() > 0) {
            dong.add(truong.toString());
            cacDong.add(dong);
        }
        return cacDong;
    }
}
