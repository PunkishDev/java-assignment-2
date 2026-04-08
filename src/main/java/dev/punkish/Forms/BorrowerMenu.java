package dev.punkish.Forms;

import dev.punkish.LibraryService;
import dev.punkish.Models.Book;
import dev.punkish.Models.Borrower;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class BorrowerMenu extends BaseFrame{
    private JPanel borrowerMenuBase;
    private JTable borrowerTable;
    private JPanel BorrowerAddPanel;
    private JTextField nameText;
    private JTextField emailText;
    private JButton submitButton;

    private LibraryService libraryService;

    private DefaultTableModel borrowerModel;

    public BorrowerMenu() {
        super(720, 480);
        setContent(borrowerMenuBase);
        addMenuBar();
        libraryService = LibraryService.getInstance();
        refreshTable();
        addSelectionPopup();

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (libraryService.selectedBorrower == null) {
                    if (!nameText.getText().isBlank() && !emailText.getText().isBlank()) {
                        libraryService.addNewBorrower(nameText.getText(), emailText.getText());
                        emptyFields();
                        refreshTable();
                    }
                }else {
                    libraryService.selectedBorrower.setName(nameText.getText());
                    libraryService.selectedBorrower.setEmail(emailText.getText());

                    libraryService.updateBorrower(libraryService.selectedBorrower);
                    refreshTable();
                    submitButton.setText("Add Borrower");
                    emptyFields();
                }
            }
        });
    }

    private void refreshTable() {
        String[] headers = {"Id", "Name", "Email"};
        borrowerModel = new DefaultTableModel(headers, 0);

        ArrayList<Borrower> borrowers = libraryService.listAllBorrowers();

        for (Borrower b : borrowers) {
            borrowerModel.addRow(new Object[]{b.getId(), b.getName(), b.getEmail()});
        }

        borrowerTable.setModel(borrowerModel);
    }

    private void emptyFields() {
        nameText.setText("");
        emailText.setText("");
        libraryService.selectedBorrower = null;
    }

    private void addSelectionPopup() {
        JPopupMenu selectionMenu = new JPopupMenu();
        JMenuItem updateBorrowerItem = new JMenuItem("Update");
        JMenuItem deleteBorrowerItem = new JMenuItem("Delete");

        updateBorrowerItem.addActionListener(event -> {
            int id = Integer.parseInt(borrowerTable.getValueAt(borrowerTable.getSelectedRow(), 0).toString());
            String name = borrowerTable.getValueAt(borrowerTable.getSelectedRow(), 1).toString();
            String email = borrowerTable.getValueAt(borrowerTable.getSelectedRow(), 2).toString();

            libraryService.selectedBorrower = new Borrower(id, name, email);

            submitButton.setText("Update Borrower");
            nameText.setText(libraryService.selectedBorrower.getName());
            emailText.setText(libraryService.selectedBorrower.getEmail());
        });
        deleteBorrowerItem.addActionListener(event -> {
            int id = Integer.parseInt(borrowerTable.getValueAt(borrowerTable.getSelectedRow(), 0).toString());

            int code = libraryService.deleteBorrower(id);

            if (code == 0) {
                refreshTable();
            }else {
                IO.println("Could not delete: Error " + code);
            }
        });

        selectionMenu.add(updateBorrowerItem);
        selectionMenu.add(deleteBorrowerItem);

        borrowerTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);

                int row = borrowerTable.rowAtPoint(e.getPoint());

                borrowerTable.setRowSelectionInterval(row, row);

                selectionMenu.show(e.getComponent(), e.getX(), e.getY());
            }
        });
    }
}
