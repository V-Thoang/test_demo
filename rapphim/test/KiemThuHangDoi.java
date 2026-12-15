import cautruc.HangDoi;
import java.util.NoSuchElementException;

public class KiemThuHangDoi {
    static void chay() {
        HangDoi<String> hang = new HangDoi<>();
        KiemThuHoTro.dung(hang.isEmpty(), "Hàng mới phải rỗng");
        KiemThuHoTro.nemRa(NoSuchElementException.class, hang::peek, "peek hàng rỗng");
        KiemThuHoTro.nemRa(NoSuchElementException.class, hang::dequeue, "dequeue hàng rỗng");
        hang.enqueue("khach-1");
        hang.enqueue("khach-2");
        hang.enqueue("khach-3");
        KiemThuHoTro.bangNhau(hang.peek(), "khach-1", "peek không làm mất phần tử đầu");
        KiemThuHoTro.bangNhau(hang.toList(), java.util.List.of("khach-1", "khach-2", "khach-3"), "Thứ tự FIFO");
        KiemThuHoTro.bangNhau(hang.dequeue(), "khach-1", "dequeue lấy phần tử cũ nhất");
        KiemThuHoTro.bangNhau(hang.dequeue(), "khach-2", "FIFO phần tử thứ hai");
        KiemThuHoTro.bangNhau(hang.dequeue(), "khach-3", "FIFO phần tử cuối");
        KiemThuHoTro.dung(hang.isEmpty() && hang.size() == 0, "Hàng rỗng sau khi lấy hết");
        hang.enqueue("khach-4");
        KiemThuHoTro.bangNhau(hang.dequeue(), "khach-4", "Hàng tiếp tục dùng được sau khi rỗng");
    }
}
