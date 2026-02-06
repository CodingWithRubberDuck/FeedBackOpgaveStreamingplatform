package com.example.streamingplatform.ui;

import com.example.streamingplatform.exceptions.DataAccessException;
import com.example.streamingplatform.exceptions.DatabaseConnectionException;
import com.example.streamingplatform.infrastructure.DbConfig;
import com.example.streamingplatform.model.Favorite;
import com.example.streamingplatform.model.Movie;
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

public class FavoriteController {

    @FXML private BorderPane borderPaneFavoriteView;

    //Favorite Tableview
    @FXML private TableView<Favorite> favoriteTableView;
    @FXML private TableColumn<Favorite, Number> favoriteUserIdColumn;
    @FXML private TableColumn<Favorite, Number> favoriteMovieIdColumn;


    //Favorite Create and Edit TextField
    @FXML private TextField textFieldFavoriteUserId;
    @FXML private TextField textFieldFavoriteFilmId;


    //TextArea status
    @FXML private TextArea textAreaFavoriteListStatus;



    //ObservableList
    ObservableList<Favorite> listOfFavorites = FXCollections.observableArrayList();

    //Service Layer
    private StreamingService service;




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


        favoriteUserIdColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getUserId()));
        favoriteMovieIdColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getMovieId()));

        favoriteTableView.setColumnResizePolicy(favoriteTableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        favoriteTableView.setItems(listOfFavorites);

        favoriteTableView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                fillTextFields(selected);
            }
        });
        try {
            refreshFavoriteTable();
        } catch (NullPointerException npe){
            showAlert("Fejl", "Ingen forbindelse med databasen - " + npe.getMessage());
        }


    }



    private void refreshFavoriteTable(){
        try {
            List<Favorite> all = service.checkGetFavoriteList();
            listOfFavorites.setAll(all);
            refreshFavoriteListStatus();
        } catch (DatabaseConnectionException dce){
            showAlert("Fejl", "fejl ved forbindelse med databasem - " + dce.getMessage());
        } catch (DataAccessException dae){
            showAlert("Fejl", "Fejl ved læsning af databasen - " + dae.getMessage());
        } catch (Exception e) {
            showAlert("Ukendt fejl", e.getMessage());
        }
    }

    private void refreshFavoriteListStatus(){
        textAreaFavoriteListStatus.setText("Indlæst " + listOfFavorites.size() + " rækker");
    }


    private void fillTextFields(Favorite f){
        textFieldFavoriteUserId.setText(String.valueOf(f.getUserId()));
        textFieldFavoriteFilmId.setText(String.valueOf(f.getMovieId()));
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
