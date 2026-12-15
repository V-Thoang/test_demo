package mohinh;

import java.util.ArrayList;
import java.util.List;

/** Một đoạn ghế liên tiếp trên cùng một hàng; chỉ số hàng/cột bắt đầu từ 0. */
public record CumGhe(int hang, int cotBatDau, int soLuong) {
    public CumGhe {
        if (hang < 0 || cotBatDau < 0 || soLuong < 1) {
            throw new IllegalArgumentException("Tọa độ cụm ghế không hợp lệ.");
        }
    }

    public List<String> maGhe() {
        List<String> ketQua = new ArrayList<>(soLuong);
        for (int cot = cotBatDau; cot < cotBatDau + soLuong; cot++) {
            ketQua.add(SoDoGhe.tenGhe(hang, cot));
        }
        return List.copyOf(ketQua);
    }
}
