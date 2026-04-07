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
}
