package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Giỏ hàng tạm thời trước khi tạo phiếu thu mua. */
public class Cart {
    private final List<CartItem> items = new ArrayList<>();

    public void addItem(ScrapItem item) {
        if (item == null) throw new IllegalArgumentException("Mặt hàng không được để trống.");
        addItem(item, item.getWeight());
    }

    public void addItem(ScrapItem item, double weightKg) {
        if (item == null) throw new IllegalArgumentException("Mặt hàng không được để trống.");
        items.add(new CartItem(item, item.getPricePerKg(), weightKg));
    }

    public void addItem(ScrapItem item, double pricePerKg, double weightKg) {
        items.add(new CartItem(item, pricePerKg, weightKg));
    }

    public void removeItem(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã mặt hàng không được để trống.");
        }
        items.removeIf(line -> line.getItem().getId().equals(id));
    }

    public double calTotal() {
        double total = 0;
        for (CartItem item : items) total += item.calPrice();
        return total;
    }

    public void showCart() {
        System.out.println("====== DANH SÁCH GIỎ HÀNG ======");
        if (items.isEmpty()) {
            System.out.println("Giỏ hàng không có gì");
            return;
        }
        for (CartItem item : items) {
            System.out.println("Mã ID: " + item.getItem().getId()
                    + " | Tên phế liệu: " + item.getItem().getName()
                    + " | Đơn giá: " + item.getPricePerKgNow() + " VND/kg"
                    + " | Khối lượng: " + item.getWeightKg() + " kg"
                    + " | Thành tiền: " + item.calPrice() + " VND");
        }
        System.out.println("TỔNG TIỀN GIỎ HÀNG: " + calTotal() + " VND");
    }

    public List<CartItem> getCart() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}