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
    public void deleteBookUI() {
        IO.println("====== Book Deletion =======");
        int input = Integer.parseInt(IO.readln("Enter the id of the book you'd like to delete: "));
        Book book = bookDAO.getAllBooks().get(input);

        if (book == null) {
            System.err.println("Book id " + input + " not found");
            return;
        }

        bookDAO.deleteBook(input);
    }

    //Borrower CRUD functions ----------------
    public void addNewBorrowerUI() {
        String newName = IO.readln("Enter the title of the book: ");
        String newEmail = IO.readln("Enter the author of the book: ");

        Borrower newBorrower = new Borrower(newName, newEmail);
        borrowerDAO.addBorrower(newBorrower);
    }
    public void listAllBorrowersUI() {
        ArrayList<Borrower> borrowers = borrowerDAO.getAllBorrowers();

        IO.println("==== Borrowers ====");
        for (Borrower borrower : borrowers) {
            IO.println(borrower);
        }
        IO.println("===================");
    }
    public void updateBorrowerUI() {
        int borrowerId = Integer.parseInt(IO.readln("Enter the borrower id you'd like to update: "));

        Borrower borrower = borrowerDAO.getAllBorrowers().get(borrowerId);

        if (borrower == null) {
            System.err.println("Borrower id " + borrowerId + " not found");
            return;
        }

        //List the information of the book
        IO.println("====== Borrower Info =======");
        IO.println("1. Name: " + borrower.getName());
        IO.println("2. Email: " + borrower.getEmail());
        IO.println("========================");
        int input = Integer.parseInt(IO.readln("Enter the field you'd like to update: "));

        //Validate the input field
        while (input < 1 || input > 2) {
            System.err.println("Please enter a valid identifier from the list above: ");
            input = Integer.parseInt(IO.readln());
        }

        //Update information based on the inputted field
        //No default because of the validation above
        switch (input) {
            case 1:
                borrower.setName(IO.readln("Enter the new name: "));
                break;
            case 2:
                borrower.setEmail(IO.readln("Enter the new email: "));
                break;
        }

        //Update book in DB
        borrowerDAO.updateBorrower(borrower);
    }
    public void deleteBorrowerUI() {
        IO.println("====== Borrower Deletion =======");
        int input = Integer.parseInt(IO.readln("Enter the id of the borrower you'd like to delete: "));
        Borrower borrower = borrowerDAO.getAllBorrowers().get(input);

        if (borrower == null) {
            System.err.println("Borrower id " + input + " not found");
            return;
        }

        borrowerDAO.deleteBorrower(input);
    }

    //Actual fun functions ----------------
    public void borrowBookUI() {
        IO.println("====== Borrow Book =======");
        int bookId = Integer.parseInt(IO.readln("Enter the id of the book you'd like to borrow: "));
        int borrowerId = Integer.parseInt(IO.readln("Enter your borrower id: "));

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
            System.err.println("Book id " + bookId + " not found");
            return;
        }

        //Ensuring the book has copies to borrow
        if (bookToBorrow.getAvailableCopies() <= 0) {
            System.err.println("Book does not have any copies to borrow");
            return;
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
            System.err.println("Borrower id " + borrowerId + " not found");
            return;
        }

        //Validating the borrower hasn't already borrowed the book
        BorrowedBook borrowed = bookBorrowerDAO.findBorrowedBook(bookId, borrowerId);
        if (borrowed != null && borrowed.getReturnDate() == null) {
            System.err.println("You cannot borrow a book you've already checked out!");
            return;
        }

        bookBorrowerDAO.borrowBook(bookId, borrowerId);
    }
    public void returnBookUI() {
        IO.println("====== Return Book =======");
        int bookId = Integer.parseInt(IO.readln("Enter the id of the book you're returning: "));
        int borrowerId = Integer.parseInt(IO.readln("Enter your borrower id: "));

        //Ensuring the book has been checked out by that borrower
        if (bookBorrowerDAO.findBorrowedBook(bookId, borrowerId) == null) {
            System.err.println("Book checkout for that book under that user doesn't exist!");
            return;
        }

        bookBorrowerDAO.returnBook(bookId, borrowerId);
    }
    public void listAllBorrowedBooksUI() {
        ArrayList<BorrowedBook> borrowedBooks = bookBorrowerDAO.getAllBooksExpanded();

        IO.println("======= Borrowed Books =======");
        for (BorrowedBook borrowedBook : borrowedBooks) {
            System.out.println(borrowedBook);
        }
        IO.println("==============================");
    }
}
