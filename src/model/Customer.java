package model;

/** Lớp trừu tượng lưu thông tin khách hàng giao dịch với cửa hàng phế liệu. */
public abstract class Customer {
    private final String customerId;
    private final String name;
    private final String phone;
    private final String address;

    public Customer(String customerId, String name, String phone, String address) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã khách hàng không được để trống.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên khách hàng không được để trống.");
        }
        this.customerId = customerId.trim();
        this.name = name.trim();
        this.phone = phone == null ? "" : phone.trim();
        this.address = address == null ? "" : address.trim();
    }

    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }

    public abstract void displayInfo();
}
