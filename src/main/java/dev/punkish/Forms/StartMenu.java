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
    }

    private void addMenuBar() {
        menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenu helpMenu = new JMenu("Help");

        JMenuItem exitMenuItem = new JMenuItem("Exit");
        JMenuItem aboutMenuItem = new JMenuItem("About");

        exitMenuItem.addActionListener(event -> {
            System.exit(0);
        });

        fileMenu.add(exitMenuItem);
        helpMenu.add(aboutMenuItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }
}
