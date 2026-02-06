package com.example.streamingplatform.ui;

import com.example.streamingplatform.exceptions.DataAccessException;
import com.example.streamingplatform.exceptions.DatabaseConnectionException;
import com.example.streamingplatform.exceptions.NoSuchIdException;
import com.example.streamingplatform.exceptions.ValidationException;
import com.example.streamingplatform.infrastructure.DbConfig;
import com.example.streamingplatform.model.Movie;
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
import java.util.Optional;

public class MovieController {


    @FXML private BorderPane borderPaneMovieView;


    //Movie Tableview
    @FXML private TableView<Movie> movieTableView;
    @FXML private TableColumn<Movie, Number> movieIdColumn;
    @FXML private TableColumn<Movie, String> movieTitleColumn;
    @FXML private TableColumn<Movie, String> movieGenreColumn;
    @FXML private TableColumn<Movie, Number> movieRatingColumn;


    //Movie Create and Edit TextField
    @FXML private TextField textFieldMovieId;
    @FXML private TextField textFieldMovieTitle;
    @FXML private TextField textFieldMovieGenre;
    @FXML private TextField textFieldMovieRating;

    //Email Searches
    @FXML private TextField textFieldMovieTypeEmail;


    //Movie Status TextArea
    @FXML private TextArea textAreaMovieStatus;
    @FXML private TextArea textAreaMovieListStatus;


    //ObservableList
    private final ObservableList<Movie> listOfMovies = FXCollections.observableArrayList();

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

        movieIdColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getId()));
        movieTitleColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getTitle()));
        movieGenreColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getGenre()));
        movieRatingColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleDoubleProperty(cell.getValue().getRating()));

        movieTableView.setItems(listOfMovies);

        movieTableView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                fillTextFields(selected);
            }
        });


        refreshMovieTable();

    }

    @FXML
    private void onButtonClickUpdateMovieList(){
        refreshMovieTable();
    }


    @FXML
    private void onButtonClickClearMovie(){
        clearTextField();
    }



    @FXML
    private void onButtonClickMovieDeleteSelected(){
        Movie selected = movieTableView.getSelectionModel().getSelectedItem();
        if (selected == null){
            showAlert("Slet", "Vælg en række i tabellen først");
        } else {
            try {
                service.checkMovieDelete(selected.getId());
                refreshMovieStatus("Slettet id=" + selected.getId());
                refreshMovieTable();
                clearTextField();
            } catch (DataAccessException dae){
                showAlert("Fejl ved slet", dae.getMessage());
            }
        }
    }


    @FXML private void onButtonClickCreateNew(){
        if (textFieldMovieId.getText() == null || textFieldMovieId.getText().isBlank()) {
            try {
                Movie m = readMovieInfo();
                Movie newMovie = service.checkMovieCreate(m);
                refreshMovieTable();
                refreshMovieStatus("Oprettet id=" + newMovie.getId());
            } catch (ValidationException ve) {
                showAlert("Valideringsfejl", ve.getMessage());
            } catch (DataAccessException dae) {
                showAlert("Databasefejl", dae.getMessage());
            } catch (Exception e) {
                showAlert("Ukendt Fejl", e.getMessage());
            }
        } else {
            showAlert("Valideringsfejl", "Der kan ikke indsættes Id ved ny film");
        }
    }

    @FXML
    private void onButtonClickUpdate(){
        Movie m = readMovieInfo();
        try {
            int idToChange = Integer.parseInt(textFieldMovieId.getText());
            m.setId(idToChange);
            service.checkMovieUpdate(m);
            refreshMovieTable();
            refreshMovieStatus("Redigeret film med id=" + idToChange);

        } catch (NumberFormatException nfe) {
            showAlert("Valideringsfejl", "Rating påkræver et tal");
        } catch (NoSuchIdException nsie){
            showAlert("Ukendt Id Fejl", nsie.getMessage());
        } catch (ValidationException ve) {
            showAlert("Valideringsfejl", ve.getMessage());
        } catch (DataAccessException dae) {
            showAlert("Databasefejl", dae.getMessage());
        } catch (Exception e) {
            showAlert("Ukendt fejl", e.getMessage());
        }
    }


    @FXML
    private void onButtonClickMovieSearchEmail(){
        String email = textFieldMovieTypeEmail.getText();
        if (!email.isBlank()){
            try {
                Optional<List<Movie>> all = service.checkFindFavorites(email);
                if (all.isPresent()){
                    List<Movie> allChecked = all.get();
                    listOfMovies.setAll(allChecked);
                    refreshMovieStatus("Der bliver nu vist alle favoritter som '" + email + "' har");

                } else {
                    listOfMovies.clear();
                }
                refreshMovieListStatus();
            } catch (DataAccessException dae){
                showAlert("Fejl", dae.getMessage());
            }
        }

    }



    private void refreshMovieTable(){
        try {
            List<Movie> all = service.checkGetMovieList();
            listOfMovies.setAll(all);
            refreshMovieListStatus();
        } catch (DatabaseConnectionException dce){
            System.out.println("Fejl ved forbindelse med databasen: " + dce.getMessage());
        } catch (DataAccessException dae){
            dae.printStackTrace();

            String details = rootCauseMessage(dae);
            showAlert("Fejl ved læsning af database", dae.getMessage() + "\n" + details);
        } catch (Exception e) {
            System.out.println("Ukendt fejl:" + e.getMessage());
        }
    }

    private void refreshMovieListStatus(){
        textAreaMovieListStatus.setText("Indlæst " + listOfMovies.size() + " rækker");
    }

    private void refreshMovieStatus(String message){
        textAreaMovieStatus.setText(message);
    }


    private void fillTextFields(Movie m){
        textFieldMovieId.setText(String.valueOf(m.getId()));
        textFieldMovieTitle.setText(m.getTitle());
        textFieldMovieGenre.setText(m.getGenre());
        textFieldMovieRating.setText(String.valueOf(m.getRating()));
    }

    private void clearTextField(){
        textFieldMovieId.clear();
        textFieldMovieTitle.clear();
        textFieldMovieGenre.clear();
        textFieldMovieRating.clear();
    }


    private Movie readMovieInfo(){
        Movie m = new Movie();
        try {
            m.setTitle(textFieldMovieTitle.getText());
            m.setGenre(textFieldMovieGenre.getText());
            m.setRating(Double.parseDouble(textFieldMovieRating.getText()) );
        } catch (NumberFormatException nfe){
            showAlert("Valideringsfejl", "Rating påkræver et tal");
        }
        return m;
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



