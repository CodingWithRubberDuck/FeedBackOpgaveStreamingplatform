package com.example.streamingplatform.repository;

import com.example.streamingplatform.model.Movie;

import java.util.List;
import java.util.Optional;

public interface MovieRepository {

    List<Movie> getMovieList();


    Movie createMovie(Movie movie);

    void updateMovie(Movie movie);

    void deleteMovie(int id);

    Optional<List<Movie>> findFavoritesEmail(String email);

}
