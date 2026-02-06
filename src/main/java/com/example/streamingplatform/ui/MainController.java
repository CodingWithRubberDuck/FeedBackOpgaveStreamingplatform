package com.example.streamingplatform.ui;
import javafx.fxml.FXML;
import javafx.scene.control.TabPane;


public class MainController {

    /*
    @FXML private MovieController movieController;
    @FXML private UserController userController;
    @FXML private FavoriteController favoriteController;
     */


    @FXML public TabPane tabPaneMainView;


    //A lot more time than anyone would like to admit went into trying to make the injection happen in this class,
    // followed by a reference being given out to the other controllers, but alas it did not work.

    //I Ended up deciding to try to make it handle Exceptions instead, though this is likely a bad choice,
    //though I am currently ignorant of the reasons.

    //In the end it didn't matter as I was unable to make it work

    @FXML
    public void initialize() {
    }





}
