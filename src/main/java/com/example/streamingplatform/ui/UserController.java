package com.example.streamingplatform.ui;

import com.example.streamingplatform.exceptions.DataAccessException;
import com.example.streamingplatform.infrastructure.DbConfig;
import com.example.streamingplatform.model.User;
import com.example.streamingplatform.repository.MySQLFavoriteRepository;
import com.example.streamingplatform.repository.MySQLMovieRepository;
import com.example.streamingplatform.repository.MySQLUserRepository;
import com.example.streamingplatform.service.StreamingService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;

import java.util.List;

public class UserController {
    //Borderpane
    @FXML private BorderPane borderPaneUserView;

    //User Tableview
    @FXML private TableView<User> userTableView;
    @FXML private TableColumn<User, Number> userIdColumn;
    @FXML private TableColumn<User, String> userNameColumn;
    @FXML private TableColumn<User, String> userEmailColumn;


    //User Create and Edit TextField
    @FXML private TextField textFieldUserId;
    @FXML private TextField textFieldUserName;
    @FXML private TextField textFieldUserEmail;


    //TextAreas
    @FXML private TextArea textAreaUserListStatus;


    //Service layer
    private StreamingService service;

    //ObservableList
    private ObservableList<User> listOfUsers = FXCollections.observableArrayList();




    @FXML
    public void initialize() {

        try {
            DbConfig db = new DbConfig();

            MySQLMovieRepository movieRepository = new MySQLMovieRepository(db);
            MySQLUserRepository userRepository = new MySQLUserRepository(db);
            MySQLFavoriteRepository favoriteRepository = new MySQLFavoriteRepository(db);

            service = new StreamingService(movieRepository, userRepository, favoriteRepository);
        } catch (DataAccessException dae){
            dae.printStackTrace();

            String details = rootCauseMessage(dae);
            showAlert("Fejl", dae.getMessage() + "\n" + details);
        } catch (NullPointerException npe){
            showAlert("Fejl",  "Ingen forbindelse med databasen - " + npe.getMessage());
        }

        userIdColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getId()));
        userNameColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));
        userEmailColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getEmail()));

        userTableView.setColumnResizePolicy(userTableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        userTableView.setItems(listOfUsers);

        userTableView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                fillTextFields(selected);
            }
        });
        refreshUserTable();
    }

    private void refreshUserTable(){
        try {
            List<User> all = service.checkGetUserList();
            listOfUsers.setAll(all);
            refreshUserListStatus();
        } catch (DataAccessException dae){
            dae.printStackTrace();

            String details = rootCauseMessage(dae);
            showAlert("Fejl", dae.getMessage() + "\n" + details);
        } catch (NullPointerException npe){
            showAlert("Fejl", "Ingen forbindelse med databasen - " + npe.getMessage());
        } catch (Exception e) {
            showAlert("Fejl", e.getMessage());
        }
    }

    private void refreshUserListStatus(){
        textAreaUserListStatus.setText("Indlæst: " + listOfUsers.size() + " rækker");
    }



    private void fillTextFields(User u){
        textFieldUserId.setText(String.valueOf(u.getId()));
        textFieldUserName.setText(u.getName());
        textFieldUserEmail.setText(u.getEmail());
    }

    private void showAlert(String title, String message){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String rootCauseMessage(Throwable t){
        Throwable current = t;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current.getClass().getSimpleName() + ": " + current.getMessage();
    }


    }

