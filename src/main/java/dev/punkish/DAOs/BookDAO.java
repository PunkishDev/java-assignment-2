package dev.punkish.DAOs;

import dev.punkish.DatabaseConnection;
import dev.punkish.Models.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class BookDAO {
    private final Connection connection;

    public BookDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }

    //Get all books in the database
    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> books = new ArrayList<>();

        try {
            PreparedStatement statement =
                    connection.prepareStatement("SELECT * FROM books");

            ResultSet queryResults = statement.executeQuery();

            while(queryResults.next()) {
                int id = queryResults.getInt("id");
                String title = queryResults.getString("title");
                String author = queryResults.getString("author");
                int availableCopies = queryResults.getInt("available_copies");

                Book newBook = new Book(id, title, author, availableCopies);

                books.add(newBook);
            }
        }catch(SQLException e) {
            System.err.println(e.getMessage());
        }

        return books;
    }

    //Update a book in the database
    public void updateBook(Book book) {
        try {
            PreparedStatement statement =
                    connection.prepareStatement("UPDATE books SET title = ?, author = ?, available_copies = ? WHERE id = ?");

            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setInt(3, book.getAvailableCopies());
            statement.setInt(4, book.getId());

            statement.execute();
        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public void addBook(Book book) {
        try {
            PreparedStatement statement =
                    connection.prepareStatement("INSERT INTO books (title, author, available_copies) VALUES (?, ?, ?)");

            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setInt(3, book.getAvailableCopies());

            statement.execute();
        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public void deleteBook (int bookId) {
        try {
            PreparedStatement statement =
                    connection.prepareStatement("DELETE FROM books WHERE id = ?");

            statement.setInt(1, bookId);

            statement.execute();
        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
}
