/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package version3;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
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

/**
 *
 * @author viljinsky
 */
public class Curve extends ArrayList<Point> {

    public static int HORIZONTAL = 0;
    public static int VERTICAL = 1;
    int orintation = HORIZONTAL;

    boolean isLine = false;

    public Curve(int x1, int y1, int x2, int y2, boolean isLine) {
        this(new Point(x1, y1), new Point(x2, y2), isLine);
    }

    public Curve(Point p1, Point p2, boolean isLine) {

        this.isLine = isLine;
        int dx = (p2.x - p1.x) / 6;
        int dy = (p2.y - p1.y) / 6;
        for (int i = 0; i < 6; i++) {
            add(new Point(p1.x + i * dx, p1.y + i * dy));
        }
        add(p2);

        orintation = (p1.y == p2.y) ? HORIZONTAL : VERTICAL;

    }

    Shape shape() {


        if (isLine){
            return new Line2D.Double(get(0).x, get(0).y, get(6).x, get(6).y);        
           
        }
            
        GeneralPath path = new GeneralPath();
        int x1, x2, x3, x4, x5, x6, x7;
        int y1, y2, y3, y4, y5, y6, y7;
        int h, d;

        if (orintation == HORIZONTAL) {

            h = -(int) ((get(0).x - get(6).x) * .2);
            d = (int) ((get(0).x - get(6).x) * .2);

            x1 = get(0).x;
            x2 = get(1).x+h;
            x3 = get(2).x-h;
            x4 = get(3).x;
            x5 = get(4).x+h;
            x6 = get(5).x-h;
            x7 = get(6).x;

            y1 = get(0).y;
            y2 = get(1).y;
            y3 = get(2).y + d;
            y4 = get(3).y + d;
            y5 = get(4).y + d;
            y6 = get(5).y;
            y7 = get(6).y;
        } else{
            h = -(int) ((get(0).y - get(6).y) * .2);
            d = (int) ((get(6).y - get(0).y) * .2);
            x1 = get(0).x;
            x2 = get(1).x;
            x3 = get(2).x + h;
            x4 = get(3).x + h;
            x5 = get(4).x + h;
            x6 = get(5).x;
            x7 = get(6).x;

            y1 = get(0).y;
            y2 = get(1).y+d;
            y3 = get(2).y-d;
            y4 = get(3).y;
            y5 = get(4).y+d;
            y6 = get(5).y-d;
            y7 = get(6).y;         
        }

        path.append(new CubicCurve2D.Double(x1, y1, x2, y2, x3, y3, x4, y4), false);
        path.append(new CubicCurve2D.Double(x4, y4, x5, y5, x6, y6, x7, y7), true);
    
    return path ;
}

public static void main(String[] args) {
        JFrame frame = new JFrame("Curve");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new Panel2());
        frame.pack();
        frame.setVisible(true);

}

}

class Panel2 extends JPanel {

    ArrayList<Curve> shapes = new ArrayList<>();
    int cols = 5, rows = 7, columnwidth = 50, rowheight = 50;
    
    Shape shape(int col,int row){
        GeneralPath path = new GeneralPath();
        
        if ((col+row)%2==0){
            path.append(shapes.get(col*(rows+1)+ row).shape(),false);
            path.append(shapes.get((cols)*(rows+1)+ row + (col+1)*rows).shape(),true);        
            path.append(shapes.get(col*(rows+1)+ row+1).shape(),true);        
            path.append(shapes.get((cols)*(rows+1)+ row + col*rows).shape(),false);
        } else {
            path.append(shapes.get(col*(rows+1)+ row).shape(),false);
            path.append(shapes.get((cols)*(rows+1)+ row + col*rows).shape(),false);
            path.append(shapes.get(col*(rows+1)+ row+1).shape(),true);        
            path.append(shapes.get((cols)*(rows+1)+ row + (col+1)*rows).shape(),true);        
        }
        return path;
    }
    

    public Panel2() {
        setPreferredSize(new Dimension(800, 600));

        boolean isLine = false;
        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows + 1; row++) {
                isLine = (row == 0 || row == rows);
                if ((col + row) % 2 == 0) {
                    shapes.add(new Curve(col * columnwidth, row * rowheight, (col + 1) * columnwidth, row * rowheight, isLine));
                } else {
                    shapes.add(new Curve((col + 1) * columnwidth, row * rowheight, col * columnwidth, row * rowheight, isLine));
                }
            }
        }

        for (int col = 0; col < cols + 1; col++) {
            for (int row = 0; row < rows; row++) {
                isLine = (col == 0 || col == cols);
                if ((col + row) % 2 == 1) {
                    shapes.add(new Curve(col * columnwidth, row * rowheight, col * columnwidth, (row + 1) * rowheight, isLine));
                } else {
                    shapes.add(new Curve(col * columnwidth, (row + 1) * rowheight, col * columnwidth, row * rowheight, isLine));
                }
            }
        }
        addMouseListener(new MouseAdapter(){
            @Override
            public void mousePressed(MouseEvent e) {
                int col = e.getX() /columnwidth;
                int row = e.getY() /rowheight;
                System.out.println(col+" "+ row);
                selected = shape(col, row);
                repaint();
            }
            
        });
    }
    
    Shape selected = null;

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        for (Curve curve : shapes) {
//            for (Point p : curve) {
//                g2.drawRect(p.x - 2, p.y - 2, 5, 5);
//            };
            g2.draw(curve.shape());
        }
        if (selected!=null){
            AffineTransform ald = g2.getTransform();
            AffineTransform t = new AffineTransform();
            t.translate((cols+1)*columnwidth, 0);
            g2.setTransform(t);
            g2.setColor(Color.YELLOW);
            g2.fill(selected);
            g2.setColor(Color.LIGHT_GRAY);
            g2.draw(selected);
            g2.setTransform(ald);
        }
    }

}
