package controller;

import db.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Order;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class OrderController implements Initializable {

    @FXML
    public TableView tblOrder;

    @FXML
    private TableColumn colId;

    @FXML
    private TableColumn colCustomer;

    @FXML
    private TableColumn colItem;

    @FXML
    private TableColumn colQty;

    @FXML
    private TableColumn colTotal;

    @FXML
    private TextField txtId;

    @FXML
    private TextField txtCustomer;

    @FXML
    private TextField txtItem;

    @FXML
    private TextField txtQty;

    @FXML
    private TextField txtPrice;

    @FXML
    private TextField txtSearch;

    private Order selectedRow = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        setupTable();
        setupSelection();



    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory("id"));
        colCustomer.setCellValueFactory(new PropertyValueFactory("customerId"));
        colItem.setCellValueFactory(new PropertyValueFactory("itemId"));
        colQty.setCellValueFactory(new PropertyValueFactory("qty"));
        colTotal.setCellValueFactory(new PropertyValueFactory("total"));


        colTotal.setCellFactory(column -> new TableCell<Order, Double>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                } else {
                    setText(String.format("Rs%,.2f", value));
                }
            }
        });

        tblOrder.setItems(getAllOrders());
    }

    private void setupSelection() {
        tblOrder.getSelectionModel().selectedItemProperty().addListener((obs, old, val) -> {
            if (val != null) {
                selectedRow = (Order) val;
                loadToForm(selectedRow);
            }
        });
    }

    private void loadToForm(Order row) {
        txtId.setText(row.getId());
        txtCustomer.setText(row.getCustomerId());
        txtItem.setText(row.getItemId());
        txtQty.setText(String.valueOf(row.getQty()));
        txtPrice.setText(String.valueOf(row.getPrice()));
    }



    @FXML
    void onAdd(ActionEvent e) {
        if (!validate()) return;
        Order row = buildFromForm();
        if (exists(row.getId())) {
            alert("Error", "Order ID already exists", Alert.AlertType.ERROR);
            return;
        }

        try {
            Connection con = DBConnection.getInstance().getConnection();
            PreparedStatement pstm = con.prepareStatement("INSERT INTO `order` (id, customer_id, item_id, qty, price) VALUES (?, ?, ?, ?, ?)");
            pstm.setString(1, row.getId());
            pstm.setString(2, row.getCustomerId());
            pstm.setString(3, row.getItemId());
            pstm.setInt(4, row.getQty());
            pstm.setDouble(5, row.getPrice());
            pstm.executeUpdate();
        } catch (SQLException ex) {
            alert("DB Error", ex.getMessage(), Alert.AlertType.ERROR);
            return;
        }
        setupTable();
        clear();
        alert("Success", "Order added", Alert.AlertType.INFORMATION);
    }

    @FXML
    void onUpdate(ActionEvent e) {
        if (selectedRow == null) {
            alert("Error", "Select a row to update", Alert.AlertType.ERROR);
            return;
        }
        if (!validate()) return;
        Order updated = buildFromForm();
        if (!selectedRow.getId().equals(updated.getId()) && exists(updated.getId())) {
            alert("Error", "Order ID already exists", Alert.AlertType.ERROR);
            return;
        }
        try {
            Connection con = DBConnection.getInstance().getConnection();
            PreparedStatement ps = con.prepareStatement("UPDATE `order` SET id=?, customer_id=?, item_id=?, qty=?, price=? WHERE id=?");
            ps.setString(1, updated.getId());
            ps.setString(2, updated.getCustomerId());
            ps.setString(3, updated.getItemId());
            ps.setInt(4, updated.getQty());
            ps.setDouble(5, updated.getPrice());
            ps.setString(6, selectedRow.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            alert("DB Error", ex.getMessage(), Alert.AlertType.ERROR);
            return;
        }
        setupTable();
        selectedRow = null;
        clear();
        alert("Success", "Order updated", Alert.AlertType.INFORMATION);
    }

    @FXML
    void onDelete(ActionEvent e) {
        if (selectedRow == null) {
            alert("Error", "Select a row to delete", Alert.AlertType.ERROR);
            return;
        }
        Alert c = new Alert(Alert.AlertType.CONFIRMATION, "Delete order " + selectedRow.getId() + "?", ButtonType.OK, ButtonType.CANCEL);
        c.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    Connection con = DBConnection.getInstance().getConnection();
                    PreparedStatement ps = con.prepareStatement("DELETE FROM `order` WHERE id=?");
                    ps.setString(1, selectedRow.getId());
                    ps.executeUpdate();
                } catch (SQLException ex) {
                    alert("DB Error", ex.getMessage(), Alert.AlertType.ERROR);
                    return;
                }
                setupTable();
                selectedRow = null;
                clear();
                alert("Success", "Order deleted", Alert.AlertType.INFORMATION);
            }
        });
    }

    @FXML
    void onSearch(ActionEvent e) {
        String q = txtSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            tblOrder.setItems(getAllOrders());
            return;
        }
        ObservableList<Order> filtered = FXCollections.observableArrayList();
        for (Order r : getAllOrders()) {
            if (r.getId().toLowerCase().contains(q) ||
                r.getCustomerId().toLowerCase().contains(q)) {
                filtered.add(r);
            }
        }
        tblOrder.setItems(filtered);
    }

    @FXML
    void onReload(ActionEvent e) {
        tblOrder.setItems(getAllOrders());
        clear();
        selectedRow = null;
    }

    @FXML
    void onClear(ActionEvent e) {
        clear();
        selectedRow = null;
    }

    private boolean validate() {
        if (txtId.getText().trim().isEmpty()) { alert("Validation", "Order ID required", Alert.AlertType.ERROR); txtId.requestFocus(); return false; }
        if (txtCustomer.getText().trim().isEmpty()) { alert("Validation", "Customer ID required", Alert.AlertType.ERROR); txtCustomer.requestFocus(); return false; }
        if (txtItem.getText().trim().isEmpty()) { alert("Validation", "Item ID required", Alert.AlertType.ERROR); txtItem.requestFocus(); return false; }
        if (txtQty.getText().trim().isEmpty()) { alert("Validation", "Quantity required", Alert.AlertType.ERROR); txtQty.requestFocus(); return false; }
        if (txtPrice.getText().trim().isEmpty()) { alert("Validation", "Price required", Alert.AlertType.ERROR); txtPrice.requestFocus(); return false; }
        try { int q = Integer.parseInt(txtQty.getText().trim()); if (q <= 0) { alert("Validation", "Quantity must be > 0", Alert.AlertType.ERROR); return false; } } catch (NumberFormatException ex) { alert("Validation", "Quantity must be a number", Alert.AlertType.ERROR); return false; }
        try { double p = Double.parseDouble(txtPrice.getText().trim()); if (p < 0) { alert("Validation", "Price cannot be negative", Alert.AlertType.ERROR); return false; } } catch (NumberFormatException ex) { alert("Validation", "Price must be a number", Alert.AlertType.ERROR); return false; }
        return true;
    }

    private boolean exists(String id) {
        try {
            Connection con = DBConnection.getInstance().getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM `order` WHERE id=?");
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }catch (SQLException ex){
            alert("DB Error", ex.getMessage(), Alert.AlertType.ERROR);
            return false;
        }
    }

    private Order buildFromForm() {
        String id = txtId.getText().trim();
        String customer = txtCustomer.getText().trim();
        String item = txtItem.getText().trim();
        int qty = Integer.parseInt(txtQty.getText().trim());
        double price = Double.parseDouble(txtPrice.getText().trim());
        return new Order(id, customer, item, qty, price);
    }

    private void clear() {
        txtId.clear();
        txtCustomer.clear();
        txtItem.clear();
        txtQty.clear();
        txtPrice.clear();
        txtSearch.clear();
        txtId.requestFocus();
    }

    private void alert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private ObservableList<Order> getAllOrders() {
        ObservableList<Order> list = FXCollections.observableArrayList();
        try {
            Connection con = DBConnection.getInstance().getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT id, customer_id, item_id, qty, price FROM `order` ");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Order ord =  new Order();
                ord.setId(rs.getString("id"));
                ord.setCustomerId(rs.getString("customer_id"));
                ord.setItemId(rs.getString("item_id"));
                ord.setQty(rs.getInt("qty"));
                ord.setPrice(rs.getDouble("price"));
                list.add(ord);
            }
        } catch (SQLException ex) {
            alert("DB Error", ex.getMessage(), Alert.AlertType.ERROR);
        }
        return list;
    }
}
