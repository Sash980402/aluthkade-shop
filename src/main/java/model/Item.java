package model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Item {
    private String id;
    private String name;
    private String title;
    private int quantity;
    private double price;

    @Override
    public String toString() {
        return "Item{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", title='" + title + '\'' +
                ", quantity='" + quantity + '\'' +
                ", price=" + price +
                '}';
    }

    public Item(String id, String name, String title, int quantity, double price) {
        this.id = id;
        this.name = name;
        this.title = title;
        this.quantity = quantity;
        this.price = price;
    }

    public Item() {
    }
}
