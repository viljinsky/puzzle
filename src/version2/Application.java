/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package version2;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

class PuzzleItem {

    int x, y, width, height;
    int col, row;
    Image image;
    Shape shape;

    public PuzzleItem(int col, int row) {
        this.col = col;
        this.row = row;
        width = 30;
        height = 20;
        x = col * width;
        y = row * height;
    }

    public PuzzleItem(int col, int row, int width, int height) {
        this.width = width;
        this.height = height;
        this.col = col;
        this.row = row;
        x = col * width;
        y = row * height;

        GeneralPath path = new GeneralPath();

//        Shape up = new Line2D.Double(0, 0, width, 0);
//        Shape right = new Line2D.Double(width, 0, width, height);
//        Shape buttom = new Line2D.Double(width, height, 0, height);
//        Shape left = new Line2D.Double(0, height, 0, 0);
//        Shape up = new Line2D.Double(x, y, width, y);
//        Shape right = new Line2D.Double(x+width, y, x+width, y+height);
//        Shape buttom = new Line2D.Double(x+width, y+height, x, y+height);
//        Shape left = new Line2D.Double(x, y+height, x, y);
//        path.append(up, false);
//        path.append(right, false);
//        path.append(buttom, false);
//        path.append(left, true);
//        Rectangle r = 
        shape = new Rectangle(0, 0, width, height);
    }

    public Rectangle bounds() {
        return new Rectangle(x, y, width, height);
    }

    @Override
    public String toString() {
        return String.format("%d %d", col, row);
    }

}

class PuzzelListener extends MouseAdapter {

    Component parent;
    ArrayList<PuzzleItem> items;

    PuzzleItem dragObject = null;
    int xOffset;
    int yOffset;

    public PuzzelListener(Component parent, ArrayList<PuzzleItem> items) {
        this.parent = parent;
        this.items = items;
        parent.addMouseListener(this);
        parent.addMouseMotionListener(this);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        PuzzleItem selected = null;
        for (PuzzleItem item : items) {
            if (item.bounds().contains(e.getPoint())) {
                selected = item;
                System.out.println(item);
            }
        }
        if (selected != null) {
            items.remove(selected);
            items.add(selected);
        }
        parent.repaint();

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (dragObject == null) {
            dragObject = items.get(items.size() - 1);
            xOffset = e.getX() - dragObject.x;
            yOffset = e.getY() - dragObject.y;
        }
        if (dragObject != null) {
            dragObject.x = e.getX() - xOffset;
            dragObject.y = e.getY() - yOffset;
        }
        parent.repaint();

    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (dragObject != null) {
            dragObject = null;
            parent.repaint();
        }
    }

}

class Puzzel extends Container {

    Image image;
    ArrayList<PuzzleItem> items = new ArrayList<>();
    int cols = 12, rows = 20;

    PuzzelListener listener = new PuzzelListener(this, items);

    public Puzzel(String fileName) {
        

        try {
            ImageIcon icon = new ImageIcon(getClass().getClassLoader().getResource("source/" + fileName));
            image = icon.getImage();

        } catch (Exception e) {
            image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_ARGB);
        }

        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                items.add(new PuzzleItem(col, row, image.getWidth(this) / cols, image.getHeight(this) / rows));
            }
        }
        for (PuzzleItem item : items) {
            item.image = new BufferedImage(item.width, item.height, BufferedImage.TYPE_INT_ARGB);
            Graphics g = item.image.getGraphics();
            g.drawImage(image, -item.x, -item.y, this);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(image.getWidth(this), image.getHeight(this));
    }

    @Override
    public void paint(Graphics g) {
//        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        for (PuzzleItem item : items) {
            
            g2.drawImage(item.image, item.x, item.y, this);


            AffineTransform old = g2.getTransform();
            try {
                AffineTransform at = new AffineTransform();
                at.translate(item.x+getLocation().x, item.y+getLocation().y);
                g2.setTransform(at);
                g2.draw(item.shape);
            } finally {
                g2.setTransform(old);
            }
        }
    }

}

/**
 *
 * @author viljinsky
 */
public class Application implements Runnable, WindowListener {

    JFrame frame;
    String title = "Application";
    Container content;

    public Application(Container content) {
        this.content = content;
    }

    public Application(Container content,String title) {
        this.content = content;
        this.title = title;
    }
    @Override
    public void run() {
        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(this);
        frame.setContentPane(content);
        frame.pack();
        
        Dimension d = Toolkit.getDefaultToolkit().getScreenSize();        
        frame.setLocation(d.width/2 - frame.getWidth()/2, d.height/2-frame.getHeight()/2);
        frame.setVisible(true);
    }

    @Override
    public void windowOpened(WindowEvent e) {
    }

    @Override
    public void windowClosing(WindowEvent e) {
        if (frame != null) {
            frame.setVisible(false);
            frame.dispose();
            frame = null;
        }
    }

    @Override
    public void windowClosed(WindowEvent e) {
    }

    @Override
    public void windowIconified(WindowEvent e) {
    }

    @Override
    public void windowDeiconified(WindowEvent e) {
    }

    @Override
    public void windowActivated(WindowEvent e) {
    }

    @Override
    public void windowDeactivated(WindowEvent e) {
    }

    public static void main(String[] args) {
        JScrollPane cover = new JScrollPane(new Puzzel("background.jpg"));
        cover.setPreferredSize(new Dimension(800, 600));
        SwingUtilities.invokeLater(new Application(cover,"bacground.jpg"));
    }

}
