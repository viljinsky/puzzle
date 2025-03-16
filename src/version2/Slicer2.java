/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package version2;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.QuadCurve2D;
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

public class Slicer2 extends ArrayList<Shape> {

    int columnWidth = 40, rowheight = 40;
    int rows, cols;

    Shape horizontal(int x1, int y1, int x2, int y2, boolean r) {
        return !r ? new Line2D.Double(x1, y1, x2, y2) : new Line2D.Double(x2, y2, x1, y1);
    }

    Shape vertical(int x1, int y1, int x2, int y2, boolean r) {
        return !r ? new Line2D.Double(x1, y1, x2, y2) : new Line2D.Double(x2, y2, x1, y1);
    }

    public Slicer2(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
        int x1, y1, x2, y2;

        for (int col = 0; col < cols + 1; col++) {
            for (int row = 0; row < rows + 1; row++) {
                if (col < cols) {
                    x1 = col * columnWidth;// + 2;
                    y1 = row * rowheight;
                    x2 = (col + 1) * columnWidth;// - 2;
                    y2 = row * rowheight;
                    add(horizontal(x1, y1, x2, y2, (col % 2 + row % 2 == 1)));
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
                    add(vertical(x1, y1, x2, y2, (col % 2 + row % 2 == 1)));
                }
            }
        }

    }

    public Dimension preferredSize() {
        return new Dimension(cols * columnWidth + 1, rows * rowheight + 1);
    }

    public Shape cell(int col, int row) {
        GeneralPath path = new GeneralPath();
        Shape up = get(col * (rows + 1) + row);
        Shape left = get(cols * rows + cols + col * rows + row);
        Shape buttom = get(col * (rows + 1) + row + 1);
        Shape right = get(cols * rows + cols + (col + 1) * rows + row);

        path.append(up, false);
        path.append(right, true);
        path.append(buttom, true);
        path.append(left, true);
        return path;
    }

}

class TestPanel extends JPanel {

    Slicer2 slicer = new Slicer2(10,15);

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        for (int col = 0; col < slicer.cols; col++) {
            for (int row = 0; row < slicer.rows; row++) {
                Shape s = slicer.cell(col, row);
                g2.setColor(Color.WHITE);
                g2.fill(s);
                g.setColor(Color.LIGHT_GRAY);
                g2.draw(s);
            }
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return slicer.preferredSize();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Application(new TestPanel()));
    }

}
