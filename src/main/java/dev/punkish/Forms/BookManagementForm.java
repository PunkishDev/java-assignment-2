package dev.punkish.Forms;

import dev.punkish.LibraryService;
import dev.punkish.Models.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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

    public BookManagementForm() {
        libraryService = LibraryService.getInstance();

        super(720, 480);
        setContent(bookManagementBase);
        addMenuBar();
        refreshTable();
        addSelectionPopup();

        libraryService.selectedBook = null;
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (libraryService.selectedBook == null) { //Same fields are used for the update and new books
                    if (!bookTitleText.getText().isBlank() && !bookAuthorText.getText().isBlank()) {
                        libraryService.addNewBook(
                                bookTitleText.getText(),
                                bookAuthorText.getText(),
                                Integer.parseInt(copiesAvailableSpin.getValue().toString())); //it returns an object, so I had to parse it to string then to int
                    }
                } else {
                    libraryService.selectedBook.setTitle(bookTitleText.getText());
                    libraryService.selectedBook.setAuthor(bookAuthorText.getText());
                    libraryService.selectedBook.setAvailableCopies(Integer.parseInt(copiesAvailableSpin.getValue().toString()));

                    libraryService.updateBook(libraryService.selectedBook);

                    libraryService.selectedBook = null;
                    submitButton.setText("Add Book");
                }

                bookTitleText.setText("");
                bookAuthorText.setText("");
                copiesAvailableSpin.setValue(0);
                refreshTable();
            }
        });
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
        JMenuItem deleteBookItem = new JMenuItem("Delete");

        updateBookItem.addActionListener(event -> {
           int id = Integer.parseInt(booksTable.getValueAt(booksTable.getSelectedRow(), 0).toString());
           String title = booksTable.getValueAt(booksTable.getSelectedRow(), 1).toString();
           String author = booksTable.getValueAt(booksTable.getSelectedRow(), 2).toString();
           int copies = Integer.parseInt(booksTable.getValueAt(booksTable.getSelectedRow(), 3).toString());

           libraryService.selectedBook = new Book(id, title, author, copies);

           submitButton.setText("Update Book");
           bookTitleText.setText(libraryService.selectedBook.getTitle());
           bookAuthorText.setText(libraryService.selectedBook.getAuthor());
           copiesAvailableSpin.setValue(libraryService.selectedBook.getAvailableCopies());
        });
        borrowBookItem.addActionListener(event -> {
            int copies = Integer.parseInt(booksTable.getValueAt(booksTable.getSelectedRow(), 3).toString());

            if (copies > 0) {
                for (Book b : libraryService.listAllBooks()) {
                    if (b.getId() == Integer.parseInt(booksTable.getValueAt(booksTable.getSelectedRow(), 0).toString())) {
                        libraryService.selectedBook = b;
                        break;
                    }
                }

                if (libraryService.selectedBook != null) {
                    new BorrowMenu();
                    dispose();
                }
            }
        });
        deleteBookItem.addActionListener(event -> {
           int id = Integer.parseInt(booksTable.getValueAt(booksTable.getSelectedRow(), 0).toString());

           int code = libraryService.deleteBook(id);

           if (code == 0) {
               refreshTable();
           }else {
               IO.println("Could not delete: Error " + code);
           }
        });

        selectionMenu.add(updateBookItem);
        selectionMenu.add(deleteBookItem);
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
