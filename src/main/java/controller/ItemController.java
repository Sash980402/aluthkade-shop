package controller;

import db.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Item;
import util.Category;

import java.net.URL;
import java.util.ResourceBundle;

public class ItemController implements Initializable {

    @FXML
    public TableView tblItem;
    
    @FXML
    private TableColumn colid;

    @FXML
    private TableColumn colname;

    @FXML
    private TableColumn colqty;

    @FXML
    private TableColumn colprice;

    @FXML
    private TableColumn colcategory;

    @FXML
    private ComboBox itemcombobox;

    @FXML
    private TextField txtid;

    @FXML
    private TextField txtname;

    @FXML
    private TextField txtprice;

    @FXML
    private TextField txtqty;

    @FXML
    private TextField txtSearch;

    private Item selectedItem = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadTable();
        setupTableSelection();
        setupComboBox();

    }

    private void setupComboBox() {
        ObservableList<Category> categories = FXCollections.observableArrayList();
        categories.add(Category.SMARTPHONE);
        categories.add(Category.LAPTOP);
        categories.add(Category.SIM_CARD);
        categories.add(Category.ACCESSORIES);
        categories.add(Category.ELECTRONICS);
        itemcombobox.setItems(categories);
    }

    private void setupTableSelection() {
        tblItem.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                selectedItem = (Item) newValue;
                loadItemToForm((Item) newValue);
            }
        });
    }

    private void loadItemToForm(Item item) {
        txtid.setText(item.getId());
        txtname.setText(item.getName());
        txtqty.setText(String.valueOf(item.getQuantity()));
        txtprice.setText(String.valueOf(item.getPrice()));
        itemcombobox.setValue(item.getTitle());
    }

    @FXML
    void btnAddOnAction(ActionEvent event) {
        if (validateInput()) {
            Item item = new Item();
            item.setId(txtid.getText().trim());
            item.setName(txtname.getText().trim());
            item.setQuantity(Integer.parseInt(txtqty.getText().trim()));
            item.setPrice(Double.parseDouble(txtprice.getText().trim()));
            item.setTitle(itemcombobox.getValue().toString());


            if (isItemExists(item.getId())) {
                showAlert("Error", "Item with ID " + item.getId() + " already exists!", Alert.AlertType.ERROR);
                return;
            }

            DBConnection.getInstance().getItemObservableList().add(item);
            loadTable();
            clearForm();
            showAlert("Success", "Item added successfully!", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to update!", Alert.AlertType.ERROR);
            return;
        }

        if (validateInput()) {

            DBConnection.getInstance().getItemObservableList().remove(selectedItem);

            Item updatedItem = new Item();
            updatedItem.setId(txtid.getText().trim());
            updatedItem.setName(txtname.getText().trim());
            updatedItem.setQuantity(Integer.parseInt(txtqty.getText().trim()));
            updatedItem.setPrice(Double.parseDouble(txtprice.getText().trim()));
            updatedItem.setTitle(itemcombobox.getValue().toString());

            if (!selectedItem.getId().equals(updatedItem.getId()) && isItemExists(updatedItem.getId())) {
                showAlert("Error", "Item with ID " + updatedItem.getId() + " already exists!", Alert.AlertType.ERROR);
                DBConnection.getInstance().getItemObservableList().add(selectedItem);
                return;
            }

            DBConnection.getInstance().getItemObservableList().add(updatedItem);
            loadTable();
            clearForm();
            selectedItem = null;
            showAlert("Success", "Item updated successfully!", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    void btnDeleteOnAction(ActionEvent event) {
        if (selectedItem == null) {
            showAlert("Error", "Please select an item to delete!", Alert.AlertType.ERROR);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Item");
        confirmAlert.setContentText("Are you sure you want to delete item: " + selectedItem.getName() + "?");

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                DBConnection.getInstance().getItemObservableList().remove(selectedItem);
                loadTable();
                clearForm();
                selectedItem = null;
                showAlert("Success", "Item deleted successfully!", Alert.AlertType.INFORMATION);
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

        ObservableList<Item> filteredList = FXCollections.observableArrayList();
        
        for (Item item : DBConnection.getInstance().getItemObservableList()) {
            if (item.getName().toLowerCase().contains(searchText) ||
                item.getTitle().toLowerCase().contains(searchText)) {
                filteredList.add(item);
            }
        }

        if (filteredList.isEmpty()) {
            showAlert("Search Result", "No items found matching: " + searchText, Alert.AlertType.INFORMATION);
        } else {
            tblItem.setItems(filteredList);
            showAlert("Search Result", "Found " + filteredList.size() + " item(s)", Alert.AlertType.INFORMATION);
        }
    }



    @FXML
    void btnClearOnAction(ActionEvent event) {
        clearForm();
        txtSearch.clear();
        selectedItem = null;
        loadTable();
    }

    @FXML
    void btnReloadOnAction(ActionEvent event) {
        loadTable();
        clearForm();
        txtSearch.clear();
        selectedItem = null;
    }

    private boolean validateInput() {
        if (txtid.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Item ID is required!", Alert.AlertType.ERROR);
            txtid.requestFocus();
            return false;
        }

        if (txtname.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Item Name is required!", Alert.AlertType.ERROR);
            txtname.requestFocus();
            return false;
        }

        if (txtqty.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Item Quantity is required!", Alert.AlertType.ERROR);
            txtqty.requestFocus();
            return false;
        }

        if (txtprice.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Item Price is required!", Alert.AlertType.ERROR);
            txtprice.requestFocus();
            return false;
        }

        if (itemcombobox.getValue() == null) {
            showAlert("Validation Error", "Please select a category!", Alert.AlertType.ERROR);
            itemcombobox.requestFocus();
            return false;
        }

        try {
            int quantity = Integer.parseInt(txtqty.getText().trim());
            if (quantity < 0) {
                showAlert("Validation Error", "Quantity cannot be negative!", Alert.AlertType.ERROR);
                txtqty.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter a valid quantity number!", Alert.AlertType.ERROR);
            txtqty.requestFocus();
            return false;
        }

        try {
            double price = Double.parseDouble(txtprice.getText().trim());
            if (price < 0) {
                showAlert("Validation Error", "Price cannot be negative!", Alert.AlertType.ERROR);
                txtprice.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter a valid price amount!", Alert.AlertType.ERROR);
            txtprice.requestFocus();
            return false;
        }

        return true;
    }

    private boolean isItemExists(String id) {
        for (Item item : DBConnection.getInstance().getItemObservableList()) {
            if (item.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    private void clearForm() {
        txtid.clear();
        txtname.clear();
        txtqty.clear();
        txtprice.clear();
        itemcombobox.setValue(null);
        txtid.requestFocus();
    }

    public void loadTable() {
        colid.setCellValueFactory(new PropertyValueFactory<>("id"));
        colname.setCellValueFactory(new PropertyValueFactory<>("name"));
        colqty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colprice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colcategory.setCellValueFactory(new PropertyValueFactory<>("title"));
        

        colprice.setCellFactory(column -> new TableCell<Item, Double>() {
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
        
        tblItem.setItems(DBConnection.getInstance().getItemObservableList());
    }

    private void showAlert(String title, String content, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}