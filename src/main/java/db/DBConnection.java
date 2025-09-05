package db;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Customer;
import model.Item;
import model.Order;

public class DBConnection {

    private static DBConnection instance;

    private ObservableList<Customer> customerObservableList = null;
    private ObservableList<Order> orderObservableList = null;
    private ObservableList<Item>  itemObservableList = null;

    private  DBConnection() {
        customerObservableList = FXCollections.observableArrayList();
        orderObservableList = FXCollections.observableArrayList();
        itemObservableList = FXCollections.observableArrayList();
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
