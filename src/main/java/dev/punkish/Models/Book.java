package dev.punkish.Models;

public class Book {
    private int id;
    private String title;
    private String author;
    private int availableCopies;

    public Book(int id, String title, String author, int availableCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.availableCopies = availableCopies;
    }

    public Book(String title, String author, int availableCopies) {
        this.title = title;
        this.author = author;
        this.availableCopies = availableCopies;
    }

    //Getters
    public int getId() { return id; }

    public String getTitle() { return title; }

    public String getAuthor() { return author; }

    public int getAvailableCopies() { return availableCopies; }

    //Setters
    public void setTitle(String title) {
        this.title = title;
    }
    public void setAuthor(String author) {
        this.author = author;
    }
    public void setAvailableCopies(int availableCopies) {
        if (availableCopies > 0)
            this.availableCopies = availableCopies;
        else
            this.availableCopies = 0;
    }

    public String toString() {
        return id + " - " + title + ", by " + author + ", qty: " + availableCopies;
    }
}
