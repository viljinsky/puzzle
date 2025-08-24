/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package version2;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

class Item {

    int xOffset, yOffset;
    int tx = 0, ty = 0;
    int col;
    int row;
    double angle = .0;
    Shape shape;
    public static Image image;

    public Item(Shape shape, int col, int row) {
        this.shape = shape;
        this.col = col;
        this.row = row;
    }

    @Override
    public String toString() {
        return String.format("col = %d row = %d  %d %d ", col, row, tx, ty);
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        AffineTransform old = g2.getTransform();
        AffineTransform at = new AffineTransform();
        Rectangle r = shape.getBounds();
        //at.rotate(angle,r.x+r.width/2,r.y+r.height/2);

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

/**
 *
 * @author viljinsky
 */
class Puzzles extends ArrayList<Item> implements ImageObserver {

    Slicer slicer;

    public Dimension prefferedSize() {
        return slicer.prefferedSize();
    }

    @Override
    public boolean imageUpdate(Image img, int infoflags, int x, int y, int width, int height) {
        throw new UnsupportedOperationException("Not supported yet.");

    }

    public Puzzles(int columnwidth, int rowheight) {
        ImageIcon icon = new ImageIcon(getClass().getClassLoader().getResource("source/background.jpg"));

        int w = icon.getIconWidth();
        int h = icon.getIconHeight();
        double k = Math.min((double) 800 / w, (double) 800 / h);
        w = (int) Math.round(w * k);
        h = (int) Math.round(h * k);
        Item.image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics g = Item.image.getGraphics();
        g.drawImage(icon.getImage(), 0, 0, w, h, this);

        int cols = Item.image.getWidth(this) / columnwidth;
        int rows = Item.image.getHeight(this) / rowheight;

        slicer = new Slicer(cols, rows, columnwidth, rowheight);

        int dx = slicer.prefferedSize().width;
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                add(new Item(slicer.createShape(col, row), col, row));
            }
        }
    }

}

class Adapter extends MouseAdapter {

    ArrayList<Item> items;
    Item selected;
    Component parent;
    int x0, y0;

    public Adapter(Component parent, ArrayList<Item> items) {
        this.items = items;
        this.parent = parent;
        parent.addMouseListener(this);
        parent.addMouseMotionListener(this);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        for (Item item : items) {
            x0 = e.getX();
            y0 = e.getY();
            if (item.shape.contains(e.getX() - item.tx, e.getY() - item.ty)) {
                selected = item;
                selected.xOffset = item.tx;
                selected.yOffset = item.ty;
                selected.angle += Math.PI / 4;
            }
        }
        if (selected != null) {
            items.remove(selected);
            items.add(selected);
            System.out.println(selected);
        }
        parent.repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (selected != null) {
            selected.tx = selected.xOffset + e.getX() - x0;
            selected.ty = selected.yOffset + e.getY() - y0;
            parent.repaint();
        }

    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (selected != null) {
            selected = null;
            parent.repaint();
        }
    }

};



public class Main extends JPanel implements Runnable {

    Puzzles app = new Puzzles(100, 100);

    private Item left(Item item) {
        for (Item n : app) {
            if (n.row == item.row && n.col == item.col - 1) {
                return n;
            }
        }
        return null;
    }

    private Item right(Item item) {
        for (Item n : app) {
            if (n.row == item.row && n.col == item.col + 1) {
                return n;
            }
        }
        return null;
    }

    private Item upper(Item item) {
        for (Item n : app) {
            if (n.row == item.row - 1 && n.col == item.col) {
                return n;
            }
        }
        return null;
    }

    private Item buttom(Item item) {
        for (Item n : app) {
            if (n.row == item.row + 1 && n.col == item.col) {
                return n;
            }
        }
        return null;
    }

    private boolean beeside(Item n1, Item n2) {
        if (n1 == null || n2 == null) {
            return false;
        } else {
            return Math.abs(n1.tx - n2.tx) < 5 && Math.abs(n1.ty - n2.ty) < 5;
        }
    }

    private ArrayList<Item> chain;
    
    ArrayList<Item> near(Item item){
        ArrayList<Item> res = new ArrayList<>();
        Item n = left(item);
        if (beeside(n,item)){
            res.add(n);
        }
        n=right(item);
        if (beeside(n,item)){
            res.add(n);
        }
        n= upper(item);
        if (beeside(n,item)){
            res.add(n);
        }
        n= buttom(item);
        if (beeside(n,item)){
            res.add(n);
        }
        return  res;
    }
    
    void chain(Item item){
        
        for(Item n:near(item)){
            if (!chain.contains(n)){
                chain.add(n);
            }
//            chain(n);
        }
    }

    private Adapter adapter = new Adapter(this, app) {
        @Override
        public void mousePressed(MouseEvent e) {
            super.mousePressed(e);
            chain = new ArrayList<>();
            if (!e.isControlDown()) {
                if (selected != null) {
                    chain.add(selected);
                    chain(selected);
                    if (chain.size() > 0) {
                        System.out.println("chain");
                        for (Item n : chain) {
                            System.out.println(n);
                        }
                    }
                }
            }
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            super.mouseDragged(e); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
            if (selected != null) {
                for (Item n : chain) {
                    n.tx = selected.tx;
                    n.ty = selected.ty;
                }
                repaint();
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            try {
                if (selected != null) {

                    Item item;
                    item = left(selected);
                    if (beeside(selected, item)) {
                        selected.tx = item.tx;
                        selected.ty = item.ty;
                        return;
                    }

                    item = right(selected);
                    if (beeside(selected, item)) {
                        selected.tx = item.tx;
                        selected.ty = item.ty;
                        return;
                    }

                    item = upper(selected);
                    if (beeside(selected, item)) {
                        selected.tx = item.tx;
                        selected.ty = item.ty;
                        return;
                    }
                    item = buttom(selected);
                    if (beeside(selected, item)) {
                        selected.tx = item.tx;
                        selected.ty = item.ty;
                        return;
                    }
                }
            } finally {
                gameOver();
                super.mouseReleased(e);
            }
        }

    };

    public Main() {
                
    }

    void shufle() {
        for (Item item : app) {
            item.tx = (int) (Math.random() * 100);
            item.ty = (int) (Math.random() * 100);
        }
    }

    void gameOver() {
        Item i = app.get(0);
        for (Item item : app) {
            if (!(i.tx == item.tx && i.ty == item.ty)) {
                return;
            }
        }
        System.out.println("puzzle is compleeted");
    }

    @Override
    public Dimension getPreferredSize() {
        return app.prefferedSize();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (Item item : app) {
            item.draw(g);
        }

    }
    
    JFrame frame;

    @Override
    public void run() {

        shufle();
        frame = new JFrame("Application");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(this);
        frame.pack();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                new Main()
        );
    }

}
