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

            DBConnection.getInstance().getCustomerObservableList().add(customer);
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

            DBConnection.getInstance().getCustomerObservableList().remove(selectedCustomer);
            

            Customer updatedCustomer = new Customer();
            updatedCustomer.setId(txtid.getText().trim());
            updatedCustomer.setName(txtname.getText().trim());
            updatedCustomer.setAddress(txtaddress.getText().trim());
            updatedCustomer.setSalary(Double.parseDouble(txtsalary.getText().trim()));


            if (!selectedCustomer.getId().equals(updatedCustomer.getId()) && isCustomerExists(updatedCustomer.getId())) {
                showAlert("Error", "Customer with ID " + updatedCustomer.getId() + " already exists!", Alert.AlertType.ERROR);
                DBConnection.getInstance().getCustomerObservableList().add(selectedCustomer); // Restore the original
                return;
            }

            DBConnection.getInstance().getCustomerObservableList().add(updatedCustomer);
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
                DBConnection.getInstance().getCustomerObservableList().remove(selectedCustomer);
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
        
        for (Customer customer : DBConnection.getInstance().getCustomerObservableList()) {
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
        for (Customer customer : DBConnection.getInstance().getCustomerObservableList()) {
            if (customer.getId().equals(id)) {
                return true;
            }
        }
        return false;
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
        
        tblCustomer.setItems(DBConnection.getInstance().getCustomerObservableList());
    }

    private void showAlert(String title, String content, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
