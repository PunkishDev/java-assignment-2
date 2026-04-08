package dev.punkish.Forms;

import dev.punkish.LibraryService;
import dev.punkish.Models.BorrowedBook;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class ReturnMenu extends BaseFrame{
    private JPanel returnMenuBase;
    private JTable borrowedBooksTable;

    private LibraryService libraryService;

    public ReturnMenu() {
        super(720, 480);
        setContent(returnMenuBase);
        addMenuBar();

        libraryService = LibraryService.getInstance();

        refreshTable();
        addPopupMenu();
    }

    private void refreshTable() {
        String[] headers = new String[]{"Id", "Book Id", "Book", "Borrower Id", "Borrower", "Checkout Date", "Return Date"};
        DefaultTableModel model = new DefaultTableModel(headers, 0);
        borrowedBooksTable.setModel(model);

        ArrayList<BorrowedBook> borrowedBooks = libraryService.listAllBorrowedBooks();

        for (BorrowedBook bb : borrowedBooks) {
            model.addRow(new Object[]{bb.getId(), bb.getBookId(), bb.getBookName(), bb.getBorrowerId(), bb.getBorrowerName(), bb.getBorrowDate(), bb.getReturnDate()});
        }
    }

    private void addPopupMenu() {
        JPopupMenu popup = new JPopupMenu();

        JMenuItem returnItem = new JMenuItem("Return");


        returnItem.addActionListener(event -> {
            int code = libraryService.returnBook(Integer.parseInt(borrowedBooksTable.getValueAt(borrowedBooksTable.getSelectedRow(), 1).toString()),
                    Integer.parseInt(borrowedBooksTable.getValueAt(borrowedBooksTable.getSelectedRow(), 3).toString()));

                if (code == 404)
                    System.err.println("Book borrow doesn't exist!");

                refreshTable();
        });

        popup.add(returnItem);

        borrowedBooksTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);

                int row = borrowedBooksTable.rowAtPoint(e.getPoint());

                borrowedBooksTable.setRowSelectionInterval(row, row);

                popup.show(e.getComponent(), e.getX(), e.getY());
            }
        });
    }
}
