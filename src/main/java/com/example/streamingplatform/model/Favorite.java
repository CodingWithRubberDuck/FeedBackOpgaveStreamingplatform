package com.example.streamingplatform.model;

public class Favorite {
    private int userId;
    private int movieId;

    public Favorite(){
        //Empty to make constructing easier in UI
    }

    public Favorite(int userId, int movieId){
        this.userId = userId;
        this.movieId = movieId;
    }

    public int getUserId() {
        return userId;
    }

    public int getMovieId() {
        return movieId;
    }
}
