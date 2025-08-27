package db;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Customer;
import model.Item;
import model.Order;

public class DBConnection {

    private static DBConnection instance;

    private final ObservableList<Customer> customerObservableList = FXCollections.observableArrayList();

    private final ObservableList<Item> itemObservableList = FXCollections.observableArrayList();

    private final ObservableList<Order> orderObservableList = FXCollections.observableArrayList();

    private  DBConnection() {
    }
    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public ObservableList<Customer> getCustomerObservableList() {
        return customerObservableList;
    }

    public ObservableList<Item> getItemObservableList() {
        return itemObservableList;
    }

    public ObservableList<Order> getOrderObservableList() {
        return orderObservableList;
    }
}
