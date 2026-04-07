package dev.punkish.Models;

public class BorrowedBook {
    private int id;
    private int book_id;
    private String book_name;
    private int borrower_id;
    private String borrower_name;
    private String borrow_date;
    private String return_date;

    public BorrowedBook(int id, int book_id, int borrower_id, String borrow_date, String return_date) {
        this.id = id;
        this.book_id = book_id;
        this.borrower_id = borrower_id;
        this.borrow_date = borrow_date;
        this.return_date = return_date;
    }
    public BorrowedBook(int id, int book_id, String book_name, int borrower_id, String borrower_name, String borrow_date, String return_date) {
        this.id = id;
        this.book_id = book_id;
        this.book_name = book_name;
        this.borrower_id = borrower_id;
        this.borrower_name = borrower_name;
        this.borrow_date = borrow_date;
        this.return_date = return_date;
    }

    //Getters
    public int getId() {
        return id;
    }
    public int getBookId() {
        return book_id;
    }
    public int getBorrowerId() {
        return borrower_id;
    }
    public String getBorrowerName() { return borrower_name; }
    public String getBookName() {return book_name; }
    public String getBorrowDate() {
        return borrow_date;
    }
    public String getReturnDate() {
        return return_date;
    }

    //Setters
    public void setBookId(int book_id) {
        this.book_id = book_id;
    }
    public void setBorrowerId(int borrower_id) {
        this.borrower_id = borrower_id;
    }
    public void setBorrowDate(String borrow_date) {
        this.borrow_date = borrow_date;
    }
    public void setReturnDate(String return_date) {
        this.return_date = return_date;
    }

    public String toString() {
        if (return_date == null) {
            if (book_name != null) {
                return id + " - " + book_name + " " + borrower_name + " " + borrow_date;
            }else {
                return id + " - " + book_id + " " + borrower_id + " " + borrow_date;
            }
        }else {
            if (book_name != null) {
                return id + " - " + book_name + " " + borrower_name + " " + borrow_date + " " + return_date;
            }else {
                return id + " - " + book_id + " " + borrower_id + " " + borrow_date + " " + return_date;
            }
        }
    }
}
