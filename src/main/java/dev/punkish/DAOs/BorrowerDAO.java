package dev.punkish.DAOs;

import dev.punkish.DatabaseConnection;
import dev.punkish.Models.Borrower;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class BorrowerDAO {
    private final Connection connection;

    public BorrowerDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }

    //Get all borrowers from the database
    public ArrayList<Borrower> getAllBorrowers() {
        ArrayList<Borrower> borrowers = new ArrayList<>();

        try {
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM borrowers");

            ResultSet queryResults = preparedStatement.executeQuery();

            while (queryResults.next()) {
                int id = queryResults.getInt("id");
                String name = queryResults.getString("name");
                String email = queryResults.getString("email");

                Borrower borrower = new Borrower(id, name, email);
                borrowers.add(borrower);
            }
        }catch(SQLException e) {
            System.err.println(e.getMessage());
        }

        return borrowers;
    }

    //add a borrower to the database
    public void addBorrower(Borrower borrower) {
        try {
            PreparedStatement statement =
                    connection.prepareStatement("INSERT INTO borrowers (name, email) VALUES (?, ?)");

            statement.setString(1, borrower.getName());
            statement.setString(2, borrower.getEmail());

            statement.execute();
        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    //Update a borrower information
    public void updateBorrower(Borrower borrower) {
        try {
            PreparedStatement statement =
                    connection.prepareStatement("UPDATE borrowers SET name = ?, email = ? WHERE id = ?");

            statement.setString(1, borrower.getName());
            statement.setString(2, borrower.getEmail());
            statement.setInt(3, borrower.getId());

            statement.execute();
        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    //Delete a borrower from the database
    public void deleteBorrower(int borrowerId) {
        try {
            PreparedStatement statement =
                    connection.prepareStatement("DELETE FROM borrowers WHERE id = ?");

            statement.setInt(1, borrowerId);

            statement.execute();
        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

}
