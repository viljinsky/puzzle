/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package version2;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.JPanel;

public abstract class PuzzleCurve {

    int x, y, x2, y2;
    boolean isLine;

    ArrayList<Point> points = new ArrayList<>();

    public abstract Shape shape();

    public void draw(Graphics g) {
        for (Point p : points) {
            g.drawRect(p.x - 2, p.y - 2, 5, 5);
        }
    }

    public static class Horizontal extends PuzzleCurve {

        public Horizontal(int x, int y, int x2, int y2, boolean isLine) {
            this.x = x;
            this.y = y;
            this.x2 = x2;
            this.y2 = y2;
            this.isLine = isLine;

            int dx = (x2 - x) / 6;
            int dy = (x2 - x) / 3;

            points.add(new Point(x + dx, y));
            points.add(new Point(x + dx + dx + dx, y));
            points.add(new Point(x, y + dy));

            points.add(new Point(x + dx + dx + dx, y + dy));

            points.add(new Point(x + dx + dx + dx + dx + dx + dx, y + dy));
            points.add(new Point(x + dx + dx + dx, y));
            points.add(new Point(x2 - dx, y2));
        }

        @Override
        public Shape shape() {
            Point p1 = points.get(0);
            Point p2 = points.get(1);
            Point p3 = points.get(2);
            Point p4 = points.get(3);
            Point p5 = points.get(4);
            Point p6 = points.get(5);
            Point p7 = points.get(6);
            
            GeneralPath path = new GeneralPath();
            if (isLine) {
                path.append(new Line2D.Double(x, y, x2, y2), false);
            } else {
                path.append(new Line2D.Double(x, y, p1.x, p1.y), false);
                path.append(new CubicCurve2D.Double(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y, p4.x, p4.y), true);
                path.append(new CubicCurve2D.Double(p4.x, p4.y, p5.x, p5.y, p6.x, p6.y, p7.x, p7.y), true);
                path.append(new Line2D.Double(p7.x, p7.y, x2, y2), true);
            }
            return path;
        }

    }

    public static class Vertical extends PuzzleCurve {

        public Vertical(int x, int y, int x2, int y2, boolean isLine) {
            this.x = x;
            this.y = y;
            this.x2 = x2;
            this.y2 = y2;
            this.isLine = isLine;

            int dx = (y2 - y) / 3;
            int dy = (y2 - y) / 6;

            points.add(new Point(x, y + dy));
            points.add(new Point(x, y + 3 * dy));
            points.add(new Point(x + dx, y + dy));
            points.add(new Point(x + dx, y + 3 * dy));
            points.add(new Point(x + dx, y + 5 * dy));
            points.add(new Point(x, y + 3 * dy));
            points.add(new Point(x2, y2 - dy));

        }

        @Override
        public Shape shape() {

            GeneralPath path = new GeneralPath();
            Point p1 = points.get(0);
            Point p2 = points.get(1);
            Point p3 = points.get(2);
            Point p4 = points.get(3);
            Point p5 = points.get(4);
            Point p6 = points.get(5);
            Point p7 = points.get(6);

            if (isLine) {
                path.append(new Line2D.Double(x, y, x2, y2), false);
            } else {
                path.append(new Line2D.Double(x, y, p1.x, p1.y), false);
                path.append(new CubicCurve2D.Double(p1.x, p1.y, p2.x, p2.y, p3.x, p3.y, p4.x, p4.y), true);
                path.append(new CubicCurve2D.Double(p4.x, p4.y, p5.x, p5.y, p6.x, p6.y, p7.x, p7.y), true);
                path.append(new Line2D.Double(p7.x, p7.y, x2, y2), true);
            }
            return path;
        }

    }

    public static Shape createPuzzle(Rectangle r) {
        return PuzzleCurve.createPuzzle(r, false, false, false, false);
    }

    public static Shape createPuzzle(Rectangle r, boolean up, boolean right, boolean buttom, boolean left) {

        Point p1 = new Point(r.x, r.y);
        Point p2 = new Point(r.x + r.width, r.y);
        Point p3 = new Point(r.x + r.width, r.y + r.height);
        Point p4 = new Point(r.x, r.y + r.height);

        GeneralPath path = new GeneralPath();
        path.append(new PuzzleCurve.Horizontal(p1.x, p1.y, p2.x, p2.y, up).shape(), true);
        path.append(new PuzzleCurve.Vertical(p2.x, p2.y, p3.x, p3.y, right).shape(), true);
        path.append(new PuzzleCurve.Horizontal(p3.x, p3.y, p4.x, p4.y, buttom).shape(), true);
        path.append(new PuzzleCurve.Vertical(p4.x, p4.y, p1.x, p1.y, left).shape(), true);

        return path;

    }

}

