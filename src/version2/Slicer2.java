/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package version2;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

class SlicerListener extends MouseAdapter {

    ArrayList<Shape> shapes;
    Component parent;

    public SlicerListener(Component parent, ArrayList<Shape> shapes) {
        this.shapes = shapes;
        this.parent = parent;
        parent.addMouseListener(this);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        for (Shape s : shapes) {
            Rectangle r = s.getBounds();
            r.grow(2, 2);
            if (r.contains(e.getPoint())) {
                System.out.println(s.getBounds());
                System.out.println(shapes.indexOf(s));
            }
        }
    }

}

class Slicer extends JPanel {

    ArrayList<Shape> shapes = new ArrayList<>();
    int columnWidth = 40, rowheight = 30;
    int rows, cols;

    SlicerListener listener = new SlicerListener(this, shapes);

    Shape horizontal(int x1, int y1, int x2, int y2, boolean r) {
        return !r ? new Line2D.Double(x1, y1, x2, y2) : new Line2D.Double(x2, y2, x1, y1);
    }

    Shape vertical(int x1, int y1, int x2, int y2, boolean r) {
        return !r ? new Line2D.Double(x1, y1, x2, y2) : new Line2D.Double(x2, y2, x1, y1);
    }

    public Slicer(int cols, int rows) {
        int x1, y1, x2, y2;

        this.cols = cols;
        this.rows = rows;
        for (int col = 0; col < cols + 1; col++) {
            for (int row = 0; row < rows + 1; row++) {
                if (col < cols) {
                    x1 = col * columnWidth;// + 2;
                    y1 = row * rowheight;
                    x2 = (col + 1) * columnWidth;// - 2;
                    y2 = row * rowheight;
                    shapes.add(horizontal(x1, y1, x2, y2, (col % 2 + row % 2 == 1)));
                }
            }
        }

        for (int col = 0; col < cols + 1; col++) {
            for (int row = 0; row < rows + 1; row++) {
                if (row < rows) {
                    x1 = col * columnWidth;
                    y1 = row * rowheight;// + 2;
                    x2 = col * columnWidth;
                    y2 = (row + 1) * rowheight;// - 2;
                    shapes.add(vertical(x1, y1, x2, y2, (col % 2 + row % 2 == 1)));
                }
            }
        }

        System.out.println(shapes.get(3).getBounds());
        System.out.println(shapes.get(4).getBounds());

    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(cols * columnWidth + 1, rows * rowheight + 1);
    }

    Shape cell(int col, int row) {
        GeneralPath path = new GeneralPath();
        Shape up = shapes.get(col * (rows + 1) + row);
        Shape left = shapes.get(cols * rows + cols + col * rows + row);
        Shape buttom = shapes.get(col * (rows + 1) + row + 1);
        Shape right = shapes.get(cols * rows + cols + (col + 1) * rows + row);

        path.append(up, true);
        path.append(right, true);
        path.append(buttom, true);
        path.append(left, true);
        return path;
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(Color.LIGHT_GRAY);
        for (Shape s : shapes) {
            g2.draw(s);
        }

        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                g2.setColor(Color.YELLOW);
                g2.fill(cell(col, row));
                g2.setColor(Color.BLUE);
                g2.draw(cell(col, row));
            }
        }
    }

}

/**
 *
 * @author viljinsky
 */
class Slicer2 extends Application {

    public Slicer2(Container content) {
        super(content, "Test");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Slicer2(new Slicer(10, 20)));
    }

}

