package model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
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
