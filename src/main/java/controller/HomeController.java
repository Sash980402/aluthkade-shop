package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HomeController {

    @FXML
    void btnCustomerAddOnAction(ActionEvent event) throws IOException {
        Stage stage = new Stage();
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("../view/Customer.fxml"))));
        stage.setTitle("Customer Management System");
        stage.show();
    }

    @FXML
    void btnItemAddOnAction(ActionEvent event) throws IOException {
        Stage stage = new Stage();
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("../view/Item.fxml"))));
        stage.setTitle("Item Management System");
        stage.show();
    }

    @FXML
    void btnOrderOpenOnAction(ActionEvent event) throws IOException {
        Stage stage = new Stage();
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("../view/Order.fxml"))));
        stage.setTitle("Order Management");
        stage.show();
    }

}
