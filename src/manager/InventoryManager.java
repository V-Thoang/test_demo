package manager;

import event.EventManager;
import event.ShopEvent;

/** Quản lý khối lượng tồn của một loại phế liệu. */
public class InventoryManager {
    private final String idItem;
    private double khoiLuong;
    private final double sucChuaToiDa;

    public InventoryManager(String idItem, double khoiLuong, double sucChuaToiDa) {
        if (idItem == null || idItem.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã mặt hàng không được để trống.");
        }
        if (khoiLuong < 0) throw new IllegalArgumentException("Khối lượng tồn không được âm.");
        if (sucChuaToiDa <= 0) throw new IllegalArgumentException("Sức chứa phải lớn hơn 0.");
        this.idItem = idItem.trim();
        this.khoiLuong = khoiLuong;
        this.sucChuaToiDa = sucChuaToiDa;
    }

    public void addStock(double weight, EventManager eventManager) {
        if (weight <= 0) throw new IllegalArgumentException("Khối lượng nhập phải lớn hơn 0.");
        khoiLuong += weight;
        if (khoiLuong > sucChuaToiDa) {
            String message = String.format("CẢNH BÁO: Mặt hàng %s vượt sức chứa: %.2f / %.2f kg",
                    idItem, khoiLuong, sucChuaToiDa);
            if (eventManager == null) System.out.println(message);
            else eventManager.publish(new ShopEvent("OUT_OF_CAPACITY", message));
        }
    }

    public void addStock(double weight) { addStock(weight, null); }

    public void removeStock(double weight) {
        if (weight <= 0) throw new IllegalArgumentException("Khối lượng xuất phải lớn hơn 0.");
        if (weight > khoiLuong) throw new IllegalArgumentException("Kho không đủ hàng để xuất.");
        khoiLuong -= weight;
    }

    public void updateStock(double newWeight) {
        if (newWeight < 0) throw new IllegalArgumentException("Khối lượng tồn không được âm.");
        khoiLuong = newWeight;
        if (khoiLuong > sucChuaToiDa) {
            System.out.printf("CẢNH BÁO: Mặt hàng %s vượt sức chứa: %.2f / %.2f kg%n",
                    idItem, khoiLuong, sucChuaToiDa);
        }
    }

    public double checkStock() { return khoiLuong; }
    public String getIdItem() { return idItem; }
    public double getKhoiLuong() { return khoiLuong; }
    public double getSucChuaToiDa() { return sucChuaToiDa; }
}