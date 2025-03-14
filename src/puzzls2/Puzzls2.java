/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package puzzls2;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

class CurveDemo5 {

    GeneralPath path = new GeneralPath();

    static CubicCurve2D curve(Point p1, Point p2, Point p3, Point p4) {
        return new CubicCurve2D.Double(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y, p4.x, p4.y);
    }

    static Point swap(Point p, Point center) {
        return new Point(center.x + (center.x - p.x), center.y + (center.y - p.y));
    }

    public static Shape vertical(Point start, Point stop, int width) {
        GeneralPath pt = new GeneralPath();
        int dx = width / 7;
        int dy = (stop.y - start.y) / 3;

        Point p1 = new Point(start.x + dx, start.y + dy);
        Point c1 = new Point(start.x, start.y + dy);

        pt.append(curve(start, c1, c1, p1), false);

        Point p2 = new Point(stop.x + dx, stop.y - dy);
        Point c2 = new Point(stop.x, stop.y - dy);

        pt.append(curve(p1, swap(c1, p1), swap(c2, p2), p2), true);

        pt.append(curve(p2, c2, c2, stop), false);

        return pt;
    }

    public static Shape horizontal(Point start, Point stop, int height) {
        GeneralPath pt1 = new GeneralPath();
        int width = stop.x - start.x;

        int dx = width / 3;
        int dy = height / 6;

        int sg = (start.x - stop.x) / 10;
        Point p2 = new Point(start.x + dx, start.y - dy);
        Point p5 = new Point(start.x + width / 2 + sg, start.y);
        Point p3 = new Point(start.x + 2 * dx, start.y - dy);
        Point p6 = new Point(start.x + width / 2 - sg, start.y);

        pt1.append(curve(start, p5, p5, p2), false);
        pt1.append(curve(p2, swap(p5, p2), swap(p6, p3), p3), true);
        pt1.append(curve(p3, p6, p6, stop), true);
        return pt1;
    }

    public CurveDemo5(Rectangle bound) {

        path.append(horizontal(new Point(bound.x, bound.y), new Point(bound.x + bound.width, bound.y), bound.height), false);
        path.append(vertical(new Point(bound.x + bound.width, bound.y), new Point(bound.x + bound.width, bound.y + bound.height), bound.width), true);
        path.append(horizontal(new Point(bound.x + bound.width, bound.y + bound.height), new Point(bound.x, bound.y + bound.height), bound.height), false);
        path.append(vertical(new Point(bound.x, bound.y + bound.height), new Point(bound.x, bound.y), -bound.width), true);

    }

    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setStroke(new BasicStroke(2));
        g2.setPaint(Color.BLUE);
        g2.draw(path);
    }

}

class PuzzleItem implements ImageObserver {

    int col;
    int row;
    private Image image;
    Point center;
    Puzzle puzzle;

    public PuzzleItem() {
    }

    @Override
    public boolean imageUpdate(Image img, int infoflags, int x, int y, int width, int height) {
        return true;
    }

    Rectangle bound() {
        return new Rectangle(center.x - puzzle.itemWidth / 2, center.y - puzzle.itemHeight / 2, puzzle.itemWidth, puzzle.itemHeight);
    }

    public boolean hitTest(Point p) {
        return bound().contains(p);
    }

    public PuzzleItem(Puzzle puzzel, int col, int row) {
        this.puzzle = puzzel;
        this.col = col;
        this.row = row;
        this.center = new Point(col * puzzel.itemWidth + puzzel.itemWidth / 2, row * puzzel.itemHeight + puzzel.itemHeight / 2);
        Rectangle b = bound();
        this.image = new BufferedImage(b.width, b.height, BufferedImage.TYPE_INT_ARGB);
        this.image.getGraphics().drawImage(puzzel.image, -center.x, -center.y, this);
//        this.shape = new Rectangle(col*puzzel.itemWidth,row*puzzel.itemHeight,puzzel.itemWidth,puzzel.itemHeight);

    }

    public void paint(Graphics g) {
        Rectangle b = bound();
        if (image != null) {
            g.drawImage(image, b.x, b.y, this);           
        }
    }

    @Override
    public String toString() {
        return String.format("puzzleIte %d %d ", col, row);
    }

}

class Puzzle extends ArrayList<PuzzleItem> implements ImageObserver {

    Image image;
    int width;
    int height;
    int itemWidth;
    int itemHeight;
    int colCount;
    int rowCount;
    GeneralPath path;

