package com.example.streamingplatform.repository;

import com.example.streamingplatform.model.Favorite;

import java.util.List;

public interface FavoriteRepository {

    public List<Favorite> getFavoriteList();
}
