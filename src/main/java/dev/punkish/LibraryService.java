package dev.punkish;

import dev.punkish.DAOs.BookBorrowerDAO;
import dev.punkish.DAOs.BookDAO;
import dev.punkish.DAOs.BorrowerDAO;
import dev.punkish.Models.Book;
import dev.punkish.Models.BorrowedBook;
import dev.punkish.Models.Borrower;

import java.util.ArrayList;

public class LibraryService {
    private static LibraryService instance;

    private final BookDAO bookDAO;
    private final BorrowerDAO borrowerDAO;
    private final BookBorrowerDAO bookBorrowerDAO;

    public Book selectedBook;
    public Borrower selectedBorrower;

    private LibraryService() {
        //Initialize my Data Access Objects
        this.bookDAO = new BookDAO();
        this.borrowerDAO = new BorrowerDAO();
        this.bookBorrowerDAO = new BookBorrowerDAO();
    }

    public static LibraryService getInstance() {
        if (instance == null) {
            instance = new LibraryService();
        }

        return instance;
    }

    //Book CRUD functions ---------------
    public void addNewBook(String newTitle, String newAuthor, int newAvailable) {
        Book newBook = new Book(newTitle, newAuthor, newAvailable);
        bookDAO.addBook(newBook);
    }
    public ArrayList<Book> listAllBooks() {
        ArrayList<Book> books = bookDAO.getAllBooks();

        return books;
    }
    public void updateBook(Book updated) {
        //Update book in DB
        bookDAO.updateBook(updated);
    }
    public int deleteBook(int id) {
        ArrayList<Book> books = bookDAO.getAllBooks();
        Book bookToDelete = null;

        for (Book b : books) {
            if (b.getId() == id) {
                bookToDelete = b;
                break;
            }
        }

        if (bookToDelete == null) {
            return 404;
        }

        bookDAO.deleteBook(id);
        return 0;
    }

    //Borrower CRUD functions ----------------
    public void addNewBorrower(String name, String email) {
        Borrower newBorrower = new Borrower(name, email);
        borrowerDAO.addBorrower(newBorrower);
    }
    public ArrayList<Borrower> listAllBorrowers() {
        return borrowerDAO.getAllBorrowers();
    }
    public void updateBorrower(Borrower borrower) {
        borrowerDAO.updateBorrower(borrower);
    }
    public int deleteBorrower(int id) {
        Borrower borrower = null;
        ArrayList<Borrower> borrowers = borrowerDAO.getAllBorrowers();

        for (Borrower b : borrowers) {
            if (b.getId() == id) {
                borrower = b;
                break;
            }
        }

        if (borrower == null) {
            return 404;
        }

        borrowerDAO.deleteBorrower(id);
        return 0;
    }

    //Actual fun functions ----------------
    public int borrowBook(int bookId, int borrowerId) {
        //Validating that the book has copies available to borrow
        Book bookToBorrow = null;

        for (Book book : bookDAO.getAllBooks()) {
            if (book.getId() == bookId) {
                bookToBorrow = book;
                break;
            }
        }

        //Ensuring the book exists
        if (bookToBorrow == null) {
            return 404;
        }

        //Ensuring the book has copies to borrow
        if (bookToBorrow.getAvailableCopies() <= 0) {
            return 400;
        }

        //Validating the borrower exists
        Borrower borrower = null;

        for (Borrower b : borrowerDAO.getAllBorrowers()) {
            if (b.getId() == borrowerId) {
                borrower = b;
                break;
            }
        }

        if (borrower == null) {
            return 404;
        }

        //Validating the borrower hasn't already borrowed the book
        BorrowedBook borrowed = bookBorrowerDAO.findBorrowedBook(bookId, borrowerId);
        if (borrowed != null && borrowed.getReturnDate() == null) {
            return 403;
        }

        bookBorrowerDAO.borrowBook(bookId, borrowerId);
        return 0;
    }
    public int returnBook(int bookId, int borrowerId) {

        //Ensuring the book has been checked out by that borrower
        if (bookBorrowerDAO.findBorrowedBook(bookId, borrowerId) == null) {
            System.err.println("Book checkout for that book under that user doesn't exist!");
            return 404;
        }

        bookBorrowerDAO.returnBook(bookId, borrowerId);
        return 0;
    }
    public ArrayList<BorrowedBook> listAllBorrowedBooks() {
        ArrayList<BorrowedBook> borrowedBooks = bookBorrowerDAO.getAllBooksExpanded();

        return borrowedBooks;
    }
}
