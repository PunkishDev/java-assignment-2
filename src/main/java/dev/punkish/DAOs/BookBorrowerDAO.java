package dev.punkish.DAOs;

import dev.punkish.DatabaseConnection;
import dev.punkish.Models.Book;
import dev.punkish.Models.BorrowedBook;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class BookBorrowerDAO {
    private final Connection connection;

    public BookBorrowerDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }

    public void borrowBook(int bookId, int borrowerId) {
        try {
            PreparedStatement borrowStatement
                    = connection.prepareStatement("INSERT INTO borrowed_books (book_id, borrower_id, borrow_date) VALUES (?, ?, CURRENT_DATE)");

            //Reducing the books available by 1
            BookDAO bookDAO = new BookDAO();
            Book modifiedBook = findBookById(bookId, bookDAO.getAllBooks());
            modifiedBook.setAvailableCopies(modifiedBook.getAvailableCopies() - 1);
            bookDAO.updateBook(modifiedBook);

            //Creating the entry into the Borrowed_books table
            borrowStatement.setInt(1, bookId);
            borrowStatement.setInt(2, borrowerId);
            borrowStatement.execute();

        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public void returnBook(int bookId, int borrowerId) {
        try {
            PreparedStatement returnStatement
                    = connection.prepareStatement("UPDATE borrowed_books SET return_date = CURRENT_DATE WHERE book_id = ? AND borrower_id = ?");

            //Increasing the books available by 1
            BookDAO bookDAO = new BookDAO();
            Book modifiedBook = findBookById(bookId, bookDAO.getAllBooks());
            modifiedBook.setAvailableCopies(modifiedBook.getAvailableCopies() + 1);
            bookDAO.updateBook(modifiedBook);


            //Creating the entry into the Borrowed_books table
            returnStatement.setInt(1, bookId);
            returnStatement.setInt(2, borrowerId);
            returnStatement.execute();

        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public ArrayList<BorrowedBook> getAllBooks() {
        ArrayList<BorrowedBook> borrowedBooks = new ArrayList<>();

        try {
            PreparedStatement statement =
                    connection.prepareStatement("SELECT * FROM borrowed_books");

            ResultSet queryResults =  statement.executeQuery();

            while (queryResults.next()) {
                int id = queryResults.getInt("id");
                int book_id = queryResults.getInt("book_id");
                int borrower_id = queryResults.getInt("borrower_id");
                String borrow_date = queryResults.getString("borrow_date");
                String return_date = queryResults.getString("return_date");

                BorrowedBook newBorrowedBook = new BorrowedBook(id, book_id, borrower_id, borrow_date, return_date);
                borrowedBooks.add(newBorrowedBook);
            }
        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }

        return borrowedBooks;
    }
    public ArrayList<BorrowedBook> getAllBooksExpanded() {
        ArrayList<BorrowedBook> borrowedBooks = new ArrayList<>();

        try {
            PreparedStatement statement =
                    connection.prepareStatement("SELECT bb.id, bb.book_id, (SELECT b.title FROM books b WHERE b.id = bb.book_id) as book_name, bb.borrower_id, (SELECT bor.name FROM borrowers bor WHERE bor.id = bb.borrower_id) as borrower_name, bb.borrow_date, bb.return_date FROM borrowed_books bb");

            ResultSet queryResults = statement.executeQuery();

            while (queryResults.next()) {
                int id = queryResults.getInt("id");
                int book_id = queryResults.getInt("book_id");
                String book_name = queryResults.getString("book_name");
                int borrower_id = queryResults.getInt("borrower_id");
                String borrower_name = queryResults.getString("borrower_name");
                String borrow_date = queryResults.getString("borrow_date");
                String return_date = queryResults.getString("return_date");

                BorrowedBook newBorrowedBook = new BorrowedBook(id, book_id, book_name, borrower_id, borrower_name, borrow_date, return_date);
                borrowedBooks.add(newBorrowedBook);
            }
        }catch (SQLException e) {
            System.err.println(e.getMessage());
        }

        return borrowedBooks;
    }

    public BorrowedBook findBorrowedBook(int bookId, int borrowerId) {
        BorrowedBook borrowedBook = null;

        for (BorrowedBook book : getAllBooks()) {
            if (book.getBookId() == bookId && book.getBorrowerId() == borrowerId) {
                borrowedBook = book;
                break;
            }
        }

        return borrowedBook;
    }

    private Book findBookById(int bookId, ArrayList<Book> books) {
        //Finding the book by book id
        for (Book currBook : books) {
            if (currBook.getId() == bookId)
                return currBook;
        }

        throw new NullPointerException("No book produced with the id " + bookId);
    }
}
