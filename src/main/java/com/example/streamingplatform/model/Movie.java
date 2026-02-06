package com.example.streamingplatform.model;

public class Movie {
    private int id;
    private String title;
    private String genre;
    private double rating;

    public Movie(){
        //Empty for constructing in UI
    }

    public Movie(int id, String title,
                 String genre, double rating){
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.rating = rating;
    }

    public int getId(){
        return id;
    }

    public String getTitle(){
        return title;
    }

    public String getGenre(){
        return genre;
    }

    public double getRating(){
        return rating;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
}
