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

    protected ArrayList<Point> points = new ArrayList<>();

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

}

/**
 *
 * @author viljinsky
 */
class TestShape3 extends JPanel {

    int cols = 5, rows = 8;
    int columnwidth = 60, rowheight = 60;

    ArrayList<Shape> shapes = new ArrayList<>();

    Shape selected = null;

    boolean isRevers(int col, int row) {
        return (col % 2 + row % 2) % 2 == 1;
    }

    public Shape createShape(int col, int row) {
        GeneralPath path = new GeneralPath();
        Shape left = shapes.get(row + col * rows);
        Shape up = shapes.get(rows * cols + rows + col * (rows + 1) + row);
        Shape right = shapes.get(row + (col + 1) * (rows));
        Shape buttom = shapes.get(rows * cols + rows + col * (rows + 1) + row + 1);
        if (isRevers(col, row)) {
            path.append(left, true);
            path.append(up, true);
            path.append(right, true);
            path.append(buttom, true);
        } else {
            path.append(left, true);
            path.append(buttom, true);
            path.append(right, true);
            path.append(up, true);
        }
        return path;
    }

    public TestShape3() {
        setPreferredSize(new Dimension(800, 600));
        int x, y, x1, y1;
        for (int col = 0; col < cols + 1; col++) {
            for (int row = 0; row < rows; row++) {
                boolean isLine = (col == 0 || col == cols);
                if (!isRevers(col, row)) {
                    x = col * columnwidth;
                    y = row * rowheight;
                    x1 = col * columnwidth;
                    y1 = (row + 1) * rowheight;
                } else {
                    x1 = col * columnwidth;
                    y1 = row * rowheight;
                    x = col * columnwidth;
                    y = (row + 1) * rowheight;
                }
                shapes.add(new PuzzleCurve.Vertical(x, y, x1, y1, isLine).shape());
            }
        }

        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows + 1; row++) {
                boolean isLine = (row == 0 || row == rows);
                if (isRevers(col, row)) {
                    x = col * columnwidth;
                    y = row * rowheight;
                    x1 = (col + 1) * columnwidth;
                    y1 = row * rowheight;
                } else {
                    x1 = col * columnwidth;
                    y1 = row * rowheight;
                    x = (col + 1) * columnwidth;
                    y = row * rowheight;
                }
                shapes.add(new PuzzleCurve.Horizontal(x, y, x1, y1, isLine).shape());
            }
        }

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int col = e.getX() / columnwidth;
                int row = e.getY() / rowheight;
                selected = null;
                if (col < cols && row < rows) {
                    selected = createShape(col, row);
                }
                repaint();
            }

        });

    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        for (Shape s : shapes) {
            g2.draw(s);
        }
        if (selected != null) {
            AffineTransform old = g2.getTransform();
            AffineTransform at = new AffineTransform();
            at.translate(350, 0);
            g2.setTransform(at);

            g2.setColor(Color.red);
            g2.fill(selected);
            g2.setColor(Color.black);
            g2.draw(selected);
            g2.setTransform(old);
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("TestShape3");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new TestShape3());
        frame.pack();
        frame.setVisible(true);
    }
}
