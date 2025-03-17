/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package version2;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 *
 * @author viljinsky
 */
public class Application2 extends JPanel implements Runnable {

    Image image;

    class Item {

        int tx = 0, ty = 0;
        int x;
        int y;
        int col;
        int row;
        Shape shape;

        public Item(Shape shape, int col, int row, int x, int y) {
            this.shape = shape;
            this.col = col;
            this.row = row;
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return String.format("col = %d row = %d x = %d y = %d %d %d ", col, row, x, y, tx, ty);
        }

        public void draw(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;

            AffineTransform old = g2.getTransform();
            AffineTransform at = new AffineTransform();
            at.translate(tx, ty);
            g2.setTransform(at);

            Shape clip = g2.getClip();
            g2.setClip(shape);
            g2.drawImage(image, 0, 0, null);
            g2.setClip(clip);

            g2.draw(shape);

            g2.setTransform(old);

        }

    }
    Item selected = null;
    Slicer slicer;
    ArrayList<Item> items = new ArrayList<>();

    int x0, y0;
    int xOffset,yOffset;

    MouseAdapter adapter = new MouseAdapter() {
        @Override
        public void mouseDragged(MouseEvent e) {
            if (selected != null) {

                selected.tx = xOffset + e.getX() - x0;
                selected.ty = yOffset + e.getY() - y0;
                repaint();
//                System.out.println(selected);
            }

        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (selected != null) {
                selected = null;
                repaint();
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            for (Item item : items) {
                x0 = e.getX();
                y0 = e.getY();
                if (item.shape.contains(e.getX() - item.tx, e.getY() - item.ty)) {
                    selected = item;
                    xOffset = item.tx;
                    yOffset = item.ty;
                }
            }
            if (selected != null) {
                items.remove(selected);
                items.add(selected);
//                System.out.println(selected);
            }
            repaint();
        }

    };

    public Application2() {
        ImageIcon icon = new ImageIcon(getClass().getClassLoader().getResource("source/background.jpg"));
        image = icon.getImage();

        int columnwidth = 60, rowheight = 60;
        int cols = image.getWidth(this) / columnwidth;
        int rows = image.getHeight(this) / rowheight;

        slicer = new Slicer(cols, rows, columnwidth, rowheight);

        int dx = slicer.prefferedSize().width;
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                items.add(new Item(slicer.createShape(col, row), col, row, col * columnwidth, row * rowheight));
            }
        }

        setPreferredSize(new Dimension(dx, 600));
        addMouseListener(adapter);
        addMouseMotionListener(adapter);

    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        for (Item item : items) {
            item.draw(g);
        }

    }

    @Override
    public void run() {
        JFrame frame = new JFrame("Application2");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(this);
        frame.pack();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Application2());
    }

}