/**
 *
 * @author viljinsky
 */
class TestShape extends JPanel {

    int cols = 10, rows = 5;
    int columnwidth = 60, rowheight = 60;
    ArrayList<Shape> shapes = new ArrayList<>();

    public TestShape() {
        setPreferredSize(new Dimension(800, 600));
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                Rectangle r = new Rectangle(col * columnwidth, row * rowheight, columnwidth, rowheight);
                shapes.add(PuzzleCurve.createPuzzle(r, row == 0, col == cols - 1, row == rows - 1, col == 0));
            }
        }
    }
    
    void drawShape(Graphics g,Shape s){
        Graphics2D g2 = (Graphics2D)g;
        g2.setColor(Color.red);
        g2.fill(s);
        g2.setColor(Color.blue);
        g2.draw(s);
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        Graphics2D g2 = (Graphics2D) g;
        AffineTransform old = g2.getTransform();
        AffineTransform at = new AffineTransform();
        at.translate(50, 50);
        g2.setTransform(at);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Shape s : shapes) {
            drawShape(g2, s);
        }

        g2.setTransform(old);

        Shape s2 = PuzzleCurve.createPuzzle(new Rectangle(100, 400, 100, 100));//, true, true, true, true);
        drawShape(g2, s2);
        g2.draw(s2);

    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("TestShape");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new TestShape());
        frame.pack();
        frame.setLocation(100, 100);
        frame.setVisible(true);
    }

}

class TestShape2 extends JPanel {

    ArrayList<Shape> shapes = new ArrayList<>();
    int columnwidth = 60, rowheight = 60;
    int cols = 5;
    int rows = 6;

    Shape tmpShape;

    public TestShape2() {
        setPreferredSize(new Dimension(800, 600));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int col = e.getX() / columnwidth;
                int row = e.getY() / rowheight;
                tmpShape = null;
                if (col < cols && row < rows) {
                    tmpShape = createShape(col, row);
                    repaint();
                }
            }

        });
        int x1, x2, y1, y2;
        for (int col = 0; col < cols + 1; col++) {
            for (int row = 0; row < rows + 1; row++) {
                if (col < cols) {
                    x1 = col * columnwidth;
                    y1 = row * rowheight;
                    x2 = (col + 1) * columnwidth;
                    y2 = row * rowheight;
                    if (col % 2 + row % 2 == 1) {
                        shapes.add(new PuzzleCurve.Horizontal(x1, y1, x2, y2, ((row == 0) || (row == rows))).shape());
                    } else {
                        shapes.add(new PuzzleCurve.Horizontal(x2, y2, x1, y1, ((row == 0) || (row == rows))).shape());
                    }
                }
            }
        }
        for (int col = 0; col < cols + 1; col++) {
            for (int row = 0; row < rows + 1; row++) {
                if (row < rows) {
                    x1 = col * columnwidth;
                    y1 = row * rowheight;
                    x2 = col * columnwidth;
                    y2 = (row + 1) * rowheight;
                    if (col % 2 + row % 2 == 1) {
                        shapes.add(new PuzzleCurve.Vertical(x1, y1, x2, y2, ((col == 0) || (col == cols))).shape());
                    } else {
                        shapes.add(new PuzzleCurve.Vertical(x2, y2, x1, y1, ((col == 0) || (col == cols))).shape());
                    }
                }
            }
        }
    }

    Shape createShape(int col, int row) {
        GeneralPath path = new GeneralPath();

        int left = cols * rows + cols + col * rows + row,
                top = col * (rows + 1) + row,
                right = cols * rows + cols + (col + 1) * rows + row,
                buttom = col * (rows + 1) + row + 1;

        path.append(shapes.get(top), false);
        path.append(shapes.get(right), true);
        path.append(shapes.get(buttom), false);
        path.append(shapes.get(left), false);

        return path;
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Shape s : shapes) {
            g2.draw(s);
        }

        AffineTransform old = g2.getTransform();
        AffineTransform at = new AffineTransform();
        at.translate(350, 0);
        g2.setTransform(at);

        if (tmpShape != null) {
//            tmpShape = shapes.get(47);
            g2.setColor(Color.red);
//            g2.fill(tmpShape);
            g2.setColor(Color.black);
            g2.draw(tmpShape);
        }
        g2.setTransform(old);

    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Test2");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new TestShape2());
        frame.pack();
        frame.setVisible(true);
    }
}
