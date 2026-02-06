package com.example.streamingplatform.service;

import com.example.streamingplatform.exceptions.NoSuchEmailException;
import com.example.streamingplatform.exceptions.NoSuchIdException;
import com.example.streamingplatform.exceptions.ValidationException;
import com.example.streamingplatform.model.Favorite;
import com.example.streamingplatform.model.Movie;
import com.example.streamingplatform.model.User;
import com.example.streamingplatform.repository.FavoriteRepository;
import com.example.streamingplatform.repository.MovieRepository;
import com.example.streamingplatform.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public class StreamingService {

    private final MovieRepository movieRepo;
    private final UserRepository userRepo;
    private final FavoriteRepository favoriteRepo;

    //Here to check whether an email exists in the system,
    // so there's a copy of the current list for logic purposes
    private List<User> currentListOfUsers;

    //Here to check whether an Id exists in the system,
    //sp there's a copy of the current list for logic purposes
    private List<Movie> currentListOfMovies;


    //Logic variables
    private final int MINRATING = 0;
    private final int MAXRATING = 10;


    public StreamingService(MovieRepository movieRepo, UserRepository userRepo, FavoriteRepository favoriteRepo){
        this.movieRepo = movieRepo;
        this.userRepo = userRepo;
        this.favoriteRepo = favoriteRepo;
    }

    public List<Movie> checkGetMovieList(){
        currentListOfMovies = movieRepo.getMovieList();
        return currentListOfMovies;
    }

    public Movie checkMovieCreate(Movie m){
        validateMovie(m);
        return movieRepo.createMovie(m);
    }

    public void checkMovieUpdate(Movie m){
        validateMovie(m);
        validateMovieIdInSystem(m.getId());
        movieRepo.updateMovie(m);
    }

    public void checkMovieDelete(int id){
        if (id <= 0) {
            throw new ValidationException("Ugyldigt id");
        }
        movieRepo.deleteMovie(id);
    }




    public Optional<List<Movie>> checkFindFavorites(String email){
        validateEmailInSystem(email);
        return movieRepo.findFavoritesEmail(email);
    }




    public List<User> checkGetUserList(){
        currentListOfUsers = userRepo.getUserList();
        return currentListOfUsers;
    }

    public List<Favorite> checkGetFavoriteList(){
        return favoriteRepo.getFavoriteList();
    }




    private void validateMovie(Movie m){
        if (m == null){
            throw new ValidationException("Objektet virker ikke til at eksistere");
        }
        if (m.getTitle() == null || m.getTitle().isBlank()){
            throw new ValidationException("Navn er påkrævet");
        }
        if (m.getGenre() == null || m.getGenre().isBlank()){
            throw new ValidationException("Genre er påkrævet");
        }
        if (MINRATING > m.getRating() || MAXRATING < m.getRating()){
            throw new ValidationException("En rating skal være mellem " + MINRATING + " og " + MAXRATING);
        }
    }

    private void validateMovieIdInSystem(int id){
        boolean inSystem = false;
        for (int i = 0; i<currentListOfMovies.size() && !inSystem; i++){
            if (id == currentListOfMovies.get(i).getId()){
                inSystem = true;
            }
        }
        throw new NoSuchIdException("Det skrevne Id blev ikke fundet");
    }


    private void validateEmailInSystem(String email){

        /** If the controller had shared the same instance of "service"
         * then the list "currentListOfUsers" would be shared between them,
         * and the logic below would be possible, rather than the list being null.
         *
         * But I was unable to do so, so unfortunately it was not so easy.
         * I could have made a separate call to the database, but I was concerned
         * that it might be a design-problem
         *  */

        /*
        boolean inSystem = false;
        for (int i = 0; i<currentListOfUsers.size() && !inSystem; i++ ) {
            System.out.println(currentListOfUsers.size());
            if (email.equals(currentListOfUsers.get(i).getEmail())) {
                inSystem = true;
            }
        }
        throw new NoSuchEmailException("Den skrevne email blev ikke fundet");

         */
    }



}
