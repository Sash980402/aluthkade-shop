package controller;

import db.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Customer;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class CustomerFormController implements Initializable {

    @FXML
    public TableView tblCustomer;
    
    @FXML
    private TableColumn colid;

    @FXML
    private TableColumn colname;

    @FXML
    private TableColumn coladdress;

    @FXML
    private TableColumn colsalary;

    @FXML
    private TextField txtid;

    @FXML
    private TextField txtname;

    @FXML
    private TextField txtaddress;

    @FXML
    private TextField txtsalary;

    @FXML
    private TextField txtSearch;

    private Customer selectedCustomer = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadTable();
        setupTableSelection();

    }

    private void setupTableSelection() {
        tblCustomer.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                selectedCustomer = (Customer) newValue;
                loadCustomerToForm((Customer) newValue);
            }
        });
    }

    private void loadCustomerToForm(Customer customer) {
        txtid.setText(customer.getId());
        txtname.setText(customer.getName());
        txtaddress.setText(customer.getAddress());
        txtsalary.setText(String.valueOf(customer.getSalary()));
    }

    @FXML
    void btnAddOnAction(ActionEvent event) {
        if (validateInput()) {
            Customer customer = new Customer();
            customer.setId(txtid.getText().trim());
            customer.setName(txtname.getText().trim());
            customer.setAddress(txtaddress.getText().trim());
            customer.setSalary(Double.parseDouble(txtsalary.getText().trim()));

            if (isCustomerExists(customer.getId())) {
                showAlert("Error", "Customer with ID " + customer.getId() + " already exists!", Alert.AlertType.ERROR);
                return;
            }

            try {
                Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement("INSERT INTO customer (id,name,address,salary) VALUES (?,?,?,?)");
                ps.setString(1, customer.getId());
                ps.setString(2, customer.getName());
                ps.setString(3, customer.getAddress());
                ps.setDouble(4, customer.getSalary());
                ps.executeUpdate();
            } catch (SQLException e) {
                showAlert("DB Error", e.getMessage(), Alert.AlertType.ERROR);
                return;
            }
            loadTable();
            clearForm();
            showAlert("Success", "Customer added successfully!", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        if (selectedCustomer == null) {
            showAlert("Error", "Please select a customer to update!", Alert.AlertType.ERROR);
            return;
        }

        if (validateInput()) {
            Customer updatedCustomer = new Customer();
            updatedCustomer.setId(txtid.getText().trim());
            updatedCustomer.setName(txtname.getText().trim());
            updatedCustomer.setAddress(txtaddress.getText().trim());
            updatedCustomer.setSalary(Double.parseDouble(txtsalary.getText().trim()));


            if (!selectedCustomer.getId().equals(updatedCustomer.getId()) && isCustomerExists(updatedCustomer.getId())) {
                showAlert("Error", "Customer with ID " + updatedCustomer.getId() + " already exists!", Alert.AlertType.ERROR);
                return;
            }

            try {
                Connection con = DBConnection.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement("UPDATE customer SET id=?, name=?, address=?, salary=? WHERE id=?");
                ps.setString(1, updatedCustomer.getId());
                ps.setString(2, updatedCustomer.getName());
                ps.setString(3, updatedCustomer.getAddress());
                ps.setDouble(4, updatedCustomer.getSalary());
                ps.setString(5, selectedCustomer.getId());
                ps.executeUpdate();
            } catch (SQLException e) {
                showAlert("DB Error", e.getMessage(), Alert.AlertType.ERROR);
                return;
            }
            loadTable();
            clearForm();
            selectedCustomer = null;
            showAlert("Success", "Customer updated successfully!", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        if (selectedCustomer == null) {
            showAlert("Error", "Please select a customer to delete!", Alert.AlertType.ERROR);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Customer");
        confirmAlert.setContentText("Are you sure you want to delete customer: " + selectedCustomer.getName() + "?");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Connection con = DBConnection.getInstance().getConnection();
                    PreparedStatement ps = con.prepareStatement("DELETE FROM customer WHERE id=?");
                    ps.setString(1, selectedCustomer.getId());
                    ps.executeUpdate();
                } catch (SQLException e) {
                    showAlert("DB Error", e.getMessage(), Alert.AlertType.ERROR);
                    return;
                }
                loadTable();
                clearForm();
                selectedCustomer = null;
                showAlert("Success", "Customer deleted successfully!", Alert.AlertType.INFORMATION);
            }
        });
    }

    @FXML
    void btnSearchOnAction(ActionEvent event) {
        String searchText = txtSearch.getText().trim().toLowerCase();
        
        if (searchText.isEmpty()) {
            loadTable();
            return;
        }

        ObservableList<Customer> filteredList = FXCollections.observableArrayList();
        for (Customer customer : getAllCustomers()) {
            if (customer.getId().toLowerCase().contains(searchText) ||
                customer.getName().toLowerCase().contains(searchText) ||
                customer.getAddress().toLowerCase().contains(searchText) ||
                String.valueOf(customer.getSalary()).contains(searchText)) {
                filteredList.add(customer);
            }
        }

        if (filteredList.isEmpty()) {
            showAlert("Search Result", "No customers found matching: " + searchText, Alert.AlertType.INFORMATION);
        } else {
            tblCustomer.setItems(filteredList);
            showAlert("Search Result", "Found " + filteredList.size() + " customer(s)", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    void btnClearOnAction(ActionEvent event) {
        clearForm();
        txtSearch.clear();
        selectedCustomer = null;
        loadTable();
    }

    @FXML
    void btnReloadOnAction(ActionEvent event) {
        loadTable();
        clearForm();
        txtSearch.clear();
        selectedCustomer = null;
    }

    private boolean validateInput() {
        if (txtid.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Customer ID is required!", Alert.AlertType.ERROR);
            txtid.requestFocus();
            return false;
        }

        if (txtname.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Customer Name is required!", Alert.AlertType.ERROR);
            txtname.requestFocus();
            return false;
        }

        if (txtaddress.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Customer Address is required!", Alert.AlertType.ERROR);
            txtaddress.requestFocus();
            return false;
        }

        if (txtsalary.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Customer Salary is required!", Alert.AlertType.ERROR);
            txtsalary.requestFocus();
            return false;
        }

        try {
            double salary = Double.parseDouble(txtsalary.getText().trim());
            if (salary < 0) {
                showAlert("Validation Error", "Salary cannot be negative!", Alert.AlertType.ERROR);
                txtsalary.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter a valid salary amount!", Alert.AlertType.ERROR);
            txtsalary.requestFocus();
            return false;
        }

        return true;
    }

    private boolean isCustomerExists(String id) {
        try {
            Connection con = DBConnection.getInstance().getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM customer WHERE id=?");
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            showAlert("DB Error", e.getMessage(), Alert.AlertType.ERROR);
            return false;
        }
    }

    private void clearForm() {
        txtid.clear();
        txtname.clear();
        txtaddress.clear();
        txtsalary.clear();
        txtid.requestFocus();
    }

    public void loadTable() {
        colid.setCellValueFactory(new PropertyValueFactory<>("id"));
        colname.setCellValueFactory(new PropertyValueFactory<>("name"));
        coladdress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colsalary.setCellValueFactory(new PropertyValueFactory<>("salary"));

        colsalary.setCellFactory(column -> new TableCell<Customer, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Rs%,.2f", item));
                }
            }
        });
        
        tblCustomer.setItems(getAllCustomers());
    }

    private ObservableList<Customer> getAllCustomers() {
        ObservableList<Customer> list = FXCollections.observableArrayList();
        try {
            Connection con = DBConnection.getInstance().getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT id, name, address, salary FROM customer");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Customer c = new Customer();
                c.setId(rs.getString("id"));
                c.setName(rs.getString("name"));
                c.setAddress(rs.getString("address"));
                c.setSalary(rs.getDouble("salary"));
                list.add(c);
            }
        } catch (SQLException e) {
            showAlert("DB Error", e.getMessage(), Alert.AlertType.ERROR);
        }
        return list;
    }

    private void showAlert(String title, String content, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
