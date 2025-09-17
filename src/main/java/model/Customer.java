package model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Customer {
    private String id;
    private String name;
    private String address;
    private Double salary;

    @Override
    public String toString() {
        return "Customer{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", salary=" + salary +
                '}';
    }

    public Customer(String id, String name, String address, Double salary) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.salary = salary;
    }

    public Customer() {
    }
}
