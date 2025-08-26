package model;

public class Order {
    private String id;
    private String customerId;
    private String itemId;
    private int qty;
    private double price;

    public Order() {}

    public Order(String id, String customerId, String itemId, int qty, double price) {
        this.id = id;
        this.customerId = customerId;
        this.itemId = itemId;
        this.qty = qty;
        this.price = price;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getTotal() { return price * qty; }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", customerId='" + customerId + '\'' +
                ", itemId='" + itemId + '\'' +
                ", qty=" + qty +
                ", price=" + price +
                '}';
    }
}
