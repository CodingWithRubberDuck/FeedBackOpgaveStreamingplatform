package com.example.streamingplatform.repository;

import com.example.streamingplatform.exceptions.DataAccessException;
import com.example.streamingplatform.infrastructure.DbConfig;
import com.example.streamingplatform.model.Movie;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLMovieRepository implements MovieRepository{

    private final DbConfig db;

    public MySQLMovieRepository(DbConfig db){
        this.db = db;
    }

    @Override
    public List<Movie> getMovieList() {
        String sql = "SELECT id, title, genre, rating "
                + "FROM movies ORDER BY rating DESC";
        List<Movie> result = new ArrayList<>();

        try (Connection con = db.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){

            while(rs.next()){
                result.add(mapRow(rs));
            }
            return result;

        } catch (SQLException sqle) {
            throw new DataAccessException("Fejl ved gendannelse af listen med alle film", sqle);
        }
    }


    @Override
    public Movie createMovie(Movie movie){
        String sql = "INSERT INTO movies " +
                "(title, genre, rating) " +
                "VALUES (?,?,?)";

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            fillStatementFromMovie(ps, movie);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()){
                    movie.setId(keys.getInt(1));
                }
            }
            return movie;

        } catch (SQLException sqle){
            throw new DataAccessException("Fejl ved oprettelse af film til databasen");
        } catch (Exception e){
            throw new DataAccessException("Ukendt fejl ved oprettelse af film til databasen");
        }
    }

    @Override
    public void updateMovie(Movie movie) {
        String sql = "UPDATE movies SET " +
                "title=?, genre=?, rating=? " +
                "WHERE id=?";

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            fillStatementFromMovie(ps, movie);
            ps.setInt(4, movie.getId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Fejl i forbindelse med opdatering af film");
        }
    }



    @Override
    public void deleteMovie(int id){
        String sql = "DELETE FROM movies WHERE id=?";

        try(Connection con = db.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException sqle) {
            throw new DataAccessException("Fejl ved fjernelse af film", sqle);
        } catch (Exception e){
            throw new DataAccessException("Ukent fejl ved fjernelse af film", e);
        }

    }


    public Optional<List<Movie>> findFavoritesEmail(String email){
        String sql = "select movies.id, movies.title, movies.genre, movies.rating from movies " +
                "join favorites on movies.id = favorites.movie_id " +
                "join users on favorites.user_id = users.id " +
                "where users.email = ?;";

        List<Movie> result = new ArrayList<>();

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)){

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()){
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
                return Optional.of(result);
            }
        } catch (SQLException sqle){
            throw new DataAccessException("Fejl ved søgning efter favoritter", sqle);
        }


    }






    private Movie mapRow(ResultSet rs) throws SQLException {
        return new Movie(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("genre"),
                rs.getDouble("rating")
        );
    }

    private void fillStatementFromMovie(PreparedStatement ps, Movie movie) throws SQLException {
        ps.setString(1,movie.getTitle());
        ps.setString(2, movie.getGenre());
        ps.setDouble(3, movie.getRating());
    }
}
