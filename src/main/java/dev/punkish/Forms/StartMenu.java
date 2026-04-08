package dev.punkish.Forms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StartMenu extends BaseFrame{
    private JPanel basePanel;
    private JPanel titlePanel;
    private JLabel titleLabel;
    private JButton bookManagementButton;
    private JButton borrowerManagementButton;
    private JButton returnBookButton;

    private JMenuBar menuBar;

    public StartMenu() {
        super(680, 420);
        setContent(basePanel);
        addMenuBar();
        bookManagementButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new BookManagementForm();
                dispose();
            }
        });
        borrowerManagementButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new BorrowerMenu();
                dispose();
            }
        });
        returnBookButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ReturnMenu();
                dispose();
            }
        });
    }
}