    public Puzzle(String fileName, int colCount, int rowCount) {
        try {
            
            ImageIcon icon = new ImageIcon(getClass().getClassLoader().getResource("source/background.jpg"));
            this.image = icon.getImage();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(0);
        }
        this.colCount = colCount;
        this.rowCount = rowCount;
        initComponnet();
    }

    @Override
    public boolean add(PuzzleItem e) {
        e.puzzle = this;
        return super.add(e);
    }

    private void initComponnet() {
        path = new GeneralPath();
        width = image.getWidth(this);
        height = image.getHeight(this);
        itemWidth = width / colCount;
        itemHeight = height / rowCount;
        for (int col = 0; col < colCount; col++) {
            for (int row = 0; row < rowCount; row++) {
                add(new PuzzleItem(this, col, row));
                
                
                
                Point p = new Point(col * itemWidth, row * itemHeight);
                Point p1 = new Point(col * itemWidth, (row + 1) * itemHeight);
                Point p2 = new Point((col + 1) * itemWidth, row * itemHeight);

                Double n = (0.5 - Math.random());

                int k = n > 0 ? 1 : -1;

                if (col == 0) {
                    path.append(new Line2D.Double(p.x, p.y, p1.x, p1.y),false);
                } else {
                    path.append(CurveDemo5.vertical(p, p1, k * itemHeight),false);
                }

                n = 0.5 - Math.random();
                k = n > 0 ? 1 : -1;

                if (row == 0) {
                    path.append(new Line2D.Double(p.x, p.y, p2.x, p2.y),false);
                } else {
                    path.append(CurveDemo5.horizontal(p, p2, k * itemWidth),false);
                }
            }
        }

    }

    @Override
    public boolean imageUpdate(Image img, int infoflags, int x, int y, int width, int height) {
        System.out.println("update image");
        return true;
    }

    public void paint(Graphics g) {

        Graphics2D g2 = (Graphics2D) g;

        for (PuzzleItem item : this) {
            item.paint(g2);
        }

        g2.draw(path);
    }

    public boolean hitTest(Point p) {
        for (PuzzleItem item : this) {
            if (item.hitTest(p)) {
                System.out.println(item);
                return true;
            }
        }
        return false;
    }

    PuzzleItem item(int col, int row) {
        for (PuzzleItem item : this) {
            if (item.col == col && item.row == row) {
                return item;
            }
        }
        return null;
    }

    PuzzleItem itemAt(Point point) {
        for (PuzzleItem item : this) {
            if (item.hitTest(point)) {
                return item;
            }
        }
        return null;
    }

}

class Browser extends JComponent implements MouseMotionListener, MouseListener {

    Point p;

    private Puzzle puzzle;

    private PuzzleItem item;

    @Override
    public void mouseDragged(MouseEvent e) {
        if (item != null) {
            item.center = new Point(e.getX() - p.x, e.getY() - p.y);
            repaint();
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
        item = puzzle.itemAt(e.getPoint());
        if (item != null) {
            System.out.println(item);
            puzzle.remove(item);
            puzzle.add(item);
            p = new Point(e.getX() - item.center.x, e.getY() - item.center.y);
            repaint();
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (item != null) {
            Point p = new Point(item.col * puzzle.itemWidth + puzzle.itemWidth / 2, item.row * puzzle.itemHeight + puzzle.itemHeight / 2);
            item.center = p;
            item = null;
            repaint();
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    public Browser(Puzzle puzzle) {
        this.puzzle = puzzle;
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(this.puzzle.width, puzzle.height));
        addMouseListener(this);
        addMouseMotionListener(this);
    }

    @Override
    public void paint(Graphics g) {
        puzzle.paint(g);
        PuzzleItem item = puzzle.item(3, 1);
        CurveDemo5 d = new CurveDemo5(item.bound());
        d.paint(g);
    }

}

public class Puzzls2 extends Container implements Runnable, WindowListener {

    JFrame frame;
    String title = "Puzzls2";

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

    @Override
    public void run() {

        Browser browser;
        try {
            Puzzle puzzle = new Puzzle("background.jpg", 10, 20);
            browser = new Browser(puzzle);

            JScrollPane cover = new JScrollPane(browser);
            cover.setPreferredSize(new Dimension(800, 600));

            frame = new JFrame(title);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.addWindowListener(this);
            frame.setContentPane(cover);
            frame.pack();
            frame.setVisible(true);

        } catch (Exception e) {
            System.err.println("" + e.getMessage());
        }

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Puzzls2());
    }
}
