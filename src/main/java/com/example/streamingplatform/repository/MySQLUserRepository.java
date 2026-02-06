package com.example.streamingplatform.repository;

import com.example.streamingplatform.exceptions.DataAccessException;
import com.example.streamingplatform.infrastructure.DbConfig;
import com.example.streamingplatform.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySQLUserRepository implements UserRepository{

    private final DbConfig db;

    public MySQLUserRepository(DbConfig db){
        this.db = db;
    }

    public List<User> getUserList(){
        String sql = "SELECT id, name, email "
                + "FROM users ORDER BY name";
        List<User> result = new ArrayList<>();

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){

            while(rs.next()){
                result.add(mapRow(rs));
            }
            return result;

        } catch (SQLException sqle) {
            throw new DataAccessException("Fejl ved gendannelse af listen med alle brugere", sqle);
        }
    }




    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email")
        );
    }

    private void fillStatementFromAnimal(PreparedStatement ps, User user) throws SQLException {

    }






}
