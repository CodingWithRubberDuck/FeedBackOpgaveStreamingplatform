package com.example.streamingplatform.repository;

import com.example.streamingplatform.exceptions.DataAccessException;
import com.example.streamingplatform.infrastructure.DbConfig;
import com.example.streamingplatform.model.Favorite;
import com.example.streamingplatform.model.Movie;
import com.example.streamingplatform.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySQLFavoriteRepository implements FavoriteRepository {

    private final DbConfig db;

    public MySQLFavoriteRepository(DbConfig db){
        this.db = db;
    }

    @Override
    public List<Favorite> getFavoriteList(){
        String sql = "SELECT user_id, movie_id "
                + "FROM favorites ORDER BY user_id ASC";
        List<Favorite> result = new ArrayList<>();

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){

            while(rs.next()){
                result.add(mapRow(rs));
            }
            return result;

        } catch (SQLException sqle) {
            throw new DataAccessException("Fejl ved gendannelse af listen med alle favoritter", sqle);
        }
    }




    private Favorite mapRow(ResultSet rs) throws SQLException {
        return new Favorite(
                rs.getInt("user_id"),
                rs.getInt("movie_id")
        );
    }

    private void fillStatementFromAnimal(PreparedStatement ps, User user) throws SQLException {

    }


}
