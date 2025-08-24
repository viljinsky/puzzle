/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package version2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 *
 * @author viljinsky
 */
class Test2 extends JPanel implements Runnable {

    ArrayList<Item> items = new ArrayList<>();

    int columnwidth = 50;
    int rowheight = 50;
    Slicer slicer = new Slicer(7, 9, columnwidth, rowheight);

    Item selected = null;

    Item itemAt(Point p) {
        for (int i = items.size() - 1; i >= 0; i--) {
            Item item = items.get(i);
            if (item.hittest(p)) {
                return item;
            }
        }
        return null;

    }

    ArrayList<Item> brothers = new ArrayList<>();

    private MouseAdapter adapter2 = new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) {
            System.out.println(e.getPoint());
            selected = itemAt(e.getPoint());
            if (selected != null) {

                if (e.getButton() == MouseEvent.BUTTON3) {
                    selected.angle += Math.PI / 4;
                }

                brothers.clear();
                for (Item item : items) {
                    if (selected.near(item)) {
                        brothers.add(item);
                    }
                }
                if (brothers.size() > 0) {
                    for (Item item : brothers) {
                        System.out.println(item);
                    }
                }

                selected.xOffset = e.getX() - selected.x;
                selected.yOffset = e.getY() - selected.y;
                items.remove(selected);
                items.add(selected);
            }
            repaint();
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            if (selected != null) {
                selected.x = e.getX() - selected.xOffset;
                selected.y = e.getY() - selected.yOffset;

                if (!e.isControlDown()) {
                    for (Item item : brothers) {
                        item.x = selected.x;
                        item.y = selected.y;
                    }
                }
                repaint();
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (selected != null) {
                for (Item item : items) {
                    if (selected.near(item)) {
                        selected.x = item.x;
                        selected.y = item.y;
                    }
                }
                repaint();
            }
        }

    };

    private class Item {

        int x = 0, y = 0;
        int col, row;
        Shape shape;
        double angle = .0;
        int xOffset, yOffset;

        boolean isLeft(Item item) {
            return item != null && item.col == col - 1 && item.row == row;
        }

        boolean isRight(Item item) {
            return item != null && item.col == col + 1 && item.row == row;
        }

        boolean isUpper(Item item) {
            return item != null && item.col == col && item.row == row - 1;
        }

        boolean isButtom(Item item) {
            return item != null && item.col == col && item.row == row + 1;
        }

        boolean near(Item item) {
            return (item != null) && (item != this) && (Math.abs(x - item.x) < 10) && (Math.abs(y - item.y) < 10);
        }

        public Item(Shape shape, int col, int row) {
            this.col = col;
            this.row = row;
            this.shape = shape;
        }

        boolean hittest(Point p) {
            return shape.contains(new Point(p.x - x, p.y - y));
        }

        @Override
        public String toString() {
            return String.format("%d %d %d %d ", col, row, x, y);
        }

        Point center() {
            Rectangle r = shape.getBounds();
            return new Point(r.x + r.width / 2, r.y + r.height / 2);
        }

        public void paint(Graphics g, boolean selected) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            AffineTransform old = g2.getTransform();
            AffineTransform at = new AffineTransform();
            Point center = center();
            at.translate(x, y);
            at.rotate(angle, center.x, center.y);
            g2.setTransform(at);

            Shape clip = g2.getClip();
            g2.setClip(shape);
            g2.drawImage(image, 0, 0, null);
            g2.setClip(clip);

            //      g2.setColor(Color.WHITE);
            //       g2.fill(shape);
            if (selected) {
                g2.setColor(Color.red);
            } else {
                g2.setColor(Color.LIGHT_GRAY);
            }
            g2.draw(shape);

            g2.setTransform(old);
        }

    }

    Image image;

    public Test2() {

        ImageIcon icon = new ImageIcon(getClass().getClassLoader().getResource("source/background.jpg"));
        int w = icon.getIconWidth();
        int h = icon.getIconHeight();

        double k = Math.max((double) slicer.getWidth() / w, (double) slicer.getHeight() / h);
        w = (int) Math.round(w * k);
        h = (int) Math.round(h * k);
        image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics g = image.getGraphics();
        g.drawImage(icon.getImage(), 0, 0, w, h, this);

        for (int col = 0; col < slicer.cols; col++) {
            for (int row = 0; row < slicer.rows; row++) {
                items.add(new Item(slicer.createShape(col, row), col, row));
            }
        }
        for (Item item : items) {
            item.x = 100;
            item.y = 100;
        }
        addMouseListener(adapter2);
        addMouseMotionListener(adapter2);
        Dimension d = slicer.prefferedSize();
        setPreferredSize(new Dimension(d.width + 200, d.height + 200));
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        for (Item item : items) {
            item.paint(g, item == selected);
        }

    }

    Action act1 = new AbstractAction("shuufle") {

        @Override
        public void actionPerformed(ActionEvent e) {
            int w = getWidth();
            int h = getHeight();
            for (Item item : items) {
                item.x = (int) (100 * Math.random());
                item.y = (int) (100 * Math.random());
            }
            repaint();
            revalidate();
        }

    };

    @Override
    public void run() {

        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Menu");
        menu.add(act1);
        menuBar.add(menu);
        JFrame frame = new JFrame("Application2");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      //  frame.setJMenuBar(menuBar);
        frame.setContentPane(this);

        frame.pack();
        frame.setVisible(true);
        revalidate();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Test2());
    }

}
