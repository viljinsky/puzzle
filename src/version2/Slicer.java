package version2;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

class PuzzleCurve extends ArrayList<Point> {

    int x, y, x2, y2;
    boolean isLine;

    public void draw(Graphics g) {
        for (Point p : this) {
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

            dy = (int) Math.signum(0.5 - Math.random()) * dy;

            add(new Point(x + dx, y));
            add(new Point(x + dx + dx + dx + dx, y));
            add(new Point(x, y + dy));

            add(new Point(x + dx + dx + dx, y + dy));

            add(new Point(x + dx + dx + dx + dx + dx + dx, y + dy));
            add(new Point(x + dx + dx, y));
            add(new Point(x2 - dx, y2));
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

            dx = (int) Math.signum(0.5 * Math.random()) * dx;

            add(new Point(x, y + dy));
            add(new Point(x, y + 4 * dy));
            add(new Point(x + dx, y + dy));
            add(new Point(x + dx, y + 3 * dy));
            add(new Point(x + dx, y + 5 * dy));
            add(new Point(x, y + 2 * dy));
            add(new Point(x2, y2 - dy));

        }

    }

    public Shape shape() {

        GeneralPath path = new GeneralPath();

        Point p1 = get(0);
        Point p2 = get(1);
        Point p3 = get(2);
        Point p4 = get(3);
        Point p5 = get(4);
        Point p6 = get(5);
        Point p7 = get(6);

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

/**
 *
 * @author viljinsky
 */
public class Slicer extends ArrayList<Shape> {

    int cols, rows,
            columnwidth, rowheight;

    boolean isRevers(int col, int row) {
        return (col  + row ) % 2 == 1;
    }

    public int getWidth() {
        return cols * columnwidth;
    }

    public int getHeight() {
        return rows * rowheight;
    }

    public Shape createShape(int col, int row) {
        GeneralPath path = new GeneralPath();
        Shape left = get(row + col * rows);
        Shape up = get(rows * cols + rows + col * (rows + 1) + row);
        Shape right = get(row + (col + 1) * (rows));
        Shape buttom = get(rows * cols + rows + col * (rows + 1) + row + 1);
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

    public Slicer(int cols, int rows, int columnwidth, int rowheight) {
        this.cols = cols;
        this.rows = rows;
        this.columnwidth = columnwidth;
        this.rowheight = rowheight;
        initComponent();
    }

    private void initComponent() {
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
                add(new PuzzleCurve.Vertical(x, y, x1, y1, isLine).shape());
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
                add(new PuzzleCurve.Horizontal(x, y, x1, y1, isLine).shape());
            }
        }

    }

    public Dimension prefferedSize() {
        return new Dimension(cols * columnwidth + 1, rows * rowheight + 1);
    }

    static class Test extends JPanel implements MouseListener {

        Slicer slicer = new Slicer(7, 8, 80, 80);
        Shape selected = null;

        @Override
        public void mouseClicked(MouseEvent e) {
        }

        @Override
        public void mousePressed(MouseEvent e) {
            int col = e.getX() / slicer.columnwidth;
            int row = e.getY() / slicer.rowheight;
            selected = null;
            if (col < slicer.cols && row < slicer.rows) {
                selected = slicer.createShape(col, row);
            }
            repaint();
        }

        @Override
        public void mouseReleased(MouseEvent e) {
        }

        @Override
        public void mouseEntered(MouseEvent e) {
        }

        @Override
        public void mouseExited(MouseEvent e) {
        }

        public Test() {
            addMouseListener(this);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(slicer.prefferedSize().width * 2, slicer.prefferedSize().height);
        }

        @Override
        public void paint(Graphics g) {
            super.paint(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            AffineTransform old = g2.getTransform();
            AffineTransform at = new AffineTransform();
            for (Shape s : slicer) {
                g2.draw(s);
            }

            if (selected != null) {
                g2.fill(selected);

                at.translate(slicer.cols * slicer.columnwidth + 50, 0);
                g2.setTransform(at);
                g2.draw(selected);
            }
            g2.setTransform(old);
        }

    }

    public static void main(String[] args) {

        JFrame frame = new JFrame("Slicer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new Test());
        frame.pack();
        frame.setVisible(true);
    }

}
