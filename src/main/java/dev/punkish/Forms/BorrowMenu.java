package dev.punkish.Forms;

import dev.punkish.LibraryService;
import dev.punkish.Models.Borrower;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class BorrowMenu extends BaseFrame {
    private JPanel borrowMenuBasePanel;
    private JLabel bookNameText;
    private JTable selectedBorrowerTable;
    private JTextField filterText;
    private JButton submitButton;
    private LibraryService libraryService;

    public BorrowMenu() {
        super(720, 480);
        setContent(borrowMenuBasePanel);
        addMenuBar();
        libraryService = LibraryService.getInstance();
        libraryService.selectedBorrower = null;

        showFilteredBorrowers();

        bookNameText.setText(libraryService.selectedBook.getTitle());

        filterText.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showFilteredBorrowers();
            }
        });
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (selectedBorrowerTable.getSelectedRow() != -1) {
                    int id = Integer.parseInt(selectedBorrowerTable.getValueAt(selectedBorrowerTable.getSelectedRow(), 0).toString());

                    int code = libraryService.borrowBook(libraryService.selectedBook.getId(), id);

                    switch (code) {
                        case 404:
                            System.err.println("Book or Borrower not found");
                            break;
                        case 400:
                            System.err.println("Book has no available copies to lend");
                            break;
                        case 403:
                            System.err.println("Borrower has already checked out this book");
                            break;
                        default:
                            new ReturnMenu();
                            dispose();
                            break;
                    }
                }
            }
        });
    }

    private void showFilteredBorrowers() {
        String[] headers = new String[]{"Id", "Name", "Email"};
        DefaultTableModel tableModel = new DefaultTableModel(headers, 0);
        selectedBorrowerTable.setModel(tableModel);

        ArrayList<Borrower> borrowers = libraryService.listAllBorrowers();
        ArrayList<Borrower> selectedBorrowers = new ArrayList<>();

        for (Borrower b : borrowers) {
            if (b.getName().contains(filterText.getText())) {
                selectedBorrowers.add(b);
            }
        }

        if (!selectedBorrowers.isEmpty()) {
            for (Borrower b : selectedBorrowers) {
                tableModel.addRow(new Object[]{b.getId(), b.getName(), b.getEmail()});
            }
        }else {
            for (Borrower b : borrowers) {
                tableModel.addRow(new Object[]{b.getId(), b.getName(), b.getEmail()});
            }
        }
    }
}
