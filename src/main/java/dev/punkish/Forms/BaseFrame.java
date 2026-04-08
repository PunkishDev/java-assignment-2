package dev.punkish.Forms;

import javax.swing.*;

public class BaseFrame extends JFrame {

    public BaseFrame(int width, int height) {
        setSize(width, height);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    protected void setContent(JPanel contentPane) {
        setContentPane(contentPane);
        setVisible(true);
    }

    protected void addMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

        JMenuItem mainMenuItem = new JMenuItem("Main Menu");
        JMenuItem bookMenuItem = new JMenuItem("Books");
        JMenuItem borrowerMenuItem = new JMenuItem("Borrowers");
        JMenuItem returnBookItem = new JMenuItem("Return a Book");
        JMenuItem exitItem = new JMenuItem("Exit");

        mainMenuItem.addActionListener(event -> {
            new StartMenu();
            dispose();
        });
        bookMenuItem.addActionListener(event -> {
            new BookManagementForm();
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
        exitItem.addActionListener(event -> {
            System.exit(0);
        });

        fileMenu.add(mainMenuItem);
        fileMenu.add(bookMenuItem);
        fileMenu.add(borrowerMenuItem);
        fileMenu.add(returnBookItem);
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);

        setJMenuBar(menuBar);
    }
}
