package dev.punkish.Forms;

import dev.punkish.LibraryService;
import dev.punkish.Models.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class BookManagementForm extends BaseFrame{
    private JPanel bookManagementBase;
    private JTable booksTable;
    private JPanel addBookPanel;
    private JTextField bookTitleText;
    private JTextField bookAuthorText;
    private JButton submitButton;
    private JSpinner copiesAvailableSpin;
    private JLabel titleLabel;
    private LibraryService libraryService;

    private DefaultTableModel booksModel;

    private Book selectedBook;

    public BookManagementForm() {
        libraryService = LibraryService.getInstance();

        super(720, 480);
        setContent(bookManagementBase);
        addMenuBar();
        refreshTable();
        addSelectionPopup();

        selectedBook = null;
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedBook == null) { //Same fields are used for the update and new books
                    if (!bookTitleText.getText().isBlank() && !bookAuthorText.getText().isBlank()) {
                        libraryService.addNewBook(
                                bookTitleText.getText(),
                                bookAuthorText.getText(),
                                Integer.parseInt(copiesAvailableSpin.getValue().toString())); //it returns an object, so I had to parse it to string then to int
                    }
                } else {
                    selectedBook.setTitle(bookTitleText.getText());
                    selectedBook.setAuthor(bookAuthorText.getText());
                    selectedBook.setAvailableCopies(Integer.parseInt(copiesAvailableSpin.getValue().toString()));

                    libraryService.updateBook(selectedBook);

                    selectedBook = null;
                    submitButton.setText("Add Book");
                }

                bookTitleText.setText("");
                bookAuthorText.setText("");
                copiesAvailableSpin.setValue(0);
                refreshTable();
            }
        });
    }

    private void addMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem mainMenuItem = new JMenuItem("Main Menu");
        JMenuItem borrowerMenuItem = new JMenuItem("Borrowers");
        JMenuItem returnBookItem = new JMenuItem("Return a Book");
        JMenuItem borrowBookItem = new JMenuItem("Borrow a Book");

        mainMenuItem.addActionListener(event -> {
            new StartMenu();
            dispose();
        });
        borrowerMenuItem.addActionListener(event -> {
            new BorrowerMenu();
            dispose();
        });
        returnBookItem.addActionListener(event -> {
            new ReturnMenu();
            dispose();
        });
        borrowBookItem.addActionListener(event -> {
            new BorrowMenu();
            dispose();
        });

        fileMenu.add(mainMenuItem);
        fileMenu.add(borrowerMenuItem);
        fileMenu.add(returnBookItem);
        fileMenu.add(borrowBookItem);

        menuBar.add(fileMenu);

        setJMenuBar(menuBar);
    }
    private void refreshTable() {
        String[] tableHeaders = {"Id", "Title", "Author", "Copies Available"};
        booksModel = new DefaultTableModel(tableHeaders, 0);
        booksTable.setModel(booksModel);

        ArrayList<Book> books = libraryService.listAllBooks();

        for (Book book : books) {
            booksModel.addRow(new Object[]{book.getId(), book.getTitle(), book.getAuthor(), book.getAvailableCopies()});
        }
    }
    private void addSelectionPopup() {
        JPopupMenu selectionMenu = new JPopupMenu();
        JMenuItem updateBookItem = new JMenuItem("Update");
        JMenuItem borrowBookItem = new JMenuItem("Borrow");

        updateBookItem.addActionListener(event -> {
           int id = Integer.parseInt(booksTable.getValueAt(booksTable.getSelectedRow(), 0).toString());
           String title = booksTable.getValueAt(booksTable.getSelectedRow(), 1).toString();
           String author = booksTable.getValueAt(booksTable.getSelectedRow(), 2).toString();
           int copies = Integer.parseInt(booksTable.getValueAt(booksTable.getSelectedRow(), 3).toString());

           selectedBook = new Book(id, title, author, copies);

           submitButton.setText("Update Book");
           bookTitleText.setText(selectedBook.getTitle());
           bookAuthorText.setText(selectedBook.getAuthor());
           copiesAvailableSpin.setValue(selectedBook.getAvailableCopies());
        });

        selectionMenu.add(updateBookItem);
        selectionMenu.add(borrowBookItem);

        booksTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);

                int row = booksTable.rowAtPoint(e.getPoint());

                booksTable.setRowSelectionInterval(row, row);

                selectionMenu.show(e.getComponent(), e.getX(), e.getY());
            }
        });
    }
}
